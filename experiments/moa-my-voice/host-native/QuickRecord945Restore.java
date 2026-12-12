package com.juhyeon.familyjournea.myvoice;
import android.content.*;
/** Explicit user opted-in restoration. No microphone, no hidden service, no force-stop bypass. */
public final class QuickRecord945Restore extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){if(i==null)return;String action=i.getAction();if("com.juhyeon.familyjournea.MOA_QUICK_DISMISSED".equals(action)){android.content.SharedPreferences p=c.getSharedPreferences("myvoice_quick943",0);if(p.getBoolean("restore945",false)&&p.getBoolean("idle",false))QuickRecord943Controls.refresh(c);}
 else if(Intent.ACTION_BOOT_COMPLETED.equals(action)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(action))QuickRecord943Controls.refresh(c);}
}
