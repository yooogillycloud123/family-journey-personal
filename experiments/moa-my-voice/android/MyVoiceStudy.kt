package com.juhyeon.familyjourney

import android.content.Context
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.Locale

/** Dedicated, private, atomically replaced snapshot. No raw audio, auth secrets or unapproved text. */
object MyVoiceStudy {
    private fun file(c:Context)=AtomicFile(File(c.noBackupFilesDir,"myvoice_study_v2.json"))
    internal fun hash(s:String)=MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString(""){String.format(Locale.ROOT,"%02x",it.toInt() and 255)}
    internal fun lines(s:String)=s.lines().map{it.trim()}.filter{it.isNotEmpty()}.distinct()
    private fun read(c:Context):JSONObject{
        val f=file(c)
        if(f.baseFile.exists())return JSONObject(f.openRead().bufferedReader().use{it.readText()})
        val legacy=AtomicFile(File(c.noBackupFilesDir,"myvoice_qa_cards.json"))
        val cards=if(legacy.baseFile.exists())JSONArray(legacy.openRead().bufferedReader().use{it.readText()}) else JSONArray()
        return JSONObject().put("version",2).put("cards",cards).put("jobs",JSONObject())
    }
    private fun write(c:Context,s:JSONObject){
        val f=file(c);val out=f.startWrite()
        try{out.write(s.toString().toByteArray(Charsets.UTF_8));f.finishWrite(out)}
        catch(e:Exception){f.failWrite(out);throw e}
    }
    @Synchronized fun cards(c:Context)=read(c).getJSONArray("cards")
    @Synchronized fun summary(c:Context):String{
        val j=read(c).getJSONObject("jobs");val n=mutableMapOf<String,Int>()
        for(id in j.keys()){val s=j.getJSONObject(id).getString("stage");n[s]=(n[s]?:0)+1}
        return "대기 "+(n["queued"]?:0)+" · 진행 "+(n["sending"]?:0)+" · 저장 "+(n["done"]?:0)+" · 확인 필요 "+((n["blocked"]?:0)+(n["uncertain"]?:0))
    }
    @Synchronized fun enqueue(c:Context,account:String,model:String,approved:String):String{
        val rows=lines(approved);require(account.matches(Regex("[a-f0-9]{64}"))&&model.isNotBlank()&&rows.size in 1..100)
        val text=rows.joinToString("\n");require(text.length<=12000)
        val id=hash(account+"\n"+text)
        val s=read(c);val jobs=s.getJSONObject("jobs")
        if(!jobs.has(id)){
            check(jobs.length()<10000){"QUEUE_LIMIT"}
            jobs.put(id,JSONObject().put("id",id).put("account",account).put("model",model).put("text",text).put("stage","queued").put("due",0L).put("tries",0))
            write(c,s)
        }
        return id
    }
    @Synchronized fun recover(c:Context){
        val s=read(c);val j=s.getJSONObject("jobs");var changed=false
        for(id in j.keys()){val v=j.getJSONObject(id);if(v.getString("stage")=="sending"){v.put("stage","uncertain").put("error","PREVIOUS_RESPONSE_UNKNOWN");changed=true}}
        if(changed)write(c,s)
    }
    @Synchronized fun claim(c:Context,account:String,now:Long):JSONObject?{
        val s=read(c);val j=s.getJSONObject("jobs")
        for(id in j.keys()){
            val v=j.getJSONObject(id)
            if(v.getString("stage")!="queued"||v.getString("account")!=account||v.optLong("due")>now)continue
            v.put("stage","sending").put("tries",v.optInt("tries")+1)
            write(c,s);return JSONObject(v.toString())
        }
        return null
    }
    @Synchronized fun fail(c:Context,id:String,code:String,now:Long){
        val s=read(c);val v=s.getJSONObject("jobs").getJSONObject(id)
        check(v.getString("stage")=="sending")
        val tries=v.getInt("tries")
        if(code in setOf("PLAN_TEMPORARY","HTTP_503")&&tries<6){
            v.put("stage","queued").put("due",now+minOf(6*3600000L,15*60000L*(1L shl (tries-1).coerceIn(0,5))))
        }else v.put("stage",if(code in setOf("HTTP_401","HTTP_403","HTTP_429","PLAN_LIMIT","PLAN_TEMPORARY","PLAN_NOT_ELIGIBLE","PLAN_UNSUPPORTED","PLAN_AUTH_INVALID","PLAN_SETTINGS_CONFIRMATION_REQUIRED","SIGN_IN_REQUIRED","PLAN_SCOPE_REQUIRED","ACCOUNT_CHANGED","MODEL_NOT_AVAILABLE","INVALID_CARD"))"blocked" else "uncertain")
        v.put("error",code);write(c,s)
    }
    @Synchronized fun retryConfirmed(c:Context,account:String){
        val s=read(c);val j=s.getJSONObject("jobs")
        for(id in j.keys()){val v=j.getJSONObject(id);if(v.getString("account")==account&&v.getString("stage") in setOf("blocked","uncertain"))v.put("stage","queued").put("tries",0).put("due",0L).remove("error")}
        write(c,s)
    }
    @Synchronized fun commit(c:Context,id:String,raw:String,now:Long){
        val s=read(c);val v=s.getJSONObject("jobs").getJSONObject(id)
        check(v.getString("stage")=="sending")
        val incoming=validate(raw,v.getString("text"));val cards=s.getJSONArray("cards")
        for(i in 0 until incoming.length()){
            val card=incoming.getJSONObject(i);val ko=card.getString("korean")
            val n=(0 until cards.length()).firstOrNull{cards.getJSONObject(it).getString("korean")==ko}
            if(n==null)cards.put(card.put("level",0).put("due",now).put("frequency",1))
            else {val existing=cards.getJSONObject(n);existing.put("frequency",existing.optInt("frequency",1)+1)}
        }
        v.put("stage","done").remove("text");v.remove("error")
        write(c,s)
    }
    internal fun validate(raw:String,text:String):JSONArray{
        try{
            val incoming=JSONArray(raw);val expected=lines(text).toSet();val seen=HashSet<String>()
            require(incoming.length()==expected.size&&expected.isNotEmpty())
            val keys=setOf("korean","spoken","written","pattern","question","answer")
            for(i in 0 until incoming.length()){
                val card=incoming.getJSONObject(i);require(card.keys().asSequence().toSet()==keys)
                for(k in keys)require(card.get(k) is String&&card.getString(k).isNotBlank()&&card.getString(k).length<=3000)
                val ko=card.getString("korean");require(ko in expected&&seen.add(ko))
            }
            require(seen==expected);return incoming
        }catch(e:Exception){throw IllegalArgumentException("INVALID_CARD")}
    }
    @Synchronized fun review(c:Context,ko:String,ok:Boolean,now:Long){
        val s=read(c);val cards=s.getJSONArray("cards")
        val i=(0 until cards.length()).firstOrNull{cards.getJSONObject(it).getString("korean")==ko}?:error("CARD_MISSING")
        val card=cards.getJSONObject(i);val level=if(ok)(card.optInt("level")+1).coerceAtMost(5) else 0
        card.put("level",level).put("due",now+if(ok)listOf(0L,1L,3L,7L,14L,30L)[level]*86400000L else 600000L)
        write(c,s)
    }
    @Synchronized fun clear(c:Context){
        // One write: no legacy resurrection, no reprocessing approved text.
        write(c,JSONObject().put("version",2).put("cards",JSONArray()).put("jobs",JSONObject()))
    }
}
