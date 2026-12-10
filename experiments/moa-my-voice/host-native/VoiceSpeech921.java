package com.juhyeon.familyjournea.myvoice;
import java.util.*;
import java.util.regex.*;
/** Conservative optional spoken practice. Original card and source offsets remain immutable. */
final class VoiceSpeech921 {
 static final class Lesson {
  final String original,spoken,note;
  Lesson(String original,String spoken,String note){this.original=original;this.spoken=spoken;this.note=note;}
  boolean changed(){return !original.equals(spoken);}
 }
 private static final String VERBS="do|go|get|have|make|take|see|call|ask|tell|say|eat|drink|sleep|leave|come|help|try|play|watch|read|learn|study|wait|start|finish|buy|bring|pick|check|look|meet|drive|talk|stay|find|open|close|wash|clean|cook|give|put|move|send|show|use|keep|stop|walk|run|be";
 private static final Pattern GOING=Pattern.compile("(?i)\\b(am|is|are|was|were|I'm|you're|we're|they're|he's|she's|it's)\\s+going\\s+to\\s+(?=("+VERBS+")\\b)");
 private static final Pattern QUESTION=Pattern.compile("(?i)^(What|When|Where|How|Why)\\s+(are|is|am|was|were)\\s+(you|we|they|he|she|I|it)\\s+going\\s+to\\s+(?=("+VERBS+")\\b)");
 private static final Pattern WANT=Pattern.compile("(?i)\\b(I|you|we|they)\\s+want\\s+to\\s+(?=("+VERBS+")\\b)");
 private static final Pattern WANTQ=Pattern.compile("(?i)^Do\\s+(you|we|they)\\s+want\\s+to\\s+(?=("+VERBS+")\\b)");
 private static final Pattern GOT=Pattern.compile("(?i)\\b(I|you|we|they)'ve\\s+got\\s+to\\s+(?=("+VERBS+")\\b)");
 private static final Pattern HAVE=Pattern.compile("(?i)\\b(I|you|we|they)\\s+have\\s+to\\s+(?=("+VERBS+")\\b)");
 static Lesson lesson(String raw){
  String original=raw==null?"":raw.trim();
  String spoken=original;
  ArrayList<String> notes=new ArrayList<>();
  // Avoid changing quoted, hypothetical, contrastively emphasized or multiline text.
  if(!original.isEmpty()&&original.length()<=600&&!original.contains("\"")&&!original.contains("“")&&!original.contains("”")&&!original.contains("\n")){
   Matcher q=QUESTION.matcher(spoken);String next=q.replaceFirst("$1 $2 $3 gonna ");
   next=GOING.matcher(next).replaceAll("$1 gonna ");
   if(!next.equals(spoken)){notes.add("going to + 동사 → gonna: 미래 의도 표현의 비격식 발음 예시. 장소로 이동하는 going to에는 적용하지 않아요.");spoken=next;}
   next=WANTQ.matcher(spoken).replaceFirst("Do $1 wanna ");
   next=WANT.matcher(next).replaceAll("$1 wanna ");
   if(!next.equals(spoken)){notes.add("want to + 동사 → wanna: 자연스러운 회화 축약의 한 예시입니다.");spoken=next;}
   next=GOT.matcher(spoken).replaceAll("$1've gotta ");
   if(!next.equals(spoken)){notes.add("have got to → gotta: 의무를 표현하는 비격식 회화의 축약입니다.");spoken=next;}
   if(Pattern.compile("(?i)\\bwhat\\s+are\\s+you\\b").matcher(original).find())notes.add("what are you: 기능어 are와 you가 약해지고 앞뒤 소리가 이어질 수 있어요. 강세는 문맥에 따라 달라집니다.");
   if(Pattern.compile("(?i)\\b(did|would|could)\\s+you\\b").matcher(original).find())notes.add("did you / would you / could you: /d/와 /j/가 만나 /dʒ/에 가까워질 수 있어요. 원래 철자는 유지합니다.");
   if(HAVE.matcher(spoken).find())notes.add("have to: /v/가 약해져 /f/처럼 들릴 수 있어요. 철자는 유지합니다.");
  }
  if(notes.isEmpty())notes.add("이 문장은 철자를 임의로 바꾸지 않습니다. 의미 단위로 이어 듣고, 중요 단어와 약한 기능어의 차이를 들어 보세요.");
  return new Lesson(original,spoken,String.join("\n\n",notes));
 }
 static ArrayList<String> sentences(String text){ArrayList<String> out=new ArrayList<>();for(int[] p:VoiceAudio917.parts(text))out.add(text.substring(p[0],p[1]));return out;}
 static LinkedHashSet<String> preparation(List<String> texts){LinkedHashSet<String> originals=new LinkedHashSet<>(),variants=new LinkedHashSet<>();for(String text:texts)for(String sentence:sentences(text)){originals.add(sentence);Lesson l=lesson(sentence);if(l.changed())variants.add(l.spoken);}originals.addAll(variants);return originals;}
}
