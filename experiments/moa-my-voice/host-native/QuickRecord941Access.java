package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.widget.Toast;
/** User-installed entry points only. Existing app shortcuts are not removed. */
final class QuickRecord941Access {
 static Intent intent(Context c,String mode){return new Intent(c,QuickRecord941Activity.class).setAction(Intent.ACTION_VIEW).putExtra("mode941",mode).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);}
 static void settings(Activity a){
  new AlertDialog.Builder(a).setTitle("앱 밖에서 모아 녹음")
   .setMessage("빠른 설정 타일 또는 홈 화면 바로가기를 추가하세요. 시작 후 다른 앱이나 화면 잠금 상태에서도 기존 녹음 서비스를 사용합니다. 녹음 중 알림의 종료 · 저장을 누르면 기존 자동 학습으로 연결됩니다. 삼성 측면 버튼의 바로가기 지원은 기기 설정에 따라 다릅니다.")
   .setPositiveButton("빠른 설정 타일",(d,w)->addTile(a))
   .setNeutralButton("홈 바로가기",(d,w)->pin(a))
   .setNegativeButton("위젯 · 알림 · 제스처",(d,w)->QuickRecord943Controls.settings(a)).show();
 }
 static boolean publish945(Activity a){try{ShortcutManager sm=a.getSystemService(ShortcutManager.class);if(sm==null)return false;Intent main=a.getPackageManager().getLaunchIntentForPackage(a.getPackageName());ShortcutInfo.Builder builder=new ShortcutInfo.Builder(a,"moa_myvoice_quick941").setShortLabel("MOA 녹음 시작·종료").setLongLabel("MOA 빠른 생활 녹음 시작 · 종료 저장").setIcon(Icon.createWithResource(a,android.R.drawable.ic_btn_speak_now)).setIntent(intent(a,"toggle"));if(main!=null&&main.getComponent()!=null)builder.setActivity(main.getComponent());return sm.addDynamicShortcuts(java.util.Collections.singletonList(builder.build()));}catch(Exception e){return false;}}
 private static void pin(Activity a){
  try{
   ShortcutManager sm=a.getSystemService(ShortcutManager.class);
   if(sm==null||!sm.isRequestPinShortcutSupported()){toast(a,"현재 홈 앱에서 바로가기 고정을 지원하지 않습니다.");return;}
   ShortcutInfo shortcut=new ShortcutInfo.Builder(a,"moa_myvoice_quick941").setShortLabel("모아 녹음").setLongLabel("모아 녹음 시작 · 종료").setIcon(Icon.createWithResource(a,android.R.drawable.ic_btn_speak_now)).setIntent(intent(a,"toggle")).build();
   try{sm.addDynamicShortcuts(java.util.Collections.singletonList(shortcut));}catch(Exception ignored){}
   toast(a,sm.requestPinShortcut(shortcut,null)?"홈 화면 추가 요청 · 시스템에서 확인하세요.":"홈 바로가기 요청 실패");
  }catch(Exception e){toast(a,"바로가기 설정 실패 · "+e.getClass().getSimpleName());}
 }
 private static void addTile(Activity a){
  if(Build.VERSION.SDK_INT>=33){
   try{StatusBarManager sb=a.getSystemService(StatusBarManager.class);if(sb!=null){sb.requestAddTileService(new ComponentName(a,QuickRecord941Tile.class),"모아 녹음",Icon.createWithResource(a,android.R.drawable.ic_btn_speak_now),a.getMainExecutor(),result->toast(a,"빠른 설정 패널에서 모아 녹음 타일을 확인하세요."));return;}}catch(Exception ignored){}
  }
  toast(a,"상단 패널 두 번 내리기 → 편집 → 모아 녹음 타일 추가");
 }
 private static void toast(Context c,String text){Toast.makeText(c,text,Toast.LENGTH_LONG).show();}
}
