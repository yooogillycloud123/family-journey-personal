package com.juhyeon.familyjournea.myvoice;
import android.appwidget.*;import android.content.*;import android.widget.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
public final class QuickRecord943Widget extends AppWidgetProvider{
 static void update(Context c,AppWidgetManager m,int[] ids){boolean live=MyVoiceRecorderService.isRecording(),busy=MyVoiceRecorderService.isSessionBusy941();for(int id:ids){RemoteViews v=new RemoteViews("android",android.R.layout.simple_list_item_1);v.setTextViewText(android.R.id.text1,live?"모아 · 종료·저장":busy?"모아 · 처리 중":"모아 · 녹음 시작");v.setOnClickPendingIntent(android.R.id.text1,QuickRecord943Controls.action(c,9433,"toggle"));m.updateAppWidget(id,v);}}
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c,m,ids);}
}
