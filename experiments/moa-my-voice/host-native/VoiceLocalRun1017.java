package com.juhyeon.familyjournea.myvoice;

/** A cancelled Future can be done before its native worker has returned.
 * Hold ownership until the worker actually exits and the main thread releases it.
 * No changes to audio, model, inference or checkpoint formats. */
final class VoiceLocalRun1017 {
 static final class Token {
  final int id;
  private volatile boolean stopped;
  private Thread thread;
  private Token(int id){this.id=id;}
  boolean stopped(){return stopped;}
 }
 private Token active;
 synchronized Token claim(int id){
  if(active!=null)return null;
  active=new Token(id);return active;
 }
 synchronized boolean attach(Token token){
  if(active!=token||token.stopped)return false;
  token.thread=Thread.currentThread();return true;
 }
 synchronized boolean stop(Token token){
  if(token==null||active!=token||token.stopped)return false;
  token.stopped=true;
  if(token.thread!=null)token.thread.interrupt();
  return true;
 }
 synchronized void detach(Token token){
  if(active==token)token.thread=null;
 }
 synchronized boolean release(Token token){
  if(active!=token||token.thread!=null)return false;
  active=null;return true;
 }
}
