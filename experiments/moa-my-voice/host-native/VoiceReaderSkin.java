package com.juhyeon.familyjournea.myvoice;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
/** Restrained gallery-inspired controls. Icons have full accessible tap areas. */
final class VoiceReaderSkin{
 static final int PAPER=0xfff4f3ef,WHITE=0xffffffff,INK=0xff18251f,MUTED=0xff64736c,ACCENT=0xff225442,LINE=0xffdfe4de;
 static int dp(Context c,float n){return Math.round(c.getResources().getDisplayMetrics().density*n);}
 static GradientDrawable panel(Context c,int color,int radius,boolean border){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));if(border)d.setStroke(dp(c,1),LINE);return d;}
 static void separator(Context c,LinearLayout l){View v=new View(c);v.setBackgroundColor(LINE);l.addView(v,new LinearLayout.LayoutParams(-1,dp(c,1)));}
 static class Symbol extends View{
  private String kind;private boolean selected;private final Paint p=new Paint(3);
  Symbol(Context c,String kind,String desc,Runnable action){super(c);this.kind=kind;setContentDescription(desc);setFocusable(true);setClickable(true);setMinimumHeight(dp(c,52));setMinimumWidth(dp(c,48));setBackground(new RippleDrawable(ColorStateList.valueOf(0x18305040),null,panel(c,WHITE,16,false)));setOnClickListener(v->action.run());}
  void symbol(String k,String desc,boolean active){kind=k;selected=active;setContentDescription(desc);invalidate();}
  @Override public CharSequence getAccessibilityClassName(){return Button.class.getName();}
  @Override protected void onDraw(Canvas c){super.onDraw(c);float unit=dp(getContext(),1);c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(unit,unit);
   p.setColor(!isEnabled()?0xffbdc6bf:ACCENT);p.setStrokeWidth(1.9f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
   if(selected){p.setStyle(Paint.Style.FILL);p.setColor(0xffe2eee6);c.drawRoundRect(-21,-21,21,21,14,14,p);p.setStyle(Paint.Style.STROKE);p.setColor(ACCENT);}
   switch(kind){
    case "back":case "prev":c.drawLine(4,-8,-4,0,p);c.drawLine(-4,0,4,8,p);break;
    case "next":c.drawLine(-4,-8,4,0,p);c.drawLine(4,0,-4,8,p);break;
    case "play":p.setStyle(Paint.Style.FILL);Path path=new Path();path.moveTo(-5,-9);path.lineTo(9,0);path.lineTo(-5,9);path.close();c.drawPath(path,p);break;
    case "pause":p.setStyle(Paint.Style.FILL);c.drawRoundRect(-7,-9,-2,9,1,1,p);c.drawRoundRect(2,-9,7,9,1,1,p);break;
    case "list":for(int i=-7;i<=7;i+=7){c.drawCircle(-8,i,1,p);c.drawLine(-3,i,9,i,p);}break;
    case "more":p.setStyle(Paint.Style.FILL);for(int i=-7;i<=7;i+=7)c.drawCircle(i,0,1.9f,p);break;
    case "photoadd":c.drawRoundRect(-11,-9,9,9,2,2,p);c.drawCircle(-5,-3,1.7f,p);c.drawLine(-9,6,-3,0,p);c.drawLine(-3,0,2,5,p);p.setColor(ACCENT);c.drawLine(7,-8,7,0,p);c.drawLine(3,-4,11,-4,p);break;
    case "photos":c.drawRoundRect(-11,-7,7,10,2,2,p);c.drawLine(-8,-10,10,-10,p);c.drawLine(10,-10,10,6,p);c.drawCircle(-5,-1,1.7f,p);c.drawLine(-9,7,-3,1,p);c.drawLine(-3,1,4,7,p);break;
    case "book":c.drawRoundRect(-9,-9,9,9,2,2,p);c.drawLine(0,-8,0,8,p);break;
    case "translate":p.setStyle(Paint.Style.FILL);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(13);p.setTextAlign(Paint.Align.CENTER);c.drawText("A가",0,5,p);break;
    case "meaning":c.drawRoundRect(-10,-8,10,6,4,4,p);c.drawLine(-4,6,-7,10,p);c.drawLine(-6,-2,6,-2,p);c.drawLine(-6,2,2,2,p);break;
    case "info":c.drawCircle(0,0,10,p);c.drawLine(0,-1,0,5,p);p.setStyle(Paint.Style.FILL);c.drawCircle(0,-5,1.2f,p);break;
    case "mic":c.drawRoundRect(-4,-10,4,4,4,4,p);c.drawArc(-8,-6,8,8,0,180,false,p);c.drawLine(0,8,0,11,p);break;
    case "inertia":c.drawRoundRect(-3,-8,9,8,2,2,p);c.drawLine(-10,-5,-6,-5,p);c.drawLine(-12,0,-6,0,p);c.drawLine(-10,5,-6,5,p);break;
    case "mode":c.drawLine(-9,-6,9,-6,p);c.drawLine(-9,0,9,0,p);c.drawLine(-9,6,5,6,p);break;
   }c.restore();
  }
 }
 static Symbol symbol(Context c,LinearLayout row,String kind,String label,Runnable action){Symbol v=new Symbol(c,kind,label,action);row.addView(v,new LinearLayout.LayoutParams(0,dp(c,48),1));return v;}
}
