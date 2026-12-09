package com.poolcoach.overlay;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private int dp(float n) { return (int)(n*getResources().getDisplayMetrics().density+.5f); }
    private TextView text(String s,int size) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE); return t; }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(24),dp(28),dp(24),dp(24)); root.setBackgroundColor(Color.rgb(14,24,31));
        root.addView(text("POOL COACH",30)); root.addView(text("Floating practice assistant",18));
        TextView instructions=text("1. Allow display over other apps.\n2. Start the assistant, then open a billiards practice table.\n3. Tap SET on the floating bar. Mark cue-ball center, target-ball center, and pocket center.\n4. Use − and + to match the ghost ball size to the real ball.\n5. Tap PLAY to leave the guide visible without capturing touches, or HIDE to remove it.\n\nManual geometry only. No screen recording, automatic shot detection, game access or automated taps. Use for practice, not competitive matches.",16);
        instructions.setPadding(0,dp(20),0,dp(20)); root.addView(instructions);
        Button permission=new Button(this); permission.setText("Allow floating overlay"); permission.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())))); root.addView(permission);
        Button start=new Button(this); start.setText("Start floating coach"); start.setOnClickListener(v->{ if(!Settings.canDrawOverlays(this)){ Toast.makeText(this,"Enable overlay permission first",Toast.LENGTH_LONG).show(); return; } startForegroundService(new Intent(this,OverlayService.class)); moveTaskToBack(true); }); root.addView(start);
        Button stop=new Button(this); stop.setText("Stop coach"); stop.setOnClickListener(v->stopService(new Intent(this,OverlayService.class))); root.addView(stop);
        scroll.addView(root); setContentView(scroll);
    }
}
