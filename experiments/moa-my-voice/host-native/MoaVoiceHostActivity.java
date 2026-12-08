package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
import com.juhyeon.familyjourney.MoaVoiceImport;
import com.juhyeon.familyjourney.MyVoiceModel;
import com.juhyeon.familyjourney.MyVoicePcmDecoder;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
/** Dependency-free host candidate, local audio and editable drafts only. */
public final class MoaVoiceHostActivity extends Activity{
 private LinearLayout root;private TextView state,notice;private EditText draft;private CheckBox approve;private Uri selected;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();private volatile boolean busy;private final Handler h=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){if(isDestroyed())return;state.setText("녹음: "+getSharedPreferences("myvoice_state",0).getString("status","stopped")+" · 모델: "+(MyVoiceModel.available(MoaVoiceHostActivity.this)?"설치됨":"미설치"));h.postDelayed(this,2000);}};
 private interface Task{String run()throws Exception;}
 private void run(String label,Task job,boolean text){
  if(busy){msg("처리 중");return;}busy=true;notice.setText(label);
  worker.execute(()->{try{String s=job.run();h.post(()->{if(!isDestroyed()){if(text){draft.setText(s);approve.setChecked(false);notice.setText("화자 미확인 · 본인 발화만 검토하세요");}else notice.setText(s);}});}catch(Exception|LinkageError e){h.post(()->{if(!isDestroyed())notice.setText("실패: "+e.getClass().getSimpleName()+" · "+String.valueOf(e.getMessage()));});}finally{busy=false;}});
 }
 private void msg(String s){notice.setText(s);Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 private void button(String s,Runnable r){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setOnClickListener(v->r.run());root.addView(b);}
 @Override public void onCreate(Bundle b){super.onCreate(b);setTitle("My Voice · 생활 녹음 영어");
  ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(20,20,20,20);sc.addView(root);setContentView(sc);
  TextView title=new TextView(this);title.setText("My Voice · 기존 모아 통합 검증");title.setTextSize(22);root.addView(title);
  TextView info=new TextView(this);info.setText("동의받은 생활 녹음만 수집. 업무·통화 제외. 음성은 기기 내부에서 처리. AI 자동 전송은 이 통합 후보에서 아직 미지원.");root.addView(info);
  state=new TextView(this);root.addView(state);notice=new TextView(this);root.addView(notice);
  button("녹음 시작",()->new AlertDialog.Builder(this).setMessage("녹음 대상의 동의를 확인했나요?").setPositiveButton("동의 · 시작",(d,w)->startCapture()).setNegativeButton("취소",null).show());
  button("녹음 중지",()->{startService(new Intent(this,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.STOP));msg("녹음 중지 요청");});
  button("삼성 음성 녹음 가져오기",()->startActivityForResult(MoaVoiceImport.picker(),41));
  button("모아 녹음 선택",()->{File[] f=new File(getNoBackupFilesDir(),"myvoice_capture").listFiles((dir,n)->n.endsWith(".wav"));if(f==null||f.length==0){msg("완료 녹음 없음");return;}Arrays.sort(f,(a,c)->Long.compare(c.lastModified(),a.lastModified()));String[] names=new String[f.length];for(int i=0;i<f.length;i++)names[i]=f[i].getName();new AlertDialog.Builder(this).setItems(names,(d,i)->{selected=Uri.fromFile(f[i]);msg("녹음 선택 완료");}).show();});
  button("무료 Whisper 모델 다운로드 열기",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(MyVoiceModel.URL))));
  button("다운로드한 모델 설치",()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),42));
  button("선택 녹음 한국어로 전사",()->{Uri u=selected;if(u==null){msg("먼저 녹음 선택");return;}run("기기 내부 음성 분석",()->transcribe(u),true);});
  draft=new EditText(this);draft.setHint("내 한국어 발화 · 검토 초안");draft.setMinLines(5);root.addView(draft);
  approve=new CheckBox(this);approve.setText("본인 발화와 개인정보 제거 확인 · 텍스트 공유 동의");root.addView(approve);
  draft.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int c){approve.setChecked(false);}public void afterTextChanged(android.text.Editable e){}});
  button("검토 초안 로컬 저장",()->{String t=draft.getText().toString();if(t.trim().isEmpty()){msg("초안 없음");return;}run("저장 중",()->{File dir=new File(getNoBackupFilesDir(),"myvoice_host_v1");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("DIR");android.util.AtomicFile a=new android.util.AtomicFile(new File(dir,"draft.txt"));FileOutputStream out=a.startWrite();try{out.write(t.getBytes(java.nio.charset.StandardCharsets.UTF_8));a.finishWrite(out);}catch(Exception e){a.failWrite(out);throw e;}return "로컬 저장 완료";},false);});
  button("검토한 텍스트 ChatGPT에 공유",()->{if(!approve.isChecked()){msg("본인 발화 및 개인정보 확인 필요");return;}String t=draft.getText().toString().trim();if(t.isEmpty()){msg("초안 없음");return;}if(t.length()>12000){msg("12,000자 이하로 나누세요");return;}startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,"다음 본인 발화를 자연스러운 미국 영어 회화, 문어체, 문장 구조, 질문·답변 연습으로 만들어 줘.\n"+t),"ChatGPT 선택"));});
  button("기존 모아로 돌아가기",this::finish);
  File saved=new File(getNoBackupFilesDir(),"myvoice_host_v1/draft.txt");if(saved.isFile())try(BufferedReader r=new BufferedReader(new FileReader(saved))){StringBuilder s=new StringBuilder();String line;while((line=r.readLine())!=null&&s.length()<500000)s.append(line).append('\n');draft.setText(s.toString());}catch(IOException ignored){}
  h.post(tick);
 }
 private String transcribe(Uri u)throws Exception{if(!MyVoiceModel.available(this))throw new IOException("MODEL_REQUIRED");StringBuilder text=new StringBuilder();MyVoicePcmDecoder.Consumer c=f->{JSONArray a=new JSONArray(MoaWhisperNative.transcribe(MyVoiceModel.file(this),f,4));for(int i=0;i<a.length();i++){String s=a.getJSONObject(i).getString("text").trim();if(!s.isEmpty())text.append(s).append('\n');if(text.length()>500000)throw new IOException("TEXT_LIMIT");}};if("file".equals(u.getScheme())&&u.getPath()!=null&&new File(u.getPath()).getCanonicalFile().getParentFile().equals(new File(getNoBackupFilesDir(),"myvoice_capture").getCanonicalFile()))c.accept(new File(u.getPath()));else MyVoicePcmDecoder.decode(this,u,c);return text.toString();}
 private void startCapture(){ArrayList<String> p=new ArrayList<>();if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)p.add(android.Manifest.permission.RECORD_AUDIO);if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)p.add(android.Manifest.permission.POST_NOTIFICATIONS);if(!p.isEmpty()){requestPermissions(p.toArray(new String[0]),43);return;}try{startForegroundService(new Intent(this,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.START).putExtra("consent",true));}catch(Exception e){msg("녹음 시작 실패");}}
 @Override public void onRequestPermissionsResult(int c,String[] p,int[] g){super.onRequestPermissionsResult(c,p,g);if(c==43){if(g.length==0)return;for(int v:g)if(v!=PackageManager.PERMISSION_GRANTED){msg("녹음 권한 거부");return;}startCapture();}}
 @Override protected void onActivityResult(int c,int r,Intent data){super.onActivityResult(c,r,data);if(r!=RESULT_OK||data==null||data.getData()==null)return;Uri u=data.getData();if(c==42)run("모델 SHA-256 검증 및 설치",()->{MyVoiceModel.install(this,u);return "모델 설치 완료";},false);if(c==41)new AlertDialog.Builder(this).setMessage("동의받은 생활 녹음만 가져올까요?").setPositiveButton("가져오기",(d,w)->run("음성파일 가져오기",()->{MoaVoiceImport.Result a=MoaVoiceImport.importAudio(this,u,true,1024L*1024*1024);selected=Uri.fromFile(a.file);return a.duplicate?"동일 녹음 선택":"가져오기 완료";},false)).setNegativeButton("취소",null).show();}
 @Override protected void onDestroy(){h.removeCallbacks(tick);worker.shutdownNow();super.onDestroy();}
}
