package com.juhyeon.familyjourney

import android.app.job.*
import android.content.*
import android.net.Uri
import android.util.AtomicFile
import kotlinx.coroutines.*
import org.json.JSONObject
import org.json.JSONArray
import java.io.File
import java.security.MessageDigest

/** Charging-only local transcription. Never sends audio or text to AI.
 * Explicit owner opt-in; unknown speaker drafts must be reviewed. */
class MyVoiceBatchService: JobService() {
    companion object {
        private const val JOB=8128
        fun configure(c:Context,enable:Boolean){
            val p=c.getSharedPreferences("myvoice_batch",0)
            check(p.edit().putBoolean("enabled",enable).commit())
            val s=c.getSystemService(JobScheduler::class.java)
            if(!enable){s.cancel(JOB);return}
            val job=JobInfo.Builder(JOB,ComponentName(c,MyVoiceBatchService::class.java))
                .setRequiresCharging(true).setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true)
                .setPeriodic(15*60*1000L).setPersisted(true).build()
            check(s.schedule(job)==JobScheduler.RESULT_SUCCESS){"SCHEDULE_FAILED"}
        }
        fun drafts(c:Context):List<File> = File(c.noBackupFilesDir,"myvoice_drafts").listFiles()?.filter{it.extension=="json"}?.sortedByDescending{it.lastModified()}?:emptyList()
        fun hash(f:File):String {
            val d=MessageDigest.getInstance("SHA-256");f.inputStream().use{input->
                val b=ByteArray(65536);while(true){val n=input.read(b);if(n<0)break;if(n>0)d.update(b,0,n)}
            };return d.digest().joinToString(""){String.format(java.util.Locale.ROOT,"%02x",it.toInt() and 255)}
        }
    }
    private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main)
    private var running:Job?=null
    override fun onStartJob(params:JobParameters):Boolean {
        if(!getSharedPreferences("myvoice_batch",0).getBoolean("enabled",false)||running!=null)return false
        if(getSharedPreferences("myvoice_state",0).getString("status","")=="recording")return false
        running=scope.launch {
            var retry=false
            try{withContext(Dispatchers.IO){process()}}
            catch(e:CancellationException){throw e}
            catch(e:Exception){retry=true}
            finally{if(isActive){running=null;jobFinished(params,retry)}}
        };return true
    }
    private suspend fun process(){
        val p=getSharedPreferences("myvoice_batch",0)
        try{MyVoiceFolder.scan(this)}catch(e:Exception){getSharedPreferences("myvoice_batch_errors",0).edit().putString("last","FOLDER_SCAN_FAILED").apply()}
        val dir=File(noBackupFilesDir,"myvoice_drafts");check(dir.isDirectory||dir.mkdirs())
        val sources=(File(noBackupFilesDir,"myvoice_capture").listFiles()?.filter{it.extension=="wav"}?:emptyList())+
            (File(noBackupFilesDir,"moa_my_voice_v1").listFiles()?.filter{it.isFile&&it.extension!="partial"}?:emptyList())
        val errors=getSharedPreferences("myvoice_batch_errors",0)
        var handled=0
        for(f in sources.sortedBy{it.lastModified()}){
            currentCoroutineContext().ensureActive()
            if(!p.getBoolean("enabled",false)||handled>=3)break
            val id=hash(f);val target=File(dir,id+".json")
            if(target.isFile||errors.getInt(id,0)>=3)continue
            handled++
            try{
                val draft=MyVoiceLocalStt.transcribe(this,Uri.fromFile(f),p.getBoolean("download",false))
                val obj=JSONObject().put("id",id).put("speaker","unknown").put("source",f.name)
                    .put("parts",JSONArray(draft.parts)).put("stage","review_required")
                val atomic=AtomicFile(target);val out=atomic.startWrite()
                try{out.write(obj.toString().toByteArray(Charsets.UTF_8));atomic.finishWrite(out)}catch(e:Exception){atomic.failWrite(out);throw e}
                errors.edit().remove(id).apply()
            }catch(e:CancellationException){throw e}
            catch(e:Exception){
                val reason=e.message?.takeIf{it.matches(Regex("[A-Z_0-9]+"))}?:e.javaClass.simpleName
                errors.edit().putInt(id,errors.getInt(id,0)+1).putString("last",reason).apply()
            }
        }
    }
    override fun onStopJob(params:JobParameters):Boolean{running?.cancel();running=null;return true}
    override fun onDestroy(){scope.cancel();super.onDestroy()}
}
