package com.juhyeon.familyjournea.myvoice;
import android.app.Activity;import android.graphics.*;import android.view.View;import android.widget.LinearLayout;
import java.util.*;

/** Reusable vector concept image, rendered offline with source-specific labels.
 * The diagram is a learning aid, not an etymology or an assertion about every meaning.
 */
final class KnowledgeVisual989 {
 static String type(String term,String meaning,String explanation){
  String m=meaning.toLowerCase(Locale.ROOT),e=term.toLowerCase(Locale.ROOT);
  if(m.contains("작동 중단")||m.contains("비활성화")||m.contains("작동을 멈추")||m.contains("전원을 끄"))return "on_off";
  if(m.contains("활성화")||m.contains("작동 시작")||m.contains("전원을 켜"))return "off_on";
  if(m.contains("거절"))return "offer_no";
  if(m.contains("낮추")||m.contains("감소")||m.contains("줄이다"))return "high_low";
  if(m.contains("높이")||m.contains("증가")||m.contains("늘리"))return "low_high";
  if(m.contains("획득")||m.contains("얻다")||m.contains("받다"))return "acquire";
  if(m.contains("주다")||m.contains("전달")||m.contains("건네"))return "transfer";
  if(m.contains("도착")||m.contains("도달")||m.contains("이동")||m.contains("향하다"))return "arrive";
  if(m.contains("상태")&&m.contains("변")||m.contains("되다")||m.contains("해지다"))return "change";
  if(m.contains("밖으로")||m.contains("꺼내"))return "inside_out";
  if(m.contains("안으로")||m.contains("내부")||m.contains("안에"))return "inside";
  if(m.contains("접촉")||m.contains("위에"))return "contact";
  if(m.contains("방향")||m.contains("돌아"))return "direction";
  if(m.contains("유지")||m.contains("계속")||m.contains("지속"))return "duration";
  if(m.contains("생각")||m.contains("이해")||m.contains("인지")||m.contains("숙고"))return "thought";
  if(m.contains("말하다")||m.contains("묻다")||m.contains("질문")||m.contains("대답"))return "speech";
  if(m.contains("원인")||m.contains("유발")||m.contains("만들다"))return "cause";
  return "meaning_map";
 }
 static void attach(Activity a,LinearLayout root,String term,String meaning,String usage,String example,String preferred){
  String kind=preferred==null||preferred.isEmpty()||preferred.equals("meaning_map")?type(term,meaning,usage):preferred;
  View image=new View(a){
   final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   void shape(Canvas c,float l,float t,float r,float b,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRoundRect(l,t,r,b,10,10,p);}
   void text(Canvas c,String s,float x,float y,float size,int color){p.setStyle(Paint.Style.FILL);p.setColor(color);p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);if(p.measureText(s)>280)p.setTextSize(size*280/p.measureText(s));c.drawText(s,x,y,p);}
   void arrow(Canvas c,float x,float y,float end){p.setColor(0xff436c59);p.setStrokeWidth(2.5f);p.setStyle(Paint.Style.STROKE);c.drawLine(x,y,end,y,p);c.drawLine(end,y,end-8,y-5,p);c.drawLine(end,y,end-8,y+5,p);p.setStyle(Paint.Style.FILL);}
   void dot(Canvas c,float x,float y,int color){p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,12,p);}
   String shortText(String s,int max){String t=s.replaceAll("\\s+"," ").trim();return t.length()>max?t.substring(0,max-1)+"…":t;}
   @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/320f,getHeight()/150f);c.drawColor(0xffedf4ee);text(c,shortText(term,35),160,20,15,0xff183e2d);
    int green=0xff1e9a62,grey=0xff9daaa3,blue=0xff477cba,dark=0xff284439;String left="기존 상태",right="새 상태";
    switch(kind){
     case "off_on":case "on_off":{boolean active=kind.equals("off_on");dot(c,72,62,active?grey:green);dot(c,248,62,active?green:grey);arrow(c,92,62,228);left=active?"OFF":"ON";right=active?"ON":"OFF";break;}
     case "high_low":case "low_high":{boolean down=kind.equals("high_low");shape(c,52,down?40:65,90,85,blue);shape(c,230,down?65:40,268,85,green);arrow(c,106,60,215);left=down?"높음":"낮음";right=down?"낮음":"높음";break;}
     case "inside":case "inside_out":case "contact":{p.setColor(dark);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawRect(48,38,136,83,p);p.setStyle(Paint.Style.FILL);dot(c,88,60,green);if(kind.equals("inside_out")){arrow(c,106,60,226);dot(c,246,60,blue);left="안";right="밖";}else if(kind.equals("contact")){shape(c,224,73,271,79,dark);dot(c,247,60,blue);left="공간";right="표면 접촉";}else{left="경계 안";right="내부 위치";arrow(c,148,60,222);dot(c,244,60,green);}break;}
     case "transfer":case "acquire":{dot(c,70,60,blue);dot(c,250,60,green);shape(c,148,49,170,71,0xffd7a62a);arrow(c,96,60,226);left=kind.equals("transfer")?"주는 쪽":"대상·정보";right="받는 쪽";break;}
     case "arrive":case "direction":{dot(c,67,60,grey);arrow(c,87,60,234);dot(c,252,60,green);left=kind.equals("direction")?"기존 방향":"출발";right=kind.equals("direction")?"새 방향":"목표 지점";break;}
     case "offer_no":{shape(c,40,42,104,80,blue);text(c,"제안",72,64,13,Color.WHITE);arrow(c,115,60,220);p.setColor(0xffa74c4c);p.setStrokeWidth(4);c.drawLine(234,48,260,74,p);c.drawLine(260,48,234,74,p);left="제안";right="받지 않음";break;}
     case "duration":{dot(c,60,60,blue);shape(c,78,53,245,67,green);arrow(c,245,60,268);left="시작";right="유지·계속";break;}
     case "thought":case "speech":case "cause":{shape(c,40,42,112,80,blue);shape(c,208,42,280,80,green);arrow(c,119,60,201);left=kind.equals("thought")?"정보·경험":kind.equals("speech")?"화자":"원인";right=kind.equals("thought")?"이해·생각":kind.equals("speech")?"상대·내용":"결과";break;}
     case "change":{dot(c,72,60,grey);arrow(c,90,60,228);dot(c,248,60,green);break;}
     default:{shape(c,23,36,274,84,0xffdceadd);text(c,shortText(meaning,32),149,65,14,dark);left="의미";right="실제 사용";arrow(c,280,60,300);break;}
    }
    text(c,left,76,103,11,dark);text(c,right,244,103,11,dark);
    text(c,shortText(meaning,42),160,121,12,dark);text(c,shortText(example,48),160,139,10,0xff42624f);c.restore();}
  };
  root.addView(image,new LinearLayout.LayoutParams(-1,VoiceDashboard959.dp961(a,150)));
  image.setContentDescription(term+" · "+meaning+" · "+example+" (개념 학습 도식)");
 }
}
