package com.pulse.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class SettingsActivity extends Activity {
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(28), dp(22), dp(22));
        page.setBackgroundColor(0xFF10111A);
        TextView title = new TextView(this);
        title.setText("PULSE KEYBOARD");
        title.setTextColor(0xFFF4F0FF); title.setTextSize(27); title.setLetterSpacing(.04f);
        page.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Hybrid Glass + Material 3\nСтеклянная поверхность. Удобная клавиатура. Никакой магии в настройках.");
        sub.setTextColor(0xFFBDB8CE); sub.setTextSize(14);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.topMargin=dp(8); sp.bottomMargin=dp(24); page.addView(sub, sp);
        addButton(page, "1. Включить PULSE KEYBOARD", v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        addButton(page, "2. Выбрать клавиатуру", v -> {
            try { ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker(); }
            catch(Exception ignored) { startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)); }
        });
        TextView note = new TextView(this);
        note.setText("После включения открой любое поле ввода и выбери PULSE KEYBOARD.\n\nСборка 1.0.0 • Android 6.0+");
        note.setTextColor(0xFF918BA5); note.setTextSize(13);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(24); page.addView(note,np);
        setContentView(page);
    }
    private void addButton(LinearLayout parent, String text, View.OnClickListener click) {
        Button b = new Button(this); b.setText(text); b.setAllCaps(false); b.setTextSize(15);
        b.setTextColor(0xFF211B32); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFD0BCFF));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(56)); p.bottomMargin=dp(12);
        parent.addView(b,p); b.setOnClickListener(click);
    }
}
