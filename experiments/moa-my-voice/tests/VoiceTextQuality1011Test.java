package com.juhyeon.familyjournea.myvoice;

public final class VoiceTextQuality1011Test {
 private static void yes(boolean value,String label){if(!value)throw new AssertionError(label);}
 public static void main(String[] args){
  String sentence="Please close the door.";
  String loop=(sentence+" ").repeat(6).trim();
  yes(VoiceTextQuality1011.unsupportedRepeat("문 좀 닫아 줘.",loop),"reject unsupported loop");
  yes(!VoiceTextQuality1011.unsupportedRepeat("문 좀 닫아 줘.",sentence),"keep normal");
  yes(!VoiceTextQuality1011.unsupportedRepeat("문 좀 닫아 줘. ".repeat(6),loop),"preserve actual repeated speech");
  yes(!VoiceTextQuality1011.unsupportedRepeat("문 좀 닫아 줘 ".repeat(6),loop),"preserve punctuation-free repeated speech");
  yes(!VoiceTextQuality1011.unsupportedRepeat("문 좀 닫아 줘.",sentence+" "+sentence),"do not reject normal brief repetition");
  yes(!VoiceTextQuality1011.unsupportedRepeat("아니 아니 아니 아니","No. No. No. No."),"keep short reactions");
  System.out.println("R1011_RECORDING_REPEAT_FIXTURE_PASS");
 }
}
