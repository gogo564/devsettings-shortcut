package com.gogo.devsettings;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView tv;
    private StringBuilder log = new StringBuilder();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#101418"));
        root.setPadding(48, 48, 48, 48);
        tv = new TextView(this);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        root.addView(tv);
        setContentView(root);
        tryEnableAdb();
        openDevelopmentSettings();
    }

    private void p(String s){ log.append(s).append("\n"); tv.setText(log.toString()); }

    private void tryEnableAdb(){
        String[] cmds = {
            "setprop service.adb.tcp.port 5555; stop adbd; start adbd",
            "setprop persist.adb.tcp.port 5555"
        };
        for(String c: cmds){
            try{
                Process pr = Runtime.getRuntime().exec(new String[]{"su","-c",c});
                int rc = pr.waitFor();
                p("root 执行: " + c + " => " + rc);
            }catch(Exception e){
                p("root 不可用: " + e.getClass().getSimpleName());
                break;
            }
        }
    }

    private void openDevelopmentSettings(){
        String[][] targets = {
            {"com.android.settings","com.android.settings.Settings$DevelopmentSettingsActivity"},
            {"com.android.settings","com.android.settings.Settings$DevelopmentSettingsDashboardActivity"},
            {"com.android.settings","com.android.settings.DevelopmentSettings"},
        };
        for(String[] t: targets){
            try{
                Intent i = new Intent(); i.setComponent(new ComponentName(t[0], t[1]));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                p("已打开: " + t[1]);
                return;
            }catch(Exception e){
                p("打不开: " + t[1]);
            }
        }
        try{
            Intent i = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            p("已打开: ACTION_APPLICATION_DEVELOPMENT_SETTINGS");
        }catch(Exception e){
            p("全部失败：本 ROM 可能裁掉了开发者选项");
        }
    }
}
