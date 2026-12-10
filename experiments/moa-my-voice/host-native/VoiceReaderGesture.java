package com.juhyeon.familyjournea.myvoice;
/** Gesture direction is independent of Android; vertical reading and taps are never navigation. */
final class VoiceReaderGesture{
 static int direction(float dx,float dy,float minimum){
  if(Math.abs(dx)<minimum||Math.abs(dx)<=Math.abs(dy)*1.5f)return 0;
  return dx<0?1:-1;
 }
}
