package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.os.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
/** Exported optional launcher entry: never starts recording merely from external intent. */
public final class QuickRecord943GestureActivity extends Activity{
 @Override public void onCreate(Bundle b){super.onCreate(b);if(getSharedPreferences("myvoice_quick943",0).getBoolean("lock947",false)){setShowWhenLocked(true);setTurnScreenOn(true);getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);KeyguardManager k=getSystemService(KeyguardManager.class);if(k!=null&&k.isDeviceLocked()){startActivity(QuickRecord941Access.intent(this,"toggle").putExtra("manual963",true));finish();return;}}boolean live=MyVoiceRecorderService.isRecording();new AlertDialog.Builder(this).setTitle("모아 빠른 녹음").setMessage(live?"현재 녹음을 종료하고 저장할까요?":"동의받은 생활 녹음을 시작할까요?").setPositiveButton(live?"종료 · 저장":"녹음 시작",(d,w)->{startActivity(QuickRecord941Access.intent(this,live?"stop":"start"));finish();}).setNegativeButton("취소",(d,w)->finish()).setOnCancelListener(d->finish()).show();}
}
