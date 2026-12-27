package com.juhyeon.familyjournea.myvoice;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public final class VoiceLocalRun1017Test {
 static void yes(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void waitFor(CountDownLatch l){try{yes(l.await(5,TimeUnit.SECONDS),"timeout");}catch(InterruptedException e){throw new AssertionError(e);}}
 static void waitNative(CountDownLatch l){
  for(;;)try{if(!l.await(5,TimeUnit.SECONDS))throw new AssertionError("native timeout");return;}catch(InterruptedException ignored){}
 }
 public static void main(String[] args)throws Exception{
  // Old code admits a new job after Future.cancel(true), while old native work still runs.
  CountDownLatch started=new CountDownLatch(1),finishNative=new CountDownLatch(1),exited=new CountDownLatch(1);
  AtomicInteger activeId=new AtomicInteger(386733);
  FutureTask<Void> old=new FutureTask<>(()->{started.countDown();try{waitNative(finishNative);}finally{activeId.set(-1);exited.countDown();}return null;});
  Thread oldThread=new Thread(old);oldThread.start();waitFor(started);
  old.cancel(true);yes(old.isDone()&&exited.getCount()==1,"old race precondition");
  activeId.set(386730);finishNative.countDown();waitFor(exited);
  yes(activeId.get()==-1,"reproduce lost ownership of new job");
  oldThread.join();System.out.println("R1017_LEGACY_CANCEL_RACE_REPRODUCED");
  VoiceLocalRun1017 runs=new VoiceLocalRun1017();
  var first=runs.claim(386733);yes(first!=null,"claim");
  CountDownLatch attached=new CountDownLatch(1),nativeEnd=new CountDownLatch(1),detached=new CountDownLatch(1);
  Thread worker=new Thread(()->{yes(runs.attach(first),"attach");attached.countDown();try{waitNative(nativeEnd);}finally{runs.detach(first);detached.countDown();}});
  worker.start();waitFor(attached);
  yes(runs.stop(first)&&first.stopped(),"stop");
  yes(runs.claim(386730)==null&&!runs.release(first),"no early release/admission");
  nativeEnd.countDown();waitFor(detached);worker.join();
  yes(runs.claim(386730)==null,"await main release");
  yes(runs.release(first),"actual exit released");
  var second=runs.claim(386730);yes(second!=null,"next job accepted");
  yes(!runs.stop(first)&&!runs.release(first)&&!second.stopped(),"stale callbacks isolated");
  yes(runs.stop(second)&&!runs.attach(second)&&runs.release(second),"cancel before worker starts");
  var third=runs.claim(386733);yes(third!=null&&runs.attach(third),"next save accepted");
  runs.detach(third);yes(runs.release(third),"normal completion");
  System.out.println("R1017_CANCEL_OWNERSHIP_FIXTURE_PASS");
 }
}
