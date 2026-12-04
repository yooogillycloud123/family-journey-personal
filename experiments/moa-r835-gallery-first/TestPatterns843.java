package com.juhyeon.familyjournea.ai;
import java.util.*;
public class TestPatterns843{
 static Set<String> q(String s){Set<String> q=new HashSet<>();int end=-1;for(MoaPatterns843.Hit h:MoaPatterns843.matches(s)){if(h.start<end||h.end>s.length()||!MoaPatterns843.safeQuery(h.query))throw new AssertionError("invalid span");if(!s.substring(h.start,h.end).replace('’','\'').equalsIgnoreCase(h.query))throw new AssertionError("wrong span");end=h.end;q.add(h.query.toLowerCase(Locale.US));}return q;}
 static void test(String s,String... needed){Set<String> qs=q(s);for(String x:needed)if(!qs.contains(x))throw new AssertionError(x+" absent: "+qs);}
 public static void main(String[] args){
  test("I can see one looking down at the bin and the other looking up at the camera.","i can see","looking down at","the other","looking up at");
  test("Two objects are beside several pink boxes. The one on the left rests on a flat box; the other on the right is closed.","beside","on the left","the other","on the right");
  test("Could you put it away? I’ve already eaten. She's in the car.","could you","put it away","i've already","in the car");
  test("She is leaning forward. We got there in time.","leaning forward","in time");
  test("You should take your time. I’d say it is ready.","you should","take your time","i'd say");
  Set<String> bad=q("By the pink box, beside several items, on a flat surface, My note says hello.");
  for(String x:Arrays.asList("by the pink","beside several","on a flat","my note says","several"))if(bad.contains(x)||MoaPatterns843.safeQuery(x))throw new AssertionError("fragment "+x);
  if(MoaPatterns843.safeQuery("private arbitrary name")||MoaPatterns843.safeQuery(""))throw new AssertionError("unsafe");
  for(MoaPatterns843.Rule r:MoaPatterns843.relevant("Could you put it away?",3))if(r.meaning.isEmpty()||r.variationKo.isEmpty()||r.variation.isEmpty())throw new AssertionError("grammar");
  if(MoaPatterns843.relevant("She is leaning forward.",3).stream().noneMatch(r->r.query.equals("is leaning")))throw new AssertionError("tense grammar lost");
  if(q("I'm going to the store.").contains("i'm going to"))throw new AssertionError("movement misclassified");
  test("I'm going to call you.","i'm going to");
  System.out.println("R843_CONTEXT_MATCH_DIRECT_QUERY_GRAMMAR_PASS");
 }
}
