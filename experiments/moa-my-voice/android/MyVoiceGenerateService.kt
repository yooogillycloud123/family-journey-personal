package com.juhyeon.familyjourney
import android.app.job.*
import android.content.*
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Only user-approved, account-bound text leaves the device. Ambiguous requests are never replayed silently. */
class MyVoiceGenerateService:JobService(){
    companion object {
        private const val JOB=8129
        private val mutex=Mutex()
        fun schedule(c:Context){
            val s=c.getSystemService(JobScheduler::class.java)
            if(s.getPendingJob(JOB)!=null)return
            check(s.schedule(JobInfo.Builder(JOB,ComponentName(c,MyVoiceGenerateService::class.java)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setRequiresBatteryNotLow(true).setPeriodic(15*60*1000L).setPersisted(true).build())==JobScheduler.RESULT_SUCCESS){"SCHEDULE_FAILED"}
        }
        fun cancel(c:Context){c.getSystemService(JobScheduler::class.java).cancel(JOB)}
        suspend fun runOne(c:Context):String=mutex.withLock {
            MyVoiceStudy.recover(c)
            val plan=MyVoicePlan(c)
            val account=plan.authorizedAccountKey()
            if(!plan.planOnlyConfirmed(account))return@withLock "PLAN_SETTINGS_CONFIRMATION_REQUIRED"
            val job=MyVoiceStudy.claim(c,account,System.currentTimeMillis())?:return@withLock "NO_DUE_JOB"
            val id=job.getString("id")
            try{
                val raw=plan.generate(job.getString("model"),job.getString("text"),account)
                MyVoiceStudy.commit(c,id,raw,System.currentTimeMillis())
                "COMMITTED"
            }catch(e:Exception){
                val code=e.message?.takeIf{it.matches(Regex("[A-Z_0-9]+"))}?: "RESPONSE_UNKNOWN"
                MyVoiceStudy.fail(c,id,code,System.currentTimeMillis())
                code
            }
        }
    }
    private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main)
    private var running:Job?=null
    override fun onStartJob(params:JobParameters):Boolean{
        if(running!=null)return false
        running=scope.launch{
            try{withContext(Dispatchers.IO){runOne(this@MyVoiceGenerateService)}}
            catch(e:CancellationException){throw e}
            catch(_:Exception){}
            finally{if(isActive){running=null;jobFinished(params,false)}}
        }
        return true
    }
    override fun onStopJob(params:JobParameters):Boolean{running?.cancel();running=null;return false}
    override fun onDestroy(){scope.cancel();super.onDestroy()}
}
