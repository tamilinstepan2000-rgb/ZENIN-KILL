package com.zeninkill.overlay;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    WindowManager wm; View pill,panel; WindowManager.LayoutParams pp,mp;
    int type(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}
    GradientDrawable bg(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(24);d.setStroke(2,0xFF888888);return d;}
    TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setPadding(18,12,18,12);return t;}
    public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        TextView b=label("ZENIN",14);b.setBackground(bg(0xEE080808));pill=b;
        pp=new WindowManager.LayoutParams(-2,-2,type(),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        pp.gravity=Gravity.TOP|Gravity.LEFT;pp.x=12;pp.y=90;wm.addView(pill,pp);
        b.setOnClickListener(v->toggle());
        b.setOnTouchListener(new View.OnTouchListener(){int x,y;float dx,dy;public boolean onTouch(View v,MotionEvent e){
            if(e.getAction()==0){x=pp.x;y=pp.y;dx=e.getRawX();dy=e.getRawY();return false;}
            if(e.getAction()==2){pp.x=x+(int)(e.getRawX()-dx);pp.y=y+(int)(e.getRawY()-dy);wm.updateViewLayout(pill,pp);return true;}return false;}});
    }
    void toggle(){if(panel!=null){wm.removeView(panel);panel=null;return;}
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(8,8,8,8);box.setBackground(bg(0xF20A0A0A));
        TextView h=label("ZENIN KILL",18);box.addView(h);box.addView(label("VISUAL MENU",12));box.addView(label("Демо-панель",14));
        TextView close=label("ЗАКРЫТЬ",13);close.setBackground(bg(0xFF222222));box.addView(close);close.setOnClickListener(v->toggle());
        panel=box;mp=new WindowManager.LayoutParams(-2,-2,type(),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
        mp.gravity=Gravity.TOP|Gravity.LEFT;mp.x=pp.x;mp.y=pp.y+60;wm.addView(panel,mp);
    }
    public int onStartCommand(Intent i,int f,int id){return START_NOT_STICKY;}
    public void onDestroy(){if(panel!=null)wm.removeView(panel);if(pill!=null)wm.removeView(pill);super.onDestroy();}
    public IBinder onBind(Intent i){return null;}
}
