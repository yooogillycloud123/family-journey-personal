package com.juhyeon.familyjourney

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.util.AtomicFile
import org.json.JSONObject
import java.io.File
import java.util.Locale

/** Opt-in, direct children only; never queries a device-wide audio collection.
 * Only files newly modified after authorization are considered. */
object MyVoiceFolder {
    private fun prefs(c:Context)=c.getSharedPreferences("myvoice_folder",0)
    private fun store(c:Context)=AtomicFile(File(c.noBackupFilesDir,"myvoice_folder_seen.json"))
    fun picker()=Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
    @Synchronized fun set(c:Context,u:Uri){
        require(DocumentsContract.isTreeUri(u))
        val id=DocumentsContract.getTreeDocumentId(u)
        val lower=id.lowercase(Locale.ROOT)
        // Deliberately exclude root, broad folders and call recordings.
        require(id.substringAfter(':',"").contains('/') && !listOf("call","통화","전화").any{lower.contains(it)})
        c.contentResolver.takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val old=prefs(c).getString("tree",null)
        check(prefs(c).edit().putString("tree",u.toString()).putLong("since",System.currentTimeMillis()).commit())
        store(c).delete()
        if(old!=null && old!=u.toString())try{c.contentResolver.releasePersistableUriPermission(Uri.parse(old),Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){}
    }
    @Synchronized fun clear(c:Context){
        val old=prefs(c).getString("tree",null)
        check(prefs(c).edit().clear().commit())
        store(c).delete()
        if(old!=null)try{c.contentResolver.releasePersistableUriPermission(Uri.parse(old),Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){}
    }
    @Synchronized fun scan(c:Context):Int {
        val p=prefs(c);val raw=p.getString("tree",null)?:return 0
        val tree=Uri.parse(raw);val since=p.getLong("since",Long.MAX_VALUE)
        require(c.contentResolver.persistedUriPermissions.any{it.uri==tree&&it.isReadPermission})
        val dir=DocumentsContract.buildChildDocumentsUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree))
        val file=store(c)
        val old=if(file.baseFile.exists())JSONObject(file.openRead().bufferedReader().use{it.readText()}) else JSONObject()
        val next=JSONObject();val now=System.currentTimeMillis();var imported=0
        val fields=arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE,DocumentsContract.Document.COLUMN_SIZE,DocumentsContract.Document.COLUMN_LAST_MODIFIED)
        val cursor=c.contentResolver.query(dir,fields,null,null,null)?:error("FOLDER_QUERY_FAILED")
        cursor.use{q->
            while(q.moveToNext()){
                val id=q.getString(0)?:continue
                val name=q.getString(1)?.lowercase(Locale.ROOT)?:continue
                val mime=q.getString(2)?:"";val size=q.getLong(3);val modified=q.getLong(4)
                if(!mime.startsWith("audio/")||!name.substringAfterLast('.', "").let{it in setOf("wav","m4a","mp3","ogg","flac","aac")}||
                    listOf("call","통화","전화").any{name.contains(it)}||size<=0||size>512L*1024*1024||modified<since)continue
                val stamp=size.toString()+":"+modified
                val previous=old.optJSONObject(id)
                val identical=previous?.optString("stamp")==stamp
                val done=identical&&previous?.optBoolean("done")==true
                val first=if(identical)previous!!.optLong("first",now) else now
                val item=JSONObject().put("stamp",stamp).put("first",first).put("done",done)
                if(!done&&identical&&now-first>=30000&&now-modified>=60000&&imported<5){
                    if(c.noBackupFilesDir.usableSpace<size+128L*1024*1024)error("STORAGE_LOW")
                    val uri=DocumentsContract.buildDocumentUriUsingTree(tree,id)
                    val result=MoaVoiceImport.importAudio(c,uri,true,512L*1024*1024)
                    if(result.file.length()==size){item.put("done",true);imported++}
                }
                next.put(id,item)
            }
        }
        val out=file.startWrite()
        try{out.write(next.toString().toByteArray(Charsets.UTF_8));file.finishWrite(out)}catch(e:Exception){file.failWrite(out);throw e}
        return imported
    }
}
