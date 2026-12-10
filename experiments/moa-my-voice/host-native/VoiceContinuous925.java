package com.juhyeon.familyjournea.myvoice;
import java.util.*;
/** Conservative sentence-boundary compaction. Preserve all above-threshold samples,
 * natural short pauses and source offsets; only exceptionally long quiet gaps between aligned words are reduced. */
final class VoiceContinuous925 {
 static final int RATE=24000, WINDOW=240, QUIET=96;
 static boolean quiet(short[] p,int lo,int hi){for(int i=lo;i<hi;i++)if(Math.abs((int)p[i])>QUIET)return false;return true;}
 static int first(short[] p){int n=Math.min(p.length/3,RATE);int i=0;while(i+WINDOW<=n&&quiet(p,i,i+WINDOW))i+=WINDOW;return i;}
 static int last(short[] p){int n=Math.min(p.length/3,RATE),i=p.length;while(i-WINDOW>=p.length-n&&quiet(p,i-WINDOW,i))i-=WINDOW;return i;}
 static final class Slice {final short[] pcm;final int from,to,gap;Slice(short[] p,int f,int t,int g){pcm=p;from=f;to=t;gap=g;}}
 static Slice slice(short[] p,int from,boolean hasPrev,boolean hasNext){
  int f=from,t=p.length;
  // Only quiet edges: never trim actual words or internal punctuation pauses.
  if(hasPrev&&from==0)f=Math.max(0,first(p)-RATE*55/1000);
  if(hasNext)t=Math.max(f+1,Math.min(p.length,last(p)+RATE*100/1000));
  // Minimum short sentence boundary pause, irrespective of original tail.
  int g=hasNext?RATE*65/1000:0;
  return new Slice(p,f,t,g);
 }
 static final class Joined {final short[] pcm;final int[] lo,hi,frames;final boolean partial;final int segments;Joined(short[] p,int[] l,int[] h,int[] f,boolean missing,int n){pcm=p;lo=l;hi=h;frames=f;partial=missing;segments=n;}}
 static final class Part {final short[] pcm;final int[] lo,hi,frame;final int base,end;Part(short[] p,int[] l,int[] h,int[] f,int b,int e){pcm=p;lo=l;hi=h;frame=f;base=b;end=e;}}
 static Part compact(Part p){
  // Only a >=700ms near-silent run between consecutive aligned word starts.
  // Retain 280ms of it, plus every nonquiet sample. Do not alter voice or pitch.
  ArrayList<int[]> cuts=new ArrayList<>();int priorEnd=0;
  for(int k=1;k<p.frame.length;k++){int start=Math.max(priorEnd,p.frame[k-1]+RATE*150/1000),end=Math.min(p.pcm.length,p.frame[k]-RATE*40/1000);
   if(end-start<RATE*700/1000)continue;int q=-1;
   for(int z=start;z+WINDOW<=end;z+=WINDOW){if(quiet(p.pcm,z,z+WINDOW)){if(q<0)q=z;}else if(q>=0){if(z-q>=RATE*700/1000){cuts.add(new int[]{q+RATE*140/1000,z-RATE*140/1000});priorEnd=z;}q=-1;}}
   if(q>=0&&end-q>=RATE*700/1000){int z=end-(end-q)%WINDOW;if(z-q>=RATE*700/1000){cuts.add(new int[]{q+RATE*140/1000,z-RATE*140/1000});priorEnd=z;}}
  }
  if(cuts.isEmpty())return p;int removed=0;for(int[] c:cuts)removed+=c[1]-c[0];short[] out=new short[p.pcm.length-removed];int prev=0,dest=0;for(int[] c:cuts){System.arraycopy(p.pcm,prev,out,dest,c[0]-prev);dest+=c[0]-prev;prev=c[1];}System.arraycopy(p.pcm,prev,out,dest,p.pcm.length-prev);
  int[] frames=p.frame.clone();for(int i=0;i<frames.length;i++){int delta=0;for(int[] c:cuts){if(frames[i]<=c[0])break;delta+=Math.min(frames[i],c[1])-c[0];}frames[i]-=delta;}
  return new Part(out,p.lo,p.hi,frames,p.base,p.end);
 }
 static Joined join(String text,int offset,List<Part> parts){
  ArrayList<Slice> slices=new ArrayList<>();ArrayList<Integer> lo=new ArrayList<>(),hi=new ArrayList<>(),fr=new ArrayList<>();int total=0;boolean partial=false;
  for(int j=0;j<parts.size();j++){Part p=compact(parts.get(j));int seek=Math.max(0,offset-p.base),ix=0;while(ix<p.lo.length&&p.hi[ix]<=seek)ix++;
   if(seek>0&&(ix==p.lo.length||p.lo[ix]>seek))throw new IllegalArgumentException("seek alignment");
   Slice s=slice(p.pcm,seek==0?0:p.frame[ix],j>0,j+1<parts.size());slices.add(s);
   boolean[] covered=new boolean[p.end-p.base];for(int k=0;k<p.lo.length;k++)for(int z=p.lo[k];z<p.hi[k];z++)covered[z]=true;
   for(int k=Math.max(0,seek);k<covered.length;k++)if(!covered[k]&&Character.isLetterOrDigit(text.charAt(p.base+k))){partial=true;break;}
   for(int k=ix;k<p.lo.length;k++){int l=Math.max(offset,p.base+p.lo[k])-offset,h=p.base+p.hi[k]-offset;if(h<=l)continue;
    lo.add(l);hi.add(h);fr.add(total+Math.max(0,Math.min(s.to-s.from-1,p.frame[k]-s.from)));}
   total=Math.addExact(total,s.to-s.from+s.gap);if(total>RATE*600)throw new IllegalArgumentException("joined PCM limit");
  }
  short[] pcm=new short[total];int dest=0;for(Slice s:slices){System.arraycopy(s.pcm,s.from,pcm,dest,s.to-s.from);dest+=s.to-s.from+s.gap;}
  return new Joined(pcm,ints(lo),ints(hi),ints(fr),partial,parts.size());
 }
 static int[] ints(List<Integer> list){int[] a=new int[list.size()];for(int i=0;i<a.length;i++)a[i]=list.get(i);return a;}
}
