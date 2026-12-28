package com.pulse.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.res.ColorStateList;

public class PulseInputMethodService extends InputMethodService {

    private boolean english = false;
    private boolean symbols = false;

    private LinearLayout root;

    private int dp(float x) {
        return (int) (x * getResources().getDisplayMetrics().density + .5f);
    }

    private int bg = 0xE91B1B29;
    private int key = 0xD83B394D;
    private int accent = 0xFFD0BCFF;
    private int ink = 0xFFF7F1FF;

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(7), dp(9), dp(7), dp(8));
        root.setBackground(round(bg, dp(25), 0x665D5676, dp(1)));

        build();

        return root;
    }

    private GradientDrawable round(int color, int radius, int stroke, int width) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);

        if (width > 0) {
            d.setStroke(width, stroke);
        }

        return d;
    }

    private void build() {
        root.removeAllViews();

        LinearLayout tools = new LinearLayout(this);
        tools.setGravity(Gravity.CENTER_VERTICAL);

        tools.addView(
            chip("PULSE", accent, 0xFF211B32, () -> {}),
            new LinearLayout.LayoutParams(0, dp(38), 1)
        );

        tools.addView(
            chip(english ? "EN" : "RU", 0x553F3A50, ink, () -> {
                english = !english;
                build();
            }),
            new LinearLayout.LayoutParams(dp(48), dp(38))
        );

        tools.addView(
            chip("⌫", 0x553F3A50, ink, () -> delete()),
            new LinearLayout.LayoutParams(dp(48), dp(38))
        );

        root.addView(tools, new LinearLayout.LayoutParams(-1, dp(42)));

        String[] rows;

        if (symbols) {
            rows = new String[]{
                "1234567890",
                "@#$%&*-+()",
                "!?:;'/\""
            };
        } else if (english) {
            rows = new String[]{
                "qwertyuiop",
                "asdfghjkl",
                "zxcvbnm"
            };
        } else {
            rows = new String[]{
                "йцукенгшщзх",
                "фывапролджэ",
                "ячсмитьбю"
            };
        }

        for (int r = 0; r < rows.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);

            for (int i = 0; i < rows[r].length(); i++) {
                final String value = rows[r].substring(i, i + 1);

                TextView t = key(value, () -> type(value));

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, dp(49), 1);

                p.setMargins(dp(2), dp(3), dp(2), dp(3));

                line.addView(t, p);
            }

            root.addView(line, new LinearLayout.LayoutParams(-1, dp(55)));
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);

        bottom.addView(
            chip("?123", 0xFF514A68, ink, () -> {
                symbols = !symbols;
                build();
            }),
            new LinearLayout.LayoutParams(dp(58), dp(45))
        );

        bottom.addView(
            chip("☺", key, ink, () -> type("😊")),
            new LinearLayout.LayoutParams(dp(48), dp(45))
        );

        bottom.addView(
            chip("English / Русский", key, ink, () -> {
                english = !english;
                symbols = false;
                build();
            }),
            new LinearLayout.LayoutParams(0, dp(45), 1)
        );

        bottom.addView(
            chip(",", key, ink, () -> type(",")),
            new LinearLayout.LayoutParams(dp(42), dp(45))
        );

        bottom.addView(
            chip("⏎", accent, 0xFF211B32, () -> type("\n")),
            new LinearLayout.LayoutParams(dp(52), dp(45))
        );

        root.addView(bottom, new LinearLayout.LayoutParams(-1, dp(50)));

        TextView space = chip("Пробел", 0x553F3A50, ink, () -> type(" "));

        LinearLayout.LayoutParams s =
            new LinearLayout.LayoutParams(-1, dp(34));

        s.topMargin = dp(2);

        root.addView(space, s);
    }

    private TextView key(String text, Runnable action) {
        TextView t = chip(text, key, ink, action);
        t.setTextSize(20);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        return t;
    }

    private TextView chip(String text, int color, int fg, Runnable action) {
        TextView t = new TextView(this);

        t.setText(text);
        t.setTextColor(fg);
        t.setTextSize(15);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(color, dp(15), 0x446F6688, dp(1)));

        t.setOnClickListener(v -> {
            if (action != null) {
                action.run();
            }
        });

        return t;
    }

    private void type(String s) {
        InputConnection c = getCurrentInputConnection();

        if (c != null) {
            c.commitText(s, 1);
        }
    }

    private void delete() {
        InputConnection c = getCurrentInputConnection();

        if (c != null) {
            c.deleteSurroundingText(1, 0);
        }
    }
}
