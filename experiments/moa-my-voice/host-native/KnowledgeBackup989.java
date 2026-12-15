package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import android.net.Uri;import android.widget.*;import java.io.*;import java.nio.charset.StandardCharsets;import org.json.*;

/** User-selected Android document provider. No credentials or personal source recordings exported.
 * Merge-only transfer between devices. Same meaning IDs are never overwritten.
 */
public final class KnowledgeBackup989 extends Fragment {
 static final String TAG="moa.knowledge989.transfer";
 static final int EXPORT=9891,IMPORT=9892,MAX=24*1024*1024;
 static void open(Activity a){
  new AlertDialog.Builder(a).setTitle("지식 저장소 백업·기기 간 전송")
   .setMessage("검토된 공통 지식, 문맥 해시 연결, 복습 기록만 JSON으로 저장합니다. 다른 기기에서 같은 파일을 선택하면 병합합니다. 기존 자료는 덮어쓰지 않습니다. 자동 클라우드 전송은 하지 않습니다. 개인 정보가 포함된 학습 설명은 내보내기 전에 확인하세요.")
   .setNegativeButton("닫기",null).setNeutralButton("백업 저장",(d,w)->start(a,true)).setPositiveButton("백업 가져오기",(d,w)->start(a,false)).show();
 }
 private static void start(Activity a,boolean export){
  try{FragmentManager fm=a.getFragmentManager();KnowledgeBackup989 f=(KnowledgeBackup989)fm.findFragmentByTag(TAG);if(f==null){f=new KnowledgeBackup989();fm.beginTransaction().add(f,TAG).commit();fm.executePendingTransactions();}
   Intent i=new Intent(export?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");if(export)i.putExtra(Intent.EXTRA_TITLE,"MOA-English-Knowledge.json");f.startActivityForResult(i,export?EXPORT:IMPORT);
  }catch(Exception e){Toast.makeText(a,"파일 선택 실패: "+e.getMessage(),1).show();}
 }
 @Override public void onActivityResult(int req,int result,Intent data){
  super.onActivityResult(req,result,data);if(result!=Activity.RESULT_OK||data==null||data.getData()==null||getActivity()==null)return;
  Activity a=getActivity();Context c=a.getApplicationContext();Uri u=data.getData();
  new Thread(()->{String msg;try{
   if(req==EXPORT){byte[] bytes=export(c).toString().getBytes(StandardCharsets.UTF_8);if(bytes.length>MAX)throw new IOException("BACKUP_LIMIT");try(OutputStream out=c.getContentResolver().openOutputStream(u,"wt")){if(out==null)throw new IOException("WRITE_FAILED");out.write(bytes);}msg="지식·복습 백업 저장 완료";}
   else if(req==IMPORT){ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getContentResolver().openInputStream(u)){if(in==null)throw new IOException("READ_FAILED");byte[] b=new byte[32768];for(int n;(n=in.read(b))!=-1;){if(out.size()+n>MAX)throw new IOException("BACKUP_LIMIT");out.write(b,0,n);}}int n=merge(c,new JSONObject(out.toString("UTF-8")));msg="병합 완료 · 신규 의미 "+n+"개";KnowledgeSync989.schedule(c);}
   else return;
  }catch(Exception e){msg="백업 작업 실패: "+e.getMessage();}final String status=msg;a.runOnUiThread(()->Toast.makeText(a,status,1).show());},"moa-knowledge-transfer").start();
 }
 static JSONObject export(Context c)throws Exception{
  JSONArray senses=new JSONArray(),links=new JSONArray(),progress=new JSONArray();
  try(LivingKnowledge987 h=new LivingKnowledge987(c)){SQLiteDatabase db=h.getReadableDatabase();db.beginTransaction();try{
   try(Cursor cur=db.rawQuery("SELECT id,expression,meaning,lesson,diagram,origin,created FROM senses ORDER BY id",null)){while(cur.moveToNext())senses.put(new JSONObject().put("id",cur.getString(0)).put("expression",cur.getString(1)).put("meaning",cur.getString(2)).put("lesson",new JSONObject(cur.getString(3))).put("diagram",cur.getString(4)).put("origin",cur.getString(5)).put("created",cur.getLong(6)));}
   try(Cursor cur=db.rawQuery("SELECT context_key,sense_id FROM links ORDER BY context_key",null)){while(cur.moveToNext())links.put(new JSONObject().put("context_key",cur.getString(0)).put("sense_id",cur.getString(1)));}
   try(Cursor cur=db.rawQuery("SELECT sense_id,level,due,updated FROM progress ORDER BY sense_id",null)){while(cur.moveToNext())progress.put(new JSONObject().put("sense_id",cur.getString(0)).put("level",cur.getInt(1)).put("due",cur.getLong(2)).put("updated",cur.getLong(3)));}
   db.setTransactionSuccessful();
  }finally{db.endTransaction();}}
  JSONObject backup=new JSONObject().put("schema","moa-knowledge-v2").put("senses",senses).put("links",links).put("progress",progress);if(ConversationReview1001.enabled(c))backup.put("reviewProgress1001",ConversationReview1001.exportMetadata(c));return backup;
 }
 static boolean hash(String s){return s.matches("[a-f0-9]{64}");}
 static int merge(Context c,JSONObject backup)throws Exception{
  if(!"moa-knowledge-v2".equals(backup.optString("schema")))throw new IOException("SCHEMA");
  JSONArray senses=backup.getJSONArray("senses"),links=backup.getJSONArray("links"),progress=backup.getJSONArray("progress");if(senses.length()>50000||links.length()>100000||progress.length()>50000)throw new IOException("BACKUP_LIMIT");int count=0;
  try(LivingKnowledge987 h=new LivingKnowledge987(c)){SQLiteDatabase db=h.getWritableDatabase();db.beginTransaction();try{
   for(int i=0;i<senses.length();i++){JSONObject x=senses.getJSONObject(i),l=x.getJSONObject("lesson");String id=x.getString("id"),e=x.getString("expression"),m=x.getString("meaning");if(e.isEmpty()||e.length()>200||m.isEmpty()||m.length()>500||!id.equals(LivingKnowledge987.senseKey(e,m)))throw new IOException("SENSE_ID");LivingDetail985.valid(l.getString("source"),l.getString("source"),l);String diagram=x.optString("diagram");if(!diagram.matches("(?:|off_on|on_off|high_low|offer_no|direction|acquire|change|arrive|inside_out|inside|contact|meaning_map|low_high|transfer|duration|thought|speech|cause)"))throw new IOException("DIAGRAM");
    ContentValues row=new ContentValues();row.put("id",id);row.put("expression",LivingKnowledge987.norm(e));row.put("meaning",m);row.put("lesson",l.toString());row.put("diagram",diagram);row.put("origin","imported-reviewed");row.put("created",x.getLong("created"));if(db.insertWithOnConflict("senses",null,row,SQLiteDatabase.CONFLICT_IGNORE)!=-1)count++;
   }
   for(int i=0;i<links.length();i++){JSONObject x=links.getJSONObject(i);String k=x.getString("context_key"),id=x.getString("sense_id");if(!hash(k)||!hash(id)||!exists(db,id))throw new IOException("LINK");ContentValues v=new ContentValues();v.put("context_key",k);v.put("sense_id",id);db.insertWithOnConflict("links",null,v,SQLiteDatabase.CONFLICT_IGNORE);}
   for(int i=0;i<progress.length();i++){JSONObject x=progress.getJSONObject(i);String id=x.getString("sense_id");int level=x.getInt("level");long due=x.getLong("due"),updated=x.getLong("updated");if(!hash(id)||!exists(db,id)||level<0||level>5||due<0||updated<0||updated>System.currentTimeMillis()+86400000L)throw new IOException("PROGRESS");long old=-1;try(Cursor cur=db.rawQuery("SELECT updated FROM progress WHERE sense_id=?",new String[]{id})){if(cur.moveToFirst())old=cur.getLong(0);}if(updated>old){ContentValues v=new ContentValues();v.put("sense_id",id);v.put("level",level);v.put("due",due);v.put("updated",updated);db.insertWithOnConflict("progress",null,v,SQLiteDatabase.CONFLICT_REPLACE);}}
   db.setTransactionSuccessful();
  }finally{db.endTransaction();}}
  ConversationReview1001.mergeMetadata(c,backup.optJSONArray("reviewProgress1001"));
  return count;
 }
 static boolean exists(SQLiteDatabase db,String id){try(Cursor cur=db.rawQuery("SELECT 1 FROM senses WHERE id=?",new String[]{id})){return cur.moveToFirst();}}
}
