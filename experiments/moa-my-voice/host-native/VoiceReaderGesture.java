package com.juhyeon.familyjournea.myvoice;
/** Gesture direction is independent of Android; vertical reading and taps are never navigation. */
final class VoiceReaderGesture{
 static int direction(float dx,float dy,float minimum){
  if(Math.abs(dx)<minimum||Math.abs(dx)<=Math.abs(dy)*1.5f)return 0;
  return dx<0?1:-1;
 }
 static int steps(float dx,long millis,int width,boolean inertia){if(!inertia||width<=0||millis<=0)return 1;float travel=Math.abs(dx)/width,speed=Math.abs(dx)*1000f/(millis*width);return speed>=3.2f&&travel>=.28f?Math.min(5,Math.max(2,Math.round(speed))):1;}
}
