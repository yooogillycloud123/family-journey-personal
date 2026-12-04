package com.juhyeon.familyjournea.ai;
import java.util.*;
public final class TestCaption845{
 public static void main(String[] args){
  String sample="WEBVTT\n\n00:00:01.500 --> 00:00:03.200\nCould you put\nit away?\n\n00:00:04.000 --> 00:00:05.000\nLet's lean\n\n00:00:05.100 --> 00:00:07.000\nforward a little.\n\n00:00:20.000 --> 00:00:22.000\nWe have a seat.\n";
  ArrayList<MoaCaptionIndex845.Cue> a=MoaCaptionIndex845.parse(sample);
  if(a.size()!=4)throw new AssertionError(a.size());
  if(MoaCaptionIndex845.find(a,"put it away",10).get(0).start!=1500)throw new AssertionError("exact");
  if(MoaCaptionIndex845.find(a,"lean forward",10).get(0).start!=4000)throw new AssertionError("across adjacent cue");
  if(!MoaCaptionIndex845.find(a,"put it",10).get(0).text.contains("put it"))throw new AssertionError();
  if(!MoaCaptionIndex845.find(a,"little we",10).isEmpty())throw new AssertionError("distant cues");
  if(!MoaCaptionIndex845.find(a,"seats",10).isEmpty())throw new AssertionError("word boundary");
  if(!MoaCaptionIndex845.videoId("https://www.youtube.com/watch?v=abcdefghijk").equals("abcdefghijk"))throw new AssertionError("url");
  if(!MoaCaptionIndex845.videoId("https://youtu.be/abcdefghijk").equals("abcdefghijk"))throw new AssertionError("short url");
  if(!MoaCaptionIndex845.videoId("https://www.youtube.com.evil.test/watch?v=abcdefghijk").isEmpty())throw new AssertionError("host");
  if(!MoaCaptionIndex845.link("abcdefghijk",1500).equals("https://www.youtube.com/watch?v=abcdefghijk&t=1s"))throw new AssertionError("timestamp");
  System.out.println("R845_AUTHORIZED_LOCAL_CAPTION_INDEX_PASS");
 }
}
