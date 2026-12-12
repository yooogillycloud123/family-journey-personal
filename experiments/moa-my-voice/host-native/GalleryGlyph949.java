package com.juhyeon.familyjournea.myvoice;
import android.content.*;import android.content.res.ColorStateList;import android.graphics.*;import android.graphics.drawable.*;import android.view.*;import android.widget.*;
/** Same optical scale as the original 21dp native gallery glyph containers. */
final class GalleryGlyph949 extends View{
 private String kind;private boolean active;private int count;private final Paint p=new Paint(3);
 GalleryGlyph949(Context c,String kind,String desc,Runnable action){super(c);this.kind=kind;setContentDescription(desc);setClickable(true);setFocusable(true);GradientDrawable mask=new GradientDrawable();mask.setColor(Color.WHITE);mask.setCornerRadius(VoiceReaderSkin.dp(c,18));setBackground(new RippleDrawable(ColorStateList.valueOf(0x44ffffff),null,mask));setOnClickListener(v->action.run());}
 void state(String k,boolean on,int n,String desc){kind=k;active=on;count=n;setContentDescription(desc);invalidate();}
 @Override public CharSequence getAccessibilityClassName(){return Button.class.getName();}
 private void chevron(Canvas c,float x,boolean right){float s=right?1:-1;c.drawLine(x-2*s,-5,x+3*s,0,p);c.drawLine(x+3*s,0,x-2*s,5,p);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float density=getResources().getDisplayMetrics().density;float scale=Math.min(density,Math.min(getWidth(),getHeight())/24f);c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(scale,scale);p.setColor(!isEnabled()?0xff73777c:active?0xffa3dfc1:Color.WHITE);p.setStrokeWidth(1.65f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
  switch(kind){
   case "first":c.drawLine(-8,-7,-8,7,p);chevron(c,-2,false);chevron(c,4,false);break;
   case "last":c.drawLine(8,-7,8,7,p);chevron(c,-4,true);chevron(c,2,true);break;
   case "prev":chevron(c,0,false);break;
   case "next":chevron(c,0,true);break;
   case "fast":chevron(c,-4,true);chevron(c,3,true);break;
   case "check":c.drawRoundRect(-7.5f,-7.5f,7.5f,7.5f,1.5f,1.5f,p);if(active){c.drawLine(-4,0,-1,3,p);c.drawLine(-1,3,4,-3,p);}break;
   case "save":c.drawLine(-6,0,-2,4,p);c.drawLine(-2,4,5,-5,p);if(count>0){p.setStyle(Paint.Style.FILL);p.setTextSize(7);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextAlign(Paint.Align.CENTER);c.drawText(count>99?"99+":Integer.toString(count),7,9,p);}break;
   case "share":c.drawLine(-5,0,5,-6,p);c.drawLine(-5,0,5,6,p);p.setStyle(Paint.Style.FILL);c.drawCircle(-6,0,2,p);c.drawCircle(6,-7,2,p);c.drawCircle(6,7,2,p);break;
   case "info":c.drawCircle(0,0,8,p);c.drawLine(0,-1,0,4,p);p.setStyle(Paint.Style.FILL);c.drawCircle(0,-4,1,p);break;
   case "close":c.drawLine(-5,-5,5,5,p);c.drawLine(5,-5,-5,5,p);break;
   case "stop":p.setColor(0xffff656d);p.setStyle(Paint.Style.FILL);c.drawRoundRect(-5.5f,-5.5f,5.5f,5.5f,1.5f,1.5f,p);break;
   case "mic":c.drawRoundRect(-3,-8,3,3,3,3,p);c.drawArc(-6,-5,6,6,0,180,false,p);c.drawLine(0,6,0,9,p);c.drawLine(-2.5f,9,2.5f,9,p);break;
  }c.restore();
 }
}
