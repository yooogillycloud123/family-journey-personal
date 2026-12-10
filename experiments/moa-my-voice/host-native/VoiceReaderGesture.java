package com.juhyeon.familyjournea.myvoice;
/** One adjacent page at a time, distance + optional velocity, no multi-index jumps. */
final class VoiceReaderGesture{
 static int direction(float dx,float dy,float minimum){if(Math.abs(dx)<minimum||Math.abs(dx)<=Math.abs(dy)*1.5f)return 0;return dx<0?1:-1;}
 static boolean commit(float dx,float dy,float velocity,int width,int density,boolean inertia){if(width<=0||direction(dx,dy,12*density)==0)return false;return Math.abs(dx)>=width*.28f||(inertia&&Math.abs(dx)>=24*density&&Math.abs(velocity)>=550*density&&Math.signum(dx)==Math.signum(velocity));}
 static long duration(float from,float to,float velocity,int width,boolean inertia){float remaining=Math.abs(to-from);if(width<=0)return 180;if(!inertia)return 210;float speed=Math.max(width*1.4f,Math.abs(velocity));return Math.max(100,Math.min(330,Math.round(1000f*remaining/speed)));}
}
