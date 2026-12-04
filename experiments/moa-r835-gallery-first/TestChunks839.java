package com.juhyeon.familyjournea.ai;
import java.util.*;
public final class TestChunks839 {
 private static void test(String s,String... wanted){ArrayList<String> a=MoaChunks839.select(s);if(a.isEmpty()||a.size()>16)throw new AssertionError(a);for(String p:a)if(!MoaChunks839.valid(p))throw new AssertionError(p);for(String p:wanted)if(!a.contains(p))throw new AssertionError(p+" missing from "+a);}
 public static void main(String[] args){
  test("I can see the dog leaning forward.","i can see","leaning forward","lean forward");
  test("Can you make some room on the couch?","can you","make some room","on the couch");
  test("She is holding a baby on her lap.","holding a baby","hold a baby","on her lap");
  test("I've got the keys.","i've got");
  test("Take your time! No worries.","take your time","no worries");
  test("We put it away before going to bed.","put it away");
  test("This is a sentence that is far too long for a useful precise search.");
  if(MoaChunks839.valid("This is way too long for a search"))throw new AssertionError("long query accepted");
  if(MoaChunks839.valid("Hello / world")||MoaChunks839.valid("123")||MoaChunks839.valid("안녕하세요")||MoaChunks839.valid(""))throw new AssertionError("invalid query accepted");
  if(!MoaChunks839.valid("I've got the keys")||!MoaChunks839.valid("lean forward"))throw new AssertionError("valid query rejected");
  System.out.println("R839_SHORT_PHRASE_TEST_PASS");
 }
}
