package com.juhyeon.familyjournea.ai;
import java.util.*;
public class TestRecommend859{
 public static void main(String[] args){
  String s="I can see a child. I can see them holding on to the blue handle. Then the little one falls down. I see them lean down low by the car. The ball pit is up front and the slide farther back. What a pair of cuties! I took a picture with my family. They are down on their knees. Can you give them some room?";
  List<MoaRecommend859.Hit> hits=MoaRecommend859.recommend(s);Set<String> keys=new HashSet<>();
  for(MoaRecommend859.Hit h:hits){if(!keys.add(h.query.toLowerCase(Locale.US)))throw new AssertionError("duplicate");if(!s.substring(h.start,h.end).equals(h.source))throw new AssertionError("span");}
  for(String q:new String[]{"hold on to","fall down","lean down","up front","farther back","a pair of","take a picture with","on their knees","give them some room"})if(!keys.contains(q))throw new AssertionError(q);
  if(hits.get(0).query.equalsIgnoreCase("I can see"))throw new AssertionError("basic priority");
  System.out.println("R859_CONTEXTUAL_RECOMMENDATION_PRIORITY_AND_SPANS_PASS "+keys.size());
 }
}
