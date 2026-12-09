package com.poolcoach.overlay;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {
    private WindowManager wm;
    private LinearLayout bar;
    private Guide guide;
    private WindowManager.LayoutParams barParams, guideParams;
    private TextView status;
    private boolean editing=false, shown=false;
    private int stage=0;
    private final PointF[] points=new PointF[3];
    private float radius=12f;
    private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(i!=null && "STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
        if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("coach","Pool Coach",NotificationManager.IMPORTANCE_LOW));
        PendingIntent stop=PendingIntent.getService(this,0,new Intent(this,OverlayService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n=new Notification.Builder(this,"coach").setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("Pool Coach active").setContentText("Manual practice overlay • tap Stop to close").setOngoing(true).addAction(new Notification.Action.Builder(null,"Stop",stop).build()).build();
        if(Build.VERSION.SDK_INT>=34) startForeground(7,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE); else startForeground(7,n);
        if(bar!=null)return START_NOT_STICKY;
        wm=getSystemService(WindowManager.class); radius=dp(8);
        try{ createWindows(); }catch(RuntimeException e){ Toast.makeText(this,"Overlay unavailable: "+e.getClass().getSimpleName(),Toast.LENGTH_LONG).show(); stopSelf(); }
        return START_NOT_STICKY;
    }
    private WindowManager.LayoutParams params(int w,int h,int flags){ WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,h,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,flags,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.LEFT;return p; }
    private GradientDrawable bg(int color,int rounding){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(rounding));return d;}
    private void createWindows(){
        guide=new Guide();guideParams=params(-1,-1,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);guideParams.alpha=0.65f;
        wm.addView(guide,guideParams);
        bar=new LinearLayout(this);bar.setOrientation(1);bar.setPadding(dp(5),dp(3),dp(5),dp(5));bar.setBackground(bg(0xf014232c,9));
        status=new TextView(this);status.setTextColor(0xffb4f4df);status.setTextSize(12);status.setText("POOL COACH • drag here");status.setPadding(dp(5),dp(5),dp(5),dp(5));bar.addView(status);
        // Buttons in a separate row. Temporarily use a helper row instead of bar.
        LinearLayout controls=new LinearLayout(this);controls.setOrientation(0);bar.addView(controls);
        addButton(controls,"SET",()->{stage=0;for(int j=0;j<3;j++)points[j]=null;setMode(true,true);message();});
        addButton(controls,"PLAY",()->{setMode(false,true);message();});
        addButton(controls,"−",()->{radius=Math.max(dp(3),radius-dp(1));guide.invalidate();});
        addButton(controls,"+",()->{radius=Math.min(dp(40),radius+dp(1));guide.invalidate();});
        addButton(controls,"HIDE",()->{setMode(false,false);message();});
        addButton(controls,"×",()->stopSelf());
        barParams=params(-2,-2,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);barParams.x=dp(8);barParams.y=dp(35);
        status.setOnTouchListener(new View.OnTouchListener(){float x,y;int ox,oy;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();ox=barParams.x;oy=barParams.y;return true;case MotionEvent.ACTION_MOVE:barParams.x=Math.max(0,Math.min(guide.getWidth()-bar.getWidth(),ox+Math.round(e.getRawX()-x)));barParams.y=Math.max(0,Math.min(guide.getHeight()-bar.getHeight(),oy+Math.round(e.getRawY()-y)));wm.updateViewLayout(bar,barParams);return true;case MotionEvent.ACTION_UP:return true;}return true;}});
        wm.addView(bar,barParams);
    }
    private void addButton(LinearLayout parent,String label,Runnable r){TextView b=new TextView(this);b.setText(label);b.setTextColor(Color.WHITE);b.setTextSize(13);b.setGravity(Gravity.CENTER);b.setPadding(dp(8),dp(8),dp(8),dp(8));b.setBackground(bg(0xff263d49,6));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.setMargins(dp(2),0,dp(2),0);parent.addView(b,p);b.setOnClickListener(v->r.run());}
    private void setMode(boolean edit,boolean show){editing=edit;shown=show;guideParams.flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|(edit?0:WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);wm.updateViewLayout(guide,guideParams);guide.invalidate();}
    private void message(){if(editing){status.setText(new String[]{"Tap cue-ball center","Tap target-ball center","Tap pocket center"}[Math.min(stage,2)]);}else status.setText(shown&&stage==3?"Guide on • SET for next shot":"POOL COACH • drag here");}
    @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);if(guide!=null){stage=0;for(int j=0;j<3;j++)points[j]=null;setMode(false,false);barParams.x=dp(8);barParams.y=dp(35);wm.updateViewLayout(bar,barParams);message();}}
    @Override public void onDestroy(){if(wm!=null){if(bar!=null&&bar.isAttachedToWindow())wm.removeView(bar);if(guide!=null&&guide.isAttachedToWindow())wm.removeView(guide);}stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
    class Guide extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Guide(){super(OverlayService.this);}
        @Override public boolean onTouchEvent(MotionEvent e){if(!editing)return false;if(e.getActionMasked()==MotionEvent.ACTION_UP&&stage<3){points[stage++]=new PointF(e.getX(),e.getY());if(stage==3)setMode(false,true);message();invalidate();}return true;}
        private void line(Canvas c,PointF a,PointF b,int color,boolean dash){p.setColor(color);p.setStrokeWidth(dp(2));p.setStyle(Paint.Style.STROKE);p.setPathEffect(dash?new DashPathEffect(new float[]{dp(9),dp(5)},0):null);c.drawLine(a.x,a.y,b.x,b.y,p);p.setPathEffect(null);}
        private void circle(Canvas c,PointF a,float r,int color){p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));c.drawCircle(a.x,a.y,r,p);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);if(!shown)return;
            if(editing){p.setColor(0x22000000);p.setStyle(Paint.Style.FILL);c.drawRect(0,0,getWidth(),getHeight(),p);}
            for(int j=0;j<stage;j++)circle(c,points[j],j==2?radius/2:radius,j==0?Color.WHITE:j==1?0xffffc85b:0xff65ffd5);
            if(stage!=3)return;
            PointF cue=points[0], target=points[1], pocket=points[2];
            float dx=pocket.x-target.x,dy=pocket.y-target.y;float len=(float)Math.hypot(dx,dy);if(len<1)return;dx/=len;dy/=len;
            PointF ghost=new PointF(target.x-2*radius*dx,target.y-2*radius*dy);
            line(c,target,pocket,0xff63ffb9,true);line(c,cue,ghost,Color.WHITE,false);circle(c,ghost,radius,0xff63ffb9);
            float ax=ghost.x-cue.x,ay=ghost.y-cue.y;float norm=(float)Math.hypot(ax,ay);if(norm<1)return;
            double dot=Math.max(-1,Math.min(1,(ax*dx+ay*dy)/norm));double angle=Math.toDegrees(Math.acos(dot));
            p.setStyle(Paint.Style.FILL);p.setColor(angle>=90?0xffff8d82:0xffbaffdf);p.setTextSize(dp(13));c.drawText(angle>=90?"Direct cut not feasible":String.format(java.util.Locale.US,"Cut %.0f°",angle),Math.max(dp(4),Math.min(ghost.x+radius,getWidth()-dp(140))),Math.max(dp(16),ghost.y-radius-dp(4)),p);
        }
    }
}
