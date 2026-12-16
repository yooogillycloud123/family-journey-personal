package com.juhyeon.familyjournea.myvoice;
import android.content.*;
import java.net.*;
/** Only fixed stage/type codes, never request text, account, token or raw response. */
final class VoiceAi943Diag{
 static String classify(Throwable e){String reason=VoiceRepair1007.ioReason(e);if(!reason.isEmpty())return reason;for(Throwable t=e;t!=null;t=t.getCause()){if(t instanceof java.net.SocketTimeoutException)return "SOCKET_TIMEOUT";if(t instanceof java.util.concurrent.TimeoutException)return "ENGINE_INIT_TIMEOUT";if(t instanceof java.net.UnknownHostException)return "DNS";if(t instanceof javax.net.ssl.SSLException)return "TLS";if(t instanceof java.io.InterruptedIOException||t instanceof InterruptedException)return "INTERRUPTED";if(t instanceof java.net.SocketException)return "SOCKET";if(t instanceof java.io.EOFException)return "STREAM_EOF";if(t instanceof org.json.JSONException)return "JSON_PARSE";if(t.getCause()==t)break;}for(Throwable t=e;t!=null;t=t.getCause()){if(t instanceof ReflectiveOperationException)return "ENGINE_REFLECTION";if(t instanceof IllegalStateException)return "ENGINE_STATE";if(t instanceof java.io.IOException&&t.getCause()==null)return "IO_ERROR";if(t.getCause()==t)break;}return "UNCLASSIFIED";}
 static void save(Context c,String stage,Throwable e){c.getSharedPreferences("myvoice_ai_diag943",0).edit().putString("stage",stage).putString("kind",classify(e)).putLong("at",System.currentTimeMillis()).apply();}
 static void clear(Context c){c.getSharedPreferences("myvoice_ai_diag943",0).edit().clear().apply();}
 static String describe(Context c){android.content.SharedPreferences p=c.getSharedPreferences("myvoice_ai_diag943",0);String s=p.getString("stage","");return s.isEmpty()?"이전 응답 미확인 건은 상세 원인 기록 없음":new java.text.SimpleDateFormat("MM-dd HH:mm:ss",java.util.Locale.KOREA).format(new java.util.Date(p.getLong("at",0)))+" · "+s+" · "+p.getString("kind","UNCLASSIFIED");}
}
