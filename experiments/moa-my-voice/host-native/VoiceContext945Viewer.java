package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
/** Read-only, in-app gallery for user-granted content URIs. No external viewer or originals mutation. */
final class VoiceContext945Viewer extends Dialog {
 static final class Item {final Uri uri;final String label;Item(Uri u,String l){uri=u;label=l;}}
 private final Activity owner;private final ArrayList<Item> items;private final ExecutorService work=Executors.newSingleThreadExecutor();private final Handler ui=new Handler(Looper.getMainLooper());
 private int index,generation;private boolean closed;private FrameLayout stage;private LinearLayout rail;private HorizontalScrollView strip;private TextView title,position;private VideoView video;private Button play;private float x,y;
 static void show(Activity a,List<Item> items,int start){if(items.isEmpty()){Toast.makeText(a,"연결된 사진·영상이 없습니다.",0).show();return;}new VoiceContext945Viewer(a,items,start).show();}
 private VoiceContext945Viewer(Activity a,List<Item> list,int start){super(a,android.R.style.Theme_Material_NoActionBar);owner=a;items=new ArrayList<>(list);index=Math.max(0,Math.min(items.size()-1,start));}
 private int dp(int n){return VoiceReaderSkin.dp(owner,n);}
 private TextView label(String s,int size){TextView t=new TextView(owner);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);return t;}
 private TextView button(LinearLayout p,String s,Runnable action){TextView t=label(s,15);t.setPadding(dp(12),dp(12),dp(12),dp(12));t.setFocusable(true);t.setClickable(true);t.setOnClickListener(v->action.run());p.addView(t,new LinearLayout.LayoutParams(0,dp(48),1));return t;}
 @Override protected void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(owner);root.setOrientation(1);root.setBackgroundColor(Color.BLACK);root.setFitsSystemWindows(true);
 LinearLayout top=new LinearLayout(owner);top.setGravity(Gravity.CENTER_VERTICAL);TextView back=label("‹ 닫기",16);back.setPadding(dp(14),0,dp(14),0);back.setOnClickListener(v->dismiss());top.addView(back,new LinearLayout.LayoutParams(-2,dp(48)));title=label("",14);top.addView(title,new LinearLayout.LayoutParams(0,dp(48),1));root.addView(top);
 stage=new FrameLayout(owner);root.addView(stage,new LinearLayout.LayoutParams(-1,0,1));position=label("",13);root.addView(position,new LinearLayout.LayoutParams(-1,dp(32)));
 strip=new HorizontalScrollView(owner);strip.setHorizontalScrollBarEnabled(false);rail=new LinearLayout(owner);rail.setGravity(Gravity.CENTER_VERTICAL);strip.addView(rail);root.addView(strip,new LinearLayout.LayoutParams(-1,dp(80)));
 LinearLayout bottom=new LinearLayout(owner);button(bottom,"‹ 이전",()->move(-1));button(bottom,"다음 ›",()->move(1));root.addView(bottom);setContentView(root);
 if(getWindow()!=null){getWindow().setStatusBarColor(Color.BLACK);getWindow().setNavigationBarColor(Color.BLACK);}render();}
 private void move(int d){int n=Math.max(0,Math.min(items.size()-1,index+d));if(n!=index){index=n;render();}}
 private void stopVideo(){if(video!=null){try{video.stopPlayback();}catch(Exception ignored){}video=null;}}
 private void render(){if(closed)return;int g=++generation;stopVideo();stage.removeAllViews();Item item=items.get(index);title.setText(item.label);position.setText((index+1)+" / "+items.size());String mime=owner.getContentResolver().getType(item.uri);
 if(mime!=null&&mime.startsWith("video/")){VideoView v=new VideoView(owner);video=v;stage.addView(v,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));play=new Button(owner);play.setText("영상 재생");FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER);stage.addView(play,lp);v.setVideoURI(item.uri);v.setOnPreparedListener(p->{if(!closed&&generation==g){v.seekTo(1);}});v.setOnErrorListener((p,w,e)->{play.setText("영상을 열 수 없습니다.");play.setEnabled(false);return true;});v.setOnCompletionListener(p->play.setText("다시 재생"));play.setOnClickListener(w->{if(v.isPlaying()){v.pause();play.setText("영상 재생");}else{v.start();play.setText("일시정지");}});MediaController mc=new MediaController(owner);mc.setAnchorView(v);v.setMediaController(mc);v.setOnTouchListener((w,e)->gesture(e));}
 else {ImageView photo=new ImageView(owner);photo.setScaleType(ImageView.ScaleType.FIT_CENTER);stage.addView(photo,new FrameLayout.LayoutParams(-1,-1));photo.setOnTouchListener((w,e)->gesture(e));TextView loading=label("사진 읽는 중",14);stage.addView(loading,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));work.execute(()->{try{Bitmap bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(owner.getContentResolver(),item.uri),(decoder,info,source)->{int width=info.getSize().getWidth(),height=info.getSize().getHeight();float scale=Math.min(1f,2560f/Math.max(width,height));decoder.setTargetSize(Math.max(1,Math.round(width*scale)),Math.max(1,Math.round(height*scale)));decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);});ui.post(()->{if(closed||generation!=g){bitmap.recycle();return;}photo.setImageBitmap(bitmap);loading.setVisibility(View.GONE);});}catch(Exception e){ui.post(()->{if(!closed&&generation==g)loading.setText("사진 접근 불가 · 원본 또는 권한 확인");});}});}
 rail.removeAllViews();int low=Math.max(0,index-7),high=Math.min(items.size(),index+8);for(int i=low;i<high;i++){final int n=i;ImageView thumb=new ImageView(owner);thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);thumb.setContentDescription("사진·영상 "+(i+1));thumb.setPadding(dp(3),dp(3),dp(3),dp(3));thumb.setBackgroundColor(i==index?Color.WHITE:0xff333333);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(64),dp(64));lp.setMargins(dp(3),0,dp(3),0);rail.addView(thumb,lp);thumb.setOnClickListener(v->{index=n;render();});Uri u=items.get(i).uri;work.execute(()->{try{Bitmap bmp=owner.getContentResolver().loadThumbnail(u,new android.util.Size(dp(64),dp(64)),null);ui.post(()->{if(!closed&&generation==g&&thumb.isAttachedToWindow())thumb.setImageBitmap(bmp);});}catch(Exception ignored){}});}strip.post(()->strip.smoothScrollTo(Math.max(0,(index-low)*dp(70)-strip.getWidth()/2+dp(35)),0));}
 private boolean gesture(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){x=e.getX();y=e.getY();return true;}if(e.getActionMasked()==MotionEvent.ACTION_UP){float dx=e.getX()-x,dy=e.getY()-y;if(Math.abs(dx)>dp(42)&&Math.abs(dx)>1.3f*Math.abs(dy))move(dx<0?1:-1);return true;}return true;}
 @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(!focused&&video!=null&&video.isPlaying()){video.pause();if(play!=null)play.setText("영상 재생");}}
 @Override public void dismiss(){closed=true;generation++;stopVideo();work.shutdownNow();ui.removeCallbacksAndMessages(null);super.dismiss();}
}
