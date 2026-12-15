package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.database.Cursor;import android.net.Uri;import android.provider.DocumentsContract;import android.widget.*;import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.concurrent.*;import java.security.MessageDigest;import org.json.*;

/** Opt-in shared document-provider folder. Each device writes its own immutable snapshots.
 * Never overwrites another device's data. Merge conflicts are handled by the backup contract.
 * Sync runs when study is opened or a reviewed item/progress changes, not as a new paid service.
 */
public final class KnowledgeSync989 extends Fragment {
 private static final String TAG="moa.knowledge989.sync",PREF="moa_knowledge989_sync";
 private static final int PICK=9893;
 private static final ScheduledExecutorService worker=Executors.newSingleThreadScheduledExecutor();
 private static ScheduledFuture<?> next;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREF,Context.MODE_PRIVATE);}
 static void options(Activity a){
  String folder=prefs(a).getString("folder","");
  new AlertDialog.Builder(a).setTitle("기기 간 자동 동기화")
   .setMessage((folder.isEmpty()?"연결 안 됨":"연결됨 · "+prefs(a).getString("status","아직 동기화 없음"))+"\n두 기기에서 동일한 클라우드 문서 폴더를 지정하세요. 지원하는 문서 제공자가 필요합니다. 검토된 지식·문맥 해시·복습 기록만 자동 병합합니다. 원문 녹음 및 미검토 후보는 전송하지 않습니다.")
   .setNegativeButton("닫기",null).setNeutralButton(folder.isEmpty()?"공유 폴더 연결":"연결 해제",(d,w)->{if(folder.isEmpty())pick(a);else{prefs(a).edit().remove("folder").remove("last").putString("status","연결 해제").commit();Toast.makeText(a,"자동 동기화 해제 · 기존 지식 보존",1).show();}})
   .setPositiveButton(folder.isEmpty()?"폴더 선택":"지금 동기화",(d,w)->{if(folder.isEmpty())pick(a);else{schedule(a);Toast.makeText(a,"동기화 요청 · 상태는 이 메뉴에서 확인",1).show();}}).show();
 }
 static void pick(Activity a){try{FragmentManager fm=a.getFragmentManager();KnowledgeSync989 f=(KnowledgeSync989)fm.findFragmentByTag(TAG);if(f==null){f=new KnowledgeSync989();fm.beginTransaction().add(f,TAG).commit();fm.executePendingTransactions();}Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION|Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);f.startActivityForResult(i,PICK);}catch(Exception e){Toast.makeText(a,"공유 폴더 선택 실패: "+e.getMessage(),1).show();}}
 @Override public void onActivityResult(int req,int code,Intent data){super.onActivityResult(req,code,data);if(req!=PICK||code!=Activity.RESULT_OK||data==null||data.getData()==null||getActivity()==null)return;Activity a=getActivity();try{Uri u=data.getData();int flags=data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);if((flags&3)!=3)throw new IOException("읽기·쓰기 권한 필요");a.getContentResolver().takePersistableUriPermission(u,flags);prefs(a).edit().putString("folder",u.toString()).remove("last").putString("status","폴더 연결 완료").commit();schedule(a);}catch(Exception e){Toast.makeText(a,"동기화 폴더 연결 실패: "+e.getMessage(),1).show();}}
 static synchronized void schedule(Context context){Context c=context.getApplicationContext();if(prefs(c).getString("folder","").isEmpty())return;if(next!=null)next.cancel(false);next=worker.schedule(()->{try{sync(c);}catch(Exception e){prefs(c).edit().putString("status","실패 · "+e.getClass().getSimpleName()).apply();}},2,TimeUnit.SECONDS);}
 static String device(Context c){String id=prefs(c).getString("device","");if(id.isEmpty()){id=UUID.randomUUID().toString().replace("-","");prefs(c).edit().putString("device",id).commit();}return id;}
 static byte[] read(Context c,Uri u)throws Exception{ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getContentResolver().openInputStream(u)){if(in==null)throw new IOException("READ");byte[] buf=new byte[32768];for(int n;(n=in.read(buf))!=-1;){if(out.size()+n>KnowledgeBackup989.MAX)throw new IOException("LIMIT");out.write(buf,0,n);}}return out.toByteArray();}
 static String hash(byte[] bytes)throws Exception{StringBuilder b=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(bytes))b.append(String.format(Locale.ROOT,"%02x",x&255));return b.toString();}
 static final class FileRow{final Uri uri;final String name;FileRow(Uri u,String n){uri=u;name=n;}}
 static void sync(Context c)throws Exception{
  SharedPreferences p=prefs(c);String folder=p.getString("folder","");if(folder.isEmpty())return;
  Uri tree=Uri.parse(folder);String rootId=DocumentsContract.getTreeDocumentId(tree);Uri root=DocumentsContract.buildDocumentUriUsingTree(tree,rootId),children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,rootId);ContentResolver cr=c.getContentResolver();String own=device(c);List<FileRow> rows=new ArrayList<>();
  try(Cursor cur=cr.query(children,new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){if(cur==null)throw new IOException("FOLDER");while(cur.moveToNext()){String name=cur.getString(1);if(name==null||!name.matches("MOA-KNOWLEDGE-[a-f0-9]{32}-[a-f0-9]{64}\\.json"))continue;if(rows.size()>=128)throw new IOException("TOO_MANY_SNAPSHOTS");rows.add(new FileRow(DocumentsContract.buildDocumentUriUsingTree(tree,cur.getString(0)),name));}}
  int merged=0,failed=0;Set<String> seen=new HashSet<>();
  for(FileRow f:rows){if(!folder.equals(p.getString("folder","")))return;String expected=f.name.substring(f.name.length()-69,f.name.length()-5);try{byte[] bytes=read(c,f.uri);if(!hash(bytes).equals(expected))throw new IOException("DIGEST");if(seen.add(expected))merged+=KnowledgeBackup989.merge(c,new JSONObject(new String(bytes,StandardCharsets.UTF_8)));}catch(Exception e){failed++;}}
  if(failed>0){p.edit().putString("status","일부 스냅샷 오류 "+failed+"개 · 원본 유지").apply();return;}
  if(!folder.equals(p.getString("folder","")))return;
  byte[] data=KnowledgeBackup989.export(c).toString().getBytes(StandardCharsets.UTF_8);if(data.length>KnowledgeBackup989.MAX)throw new IOException("LIMIT");String digest=hash(data),name="MOA-KNOWLEDGE-"+own+"-"+digest+".json";Uri verified=null;
  for(FileRow f:rows)if(f.name.equals(name)){verified=f.uri;break;}
  if(verified==null){Uri out=DocumentsContract.createDocument(cr,root,"application/json",name);if(out==null)throw new IOException("CREATE");try{try(OutputStream stream=cr.openOutputStream(out,"wt")){if(stream==null)throw new IOException("WRITE");stream.write(data);}if(!digest.equals(hash(read(c,out))))throw new IOException("VERIFY");verified=out;}catch(Exception e){try{DocumentsContract.deleteDocument(cr,out);}catch(Exception ignored){}throw e;}}
  // Only after the new own snapshot is durable may older own snapshots be pruned. Never touch other device files.
  for(FileRow f:rows)if(f.name.startsWith("MOA-KNOWLEDGE-"+own+"-")&&!f.name.equals(name))try{DocumentsContract.deleteDocument(cr,f.uri);}catch(Exception ignored){}
  p.edit().putString("last",digest).putString("status","병합 완료 · 신규 "+merged+"개 · "+new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.KOREA).format(new Date())).apply();
 }
}
