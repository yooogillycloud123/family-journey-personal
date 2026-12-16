from pathlib import Path
import sys
p=Path(sys.argv[1])
def replace(s,old,new):
    assert s.count(old)==1, (old[:100],s.count(old))
    return s.replace(old,new,1)
def block(s,a,b,new):
    i=s.index(a); j=s.index(b,i+len(a)); return s[:i]+new+s[j:]
def edit(name,fn):
    f=p/name; old=f.read_text(); new=fn(old); assert old!=new,name; f.write_text(new)
def living(s):
    s=block(s,' static void open(Activity a){',' private static void words(',''' static void open(Activity a){
  VoiceReadingPanel p=VoiceUnified969.panel(a);p.resetPlayback();
  Consumer<String> speak=p::preview959;Runnable stop=()->VoiceReadingPanel.stopLesson965(a);
  StudyUi1005.menu(a,"생활 영어 학습","오늘 학습할 영역을 선택하세요.",
   new String[]{"실전 회화","영어 개념 지도","문장과 문법","어휘와 복습","외부 튜터 · 고급"},
   new String[]{"상황에 맞게 말하고 상대의 답변으로 이어 가기","핵심 이미지에서 여러 의미와 실제 표현으로 확장","시제·조동사·동사 변화·문장 조각","직접 검색, 단어장, 기억을 떠올리는 복습","기존 튜터 및 ChatGPT 지침"},
   new Runnable[]{()->ConversationTutor1001.open(a,speak,stop),()->LivingKnowledge987.open(a,speak,stop),()->StudyUi1005.menu(a,"문장과 문법","하나씩 비교하고 말해 보세요.",new String[]{"시제","조동사","동사 변화","문법 이미지","인칭·동사 직접 연습"},new String[]{"기준 시점과 진행·완료","의도와 거리감","실제 상황별 동사 형태","문장을 연결하는 조각","문장 변형 연습"},new Runnable[]{()->{LinearLayout r=StudyUi1005.panel(a);tenses(a,r,speak,stop);StudyUi1005.dialog(a,r,"시제",stop);},()->{LinearLayout r=StudyUi1005.panel(a);modals(a,r,speak,stop);StudyUi1005.dialog(a,r,"조동사",stop);},()->{LinearLayout r=StudyUi1005.panel(a);LivingEnglish983.verbs(a,r,speak,stop);StudyUi1005.dialog(a,r,"동사 변화",stop);},()->{LinearLayout r=StudyUi1005.panel(a);LivingEnglish983.grammar(a,r,speak,stop);StudyUi1005.dialog(a,r,"문법 이미지",stop);},()->ConversationPractice997.morphology(a,speak,stop)}),
   ()->StudyUi1005.menu(a,"어휘와 복습","기존 자료와 독립 학습을 함께 사용합니다.",new String[]{"개념 어휘 · 사전","저장 어휘 복습","회상·오답 복습","시제·문법 말하기"},new String[]{"의미와 이미지, 전체 사전 검색","내 단어장에서 떠올리기","실제 학습 기록에 따른 복습","기존 직접 말하기 훈련"},new Runnable[]{()->{LinearLayout r=StudyUi1005.panel(a);words(a,r,speak,stop);StudyUi1005.dialog(a,r,"개념 어휘",stop);},()->review(a,speak,stop),()->ConversationReview1001.open(a,speak,stop),()->LivingPractice985.open(a,speak,stop)}),
   ()->StudyUi1005.menu(a,"외부 튜터 · 고급","필요할 때만 사용합니다.",new String[]{"기존 회화 튜터","ChatGPT 음성 튜터 지침 복사"},new String[]{"기존 한영 혼용·교정·복습","프로젝트에 붙여넣을 기존 지침"},new Runnable[]{()->LivingTutor985.open(a,speak,stop),()->{try{android.content.ClipboardManager cb=(android.content.ClipboardManager)a.getSystemService(android.content.Context.CLIPBOARD_SERVICE);cb.setPrimaryClip(android.content.ClipData.newPlainText("MOA Living English V3",LivingEnglish983.TUTOR));Toast.makeText(a,"복사 완료",1).show();}catch(Exception e){Toast.makeText(a,"복사 실패",0).show();}}})});
 }
''')
    s=block(s,'  VoiceSaved925.line(a,root,"빈출 및 개념 학습 시작 예시','  StudyCenter973.colorTree975(a,root);','''  LinearLayout select=StudyUi1005.column(a);root.addView(select);LinearLayout detail=StudyUi1005.column(a);
  String[] names=new String[WORDS.length];for(int i=0;i<names.length;i++)names[i]=WORDS[i][0];
  StudyUi1005.focus(a,select,"개념 어휘 · 전체 사전은 위 검색에서 이용",names,i->{detail.removeAllViews();String[] x=WORDS[i];StudyUi1005.label(a,detail,x[0]+" · "+x[1],20);KnowledgeVisual989.attach(a,detail,x[0],x[1],"",x[2],"");StudyUi1005.clip(a,detail,x[2],x[3],speak,stop);
   Button keep=StudyUi1005.button(a,detail,"단어장에 추가",()->{});keep.setOnClickListener(v->{try{new VoiceWordShelf(a).put(x[0],x[1],true);keep.setText("단어장에 추가됨");}catch(Exception e){Toast.makeText(a,"저장 실패",0).show();}});},stop);select.addView(detail);
''')
    s=block(s,' private static void tenses(',' private static void modals(',''' private static void tenses(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  LinearLayout d=StudyUi1005.column(a);String[] names=new String[TENSE.length];for(int i=0;i<names.length;i++)names[i]=TENSE[i][0];
  StudyUi1005.focus(a,root,"같은 육아 상황을 다른 시간 관점으로 말하기",names,i->{d.removeAllViews();String[] x=TENSE[i];StudyUi1005.label(a,d,x[0]+" · "+x[1],20);StudyUi1005.timeline(a,d,x[0]);StudyUi1005.label(a,d,x[5],15);StudyUi1005.reveal(a,d,x[4],x[3],x[4],speak,stop);},stop);root.addView(d);
 }
''')
    i=s.index(' private static void modals(');s=s[:i]+''' private static void modals(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  LinearLayout d=StudyUi1005.column(a);String[] names=new String[MODAL.length];for(int i=0;i<names.length;i++)names[i]=MODAL[i][0];
  StudyUi1005.focus(a,root,"같은 상황에서도 화자의 의도에 따라 표현이 달라집니다.",names,i->{d.removeAllViews();String[] x=MODAL[i];StudyUi1005.pieces(a,d,new String[]{"화자의 의도","표현의 차이"},new String[]{x[0],x[3]});StudyUi1005.reveal(a,d,x[2],x[1],x[2],speak,stop);},stop);root.addView(d);
 }
}
'''
    return s
edit('LivingEnglish977.java',living)
def grammar(s):
    s=replace(s,'root.addView(list);\n  Runnable show=','\n  Runnable show=')
    s=replace(s,'});show.run();StudyCenter973.colorTree975(a,root);','});root.addView(list);search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){show.run();}public void afterTextChanged(android.text.Editable e){}});show.run();StudyCenter973.colorTree975(a,root);')
    s=replace(s,'VoiceSaved925.line(a,r,v[0]+" / "+v[1]+" / "+v[2]+" / "+v[3]+" / "+v[4],18);','StudyUi1005.pieces(a,r,new String[]{"원형","3인칭","과거","과거분사","진행형"},new String[]{v[0],v[1],v[2],v[3],v[4]});')
    i=s.index('  for(String[] t:new String[][]');j=s.index('  VoiceSaved925.line(a,r,"질문:',i)
    s=s[:i]+'''  java.util.ArrayList<String[]> variants=new java.util.ArrayList<>();
  java.util.Collections.addAll(variants,new String[][]{{"현재 · 습관·사실",subj+" "+base+" "+v[5]+"."},{"과거 · 지나간 사건",subj+" "+past+" "+v[5]+"."},{"현재완료 · 현재와 연결",subj+(subj.equals("It")?" has ":" have ")+pp+" "+v[5]+"."},{"미래 · 앞으로의 일",subj+" will "+v[0]+" "+v[5]+"."}});
  if(!java.util.Arrays.asList("be","know","understand","cost","hear","forget","find","break","lose","fall","wake").contains(v[0])){
   variants.add(new String[]{"현재진행 · 과정","I'm "+v[4]+" "+v[5]+"."});variants.add(new String[]{"현재완료진행 · 이어온 활동","I've been "+v[4]+" "+v[5]+"."});
  }else VoiceSaved925.line(a,r,"상태동사 또는 순간적인 사건은 진행형의 자연스러움이 문맥에 따라 달라집니다.",14);
  LinearLayout select=StudyUi1005.column(a),detail=StudyUi1005.column(a);r.addView(select);String[] names=new String[variants.size()];for(int i=0;i<names.length;i++)names[i]=variants.get(i)[0];
  StudyUi1005.focus(a,select,"같은 동사로 관점을 바꾸어 말하기",names,i->{detail.removeAllViews();String[] t=variants.get(i);StudyUi1005.timeline(a,detail,t[0]);StudyUi1005.reveal(a,detail,v[6]+" · "+t[0],t[1],"",speak,stop);},stop);select.addView(detail);
'''+s[j:]
    i=s.index(' static void grammar(Activity');s=s[:i]+''' static void grammar(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  LinearLayout d=StudyUi1005.column(a);String[] names=new String[GRAMMAR.length];for(int i=0;i<names.length;i++)names[i]=GRAMMAR[i][0];
  StudyUi1005.focus(a,root,"문법은 문장 속 의미를 전달하는 도구입니다.",names,i->{d.removeAllViews();String[] v=GRAMMAR[i];StudyUi1005.label(a,d,v[0],20);StudyUi1005.grammarImage(a,d,v[0]);StudyUi1005.label(a,d,v[2],15);for(String en:v[1].split(" / "))StudyUi1005.reveal(a,d,v[2],en,"",speak,stop);},stop);root.addView(d);
 }
}
'''
    return s
edit('LivingEnglish983.java',grammar)
def tree(s):
    s=replace(s,'rows.setOrientation(1);l.addView(rows);','rows.setOrientation(1);')
    s=replace(s,'review|=x.sense!=null&&KnowledgeAuto989.due(a,x.id);','review|=due.isChecked()&&x.sense!=null&&KnowledgeAuto989.due(a,x.id);')
    s=replace(s,'  button(a,l,"회상·오답 복습",','  LinearLayout tools=StudyUi1005.fold(a,l,"학습·자료 관리",stop);\n  button(a,tools,"회상·오답 복습",')
    for name in ['실전 자유 회화','인칭·동사 변화 직접 연습','기존 사진·영상·일기 표현','백업 / 가져오기','공유 폴더 동기화']:
        s=replace(s,'button(a,l,"'+name+'"','button(a,tools,"'+name+'"')
    s=replace(s,'KnowledgeSync989.schedule(a);\n  render.run();','''KnowledgeSync989.schedule(a);
  l.addView(rows);q.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){q.removeCallbacks(render);q.postDelayed(render,220);}public void afterTextChanged(android.text.Editable e){}});
  q.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);q.setOnEditorActionListener((v,id,event)->{if(id!=android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH)return false;q.removeCallbacks(render);render.run();return true;});
  render.run();''')
    return s
edit('KnowledgeTree993.java',tree)
def saved(s):
    return block(s,'  line(a,l,meaning,16);line(a,l,"실제 사용 · "+usage,15);',' synchronized ArrayList<JSONObject> list(','''  line(a,l,meaning,16);
  StudyUi1005.clip(a,l,example,translation,speak,stop);
  StudyUi1005.reveal(a,l,question,answer,answerKo,speak,stop);
  LinearLayout why=StudyUi1005.fold(a,l,"왜 이렇게 말할까 · 문법과 뉘앙스",stop);line(a,why,usage,15);
 }
''')
edit('VoiceSaved925.java',saved)
def gallery(s):
    s=replace(s,'  VoiceUnified969.addGuides(a,root,guides,speak,stop);','  if(guides!=null&&guides.length()>0){LinearLayout guide=StudyUi1005.fold(a,root,"대화 흐름·학습 안내",stop);VoiceUnified969.addGuides(a,guide,guides,speak,stop);}')
    s=block(s,'  for(VoiceLesson929.Lesson l:lessons){','  if(dynamic.length()==0)', '''  if(!lessons.isEmpty()){
   LinearLayout select=StudyUi1005.column(a),detail=StudyUi1005.column(a);root.addView(select);String[] names=new String[lessons.size()];for(int i=0;i<names.length;i++)names[i]=lessons.get(i).title;
   StudyUi1005.focus(a,select,"하나의 표현을 보고 듣고 직접 말한 뒤 다음 표현으로",names,i->{detail.removeAllViews();VoiceLesson929.Lesson l=lessons.get(i);LinearLayout card=StudyUi1005.column(a);
    VoiceSaved925.lessonContent(a,card,l.title,l.meaning,l.usage,l.example,l.translation,l.question,l.answer,l.answerKo,speak);card.getChildAt(0).setOnClickListener(v->expression965(a,l.title,l.match,en,stop));
    LinearLayout visual=StudyUi1005.column(a);KnowledgeVisual989.attach(a,visual,l.title,l.meaning,l.usage,l.example,"");card.addView(visual,1);card.addView(VoiceSaved925.lessonButton(a,l));detail.addView(card);},stop);select.addView(detail);
  }
''')
    return replace(s,'stored.setVisibility(View.VISIBLE);context.setOnClickListener','stored.setVisibility(View.GONE);context.setOnClickListener')
edit('VoiceGalleryStudy.java',gallery)
def quick(s):
    s=replace(s,'String[] labels={"MOA 음성 비서 · 시험 기능",','String[] labels={')
    return replace(s,'if(choice==0){voiceSettings977(a);return;}int i=choice-1;','int i=choice;')
edit('QuickRecord943Controls.java',quick)
print('R1005 learning presentation patch applied; original source fields and all items retained')

def reader(s):
    import re
    start=s.index(' private void readerTools(){');end=s.index(' void readerOptions(){',start)
    original=s[start:end]
    labels=original.split('String[] labels=',1)[1].split(';new AlertDialog',1)[0]
    action=original.split('setItems(labels,(d,i)->{',1)[1].split('}).show();}',1)[0]
    assert action.startswith('switch(i)') and action.count('case ')==18
    new=''' private void readerTools(){
  StudyUi1005.menu(a,"학습 도구","필요한 작업만 선택하세요.",new String[]{"현재 문장 학습","듣기·발음","내 학습자료","화면·자료 관리"},new String[]{"읽기·뜻·표현과 개념 지도","음성 선택, 발음 비교, 미리 생성","단어장·복습·보관함·대화·생활 경험","화면 설정, 녹음 이동, 삭제·복원"},new Runnable[]{()->readerGroup1005("현재 문장 학습",new int[]{0,1,6,7,17}),()->readerGroup1005("듣기·발음",new int[]{8,11,12}),()->readerGroup1005("내 학습자료",new int[]{2,3,13,14,15,16}),()->readerGroup1005("화면·자료 관리",new int[]{4,5,9,10})});
 }
 private void readerGroup1005(String title,int[] indices){
  String[] all='''+labels+''';
  String[] descriptions={"읽기·표현·회상 모드 변경","문장의 일부 의미만 펼치기","저장 단어 조회","개별 표현을 떠올리고 복습","녹음별 학습 목록","글자 크기·한글·이동 설정","원문에 연결된 학습","원어민 표현 검색 및 범위 지정","기존 음성 모델과 발화자","현재 학습자료만 휴지통으로 이동","삭제된 학습자료 복원","기존 자료의 합성 음성 준비","원문과 미국식 합성 발음 비교","직접 저장한 표현과 문법","기기 내 화자별 대화 분석","사진·영상으로 당시 상황 떠올리기","일기·녹음·보관함 통합","기본 개념에서 의미 확장"};
  String[] names=new String[indices.length],desc=new String[indices.length];Runnable[] actions=new Runnable[indices.length];for(int j=0;j<indices.length;j++){final int i=indices[j];names[j]=all[i];desc[j]=descriptions[i];actions[j]=()->readerAction1005(i);}
  StudyUi1005.menu(a,title,"",names,desc,actions);
 }
 private void readerAction1005(int i){'''+action+'''}
'''
    return s[:start]+new+s[end:]
edit('VoiceReadingPanel.java',reader)
