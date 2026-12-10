package com.juhyeon.familyjournea.myvoice;
import java.util.*;
import java.util.regex.*;
/** Supplemental conservative source-anchored grammar, not generated speech. */
final class VoiceGrammar907 {
 static void rule(List<String> out,String en,String regex,String note,String example){Matcher m=Pattern.compile(regex,Pattern.CASE_INSENSITIVE).matcher(en);if(m.find())out.add(m.group()+" · "+note+"\n연습 예문: "+example);}
 static List<String> explain(String en){ArrayList<String> out=new ArrayList<>();if(en==null)return out;
 rule(out,en,"\\b(?:I['’]ve|you['’]ve|we['’]ve|they['’]ve|have|has)\\s+been\\s+\\w+ing\\b","현재완료진행: 과거부터 지금까지 계속하는 행동.","I've been studying English. — 계속 영어를 공부해 왔어.");
 rule(out,en,"\\b(?:I['’]m|you['’]re|we['’]re|they['’]re|he['’]s|she['’]s|is|are|am)\\s+\\w+ing\\b","현재진행: 지금 진행되는 행동을 나타내는 형태.","She's eating. — 밥을 먹고 있어.");
 rule(out,en,"\\b(?:I['’]ll|you['’]ll|we['’]ll|they['’]ll|he['’]ll|she['’]ll|will)\\s+[a-z]+\\b","will + 동사원형: 미래, 의지 또는 순간 결정.","I'll call you later. — 나중에 전화할게.");
 rule(out,en,"\\b(?:can|could|should|would|might|must|may)\\s+(?:not\\s+)?[a-z]+\\b","조동사 + 동사원형: 가능, 요청, 의무 등은 조동사와 문맥에 따라 구분.","Could you help me? — 좀 도와줄래?");
 rule(out,en,"\\b(?:want|wants|wanted|need|needs|needed|try|tries|tried)\\s+to\\s+[a-z]+\\b","동사 + to 부정사: 하고 싶은 일, 필요, 시도 등을 연결.","I want to learn more. — 더 배우고 싶어.");
 rule(out,en,"\\bget\\s+up\\b","구동사 get up: 일어나다.","I get up early. — 일찍 일어나.");
 rule(out,en,"\\b(?:in everyday life|in the morning|at night|a cup of)\\b","전치사 또는 수량 덩어리: 단어 하나씩보다 전체 표현으로 기억.","I drink coffee in the morning. — 아침에 커피를 마셔.");
 return out;
 }
}