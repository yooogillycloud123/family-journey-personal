package com.juhyeon.familyjournea.ai;
public final class TestGuide865 {
 static void require(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  String reading="A child appears to be held. Keeping a load close can reduce the turning force.";
  String story="Can you hold the baby for a minute?",q="Would you like me to take over?";
  MoaGuide865 r=MoaGuide865.parse("[R865:READ]\nKeeping a load close can reduce the turning force.\nKeeping a load close → 무게를 가까이 유지하는 것 / can reduce → 무엇을 줄일까? / the turning force → 회전력을.",reading,story,q);
  require(r!=null&&r.forTab("독해")&&!r.forTab("이야기")&&r.kind.equals("READ"));
  require(MoaGuide865.parse("[R865:READ]\nUnrelated invented sentence.\n충분한 설명 문장입니다.",reading,story,q)==null);
  require(MoaGuide865.parse("on the right",reading,story,q)==null);
  MoaGuide865 s=MoaGuide865.parse("[R865:STORY]\n"+story+"\nCan you → 부탁의 틀 / hold the baby → 행동 / for a minute → 지속 시간.",reading,story,q);
  require(s!=null&&s.forTab("이야기"));
  MoaGuide865 a=MoaGuide865.parse("[R865:ASK]\n"+q+"\nWould you like me to → 도움을 제안하기 / take over → 대신 맡기.",reading,story,q);
  require(a!=null&&a.forTab("독해")&&a.forTab("이야기"));
  require(MoaGuide865.parse("[R865:ASK]\n"+story+"\n다른 질문의 해설입니다.",reading,story,q)==null);
  System.out.println("R865_ACTUAL_SOURCE_ANCHORED_GUIDE_FIXTURES_PASS");
 }
}
