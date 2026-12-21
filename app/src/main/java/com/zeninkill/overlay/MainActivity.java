package com.zeninkill.overlay;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ = 10;
    public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1); l.setPadding(32,40,32,32); l.setBackgroundColor(0xFF101010);
        TextView title = new TextView(this); title.setText("ZENIN KILL"); title.setTextSize(26); title.setTextColor(-1); l.addView(title);
        TextView info = new TextView(this); info.setText("Визуальное плавающее меню. Не изменяет Standoff 2 и не содержит игровых функций."); info.setTextColor(0xFFCCCCCC); info.setPadding(0,20,0,20); l.addView(info);
        Button on = new Button(this); on.setText("Включить плавающую кнопку"); l.addView(on);
        Button off = new Button(this); off.setText("Выключить меню"); l.addView(off);
        setContentView(l);
        on.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())), REQ);
            } else startService(new Intent(this, OverlayService.class));
        });
        off.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
    }
    protected void onActivityResult(int r,int c,Intent d) {
        super.onActivityResult(r,c,d);
        if (r==REQ && (Build.VERSION.SDK_INT<23 || Settings.canDrawOverlays(this))) startService(new Intent(this,OverlayService.class));
    }
}
