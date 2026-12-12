package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.os.*;
import android.service.quicksettings.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
/** System-owned, signature-permission-protected tile. No microphone in TileService. */
public final class QuickRecord941Tile extends TileService {
 private final Handler h=new Handler(Looper.getMainLooper());
 private final Runnable refresh=new Runnable(){public void run(){update();h.postDelayed(this,400);}};
 private void update(){Tile t=getQsTile();if(t==null)return;boolean live=MyVoiceRecorderService.isRecording(),busy=MyVoiceRecorderService.isSessionBusy941();t.setLabel(live?"모아 녹음 종료":busy?"모아 녹음 처리 중":"모아 녹음 시작");t.setState(live?Tile.STATE_ACTIVE:busy?Tile.STATE_UNAVAILABLE:Tile.STATE_INACTIVE);t.updateTile();}
 @Override public void onStartListening(){super.onStartListening();h.removeCallbacks(refresh);refresh.run();}
 @Override public void onStopListening(){h.removeCallbacks(refresh);super.onStopListening();}
 @Override public void onDestroy(){h.removeCallbacksAndMessages(null);super.onDestroy();}
 @Override public void onClick(){super.onClick();if(isLocked()&&!getSharedPreferences("myvoice_quick943",0).getBoolean("lock947",false)){unlockAndRun(this::launch);}else launch();}
 private void launch(){
  boolean live=MyVoiceRecorderService.isRecording();
  if(!live&&MyVoiceRecorderService.isSessionBusy941()){update();return;}
  Intent i=QuickRecord941Access.intent(this,live?"stop":"start");
  if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,live?9412:9411,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  else startActivityAndCollapse(i);
 }
}
