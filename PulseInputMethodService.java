
package com.pulse.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.view.View;
import android.view.MotionEvent;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.SeekBar;
import android.widget.GridView;
import android.widget.BaseAdapter;
import android.widget.AbsListView;
import android.app.AlertDialog;

import java.util.HashMap;
import java.util.Map;

public class PulseInputMethodService extends InputMethodService {

    private boolean english = false;
    private boolean symbols = false;
    private boolean animations = true;

    private LinearLayout root;
    private LinearLayout suggestionBar;

    private String currentWord = "";
    private float downX;

    private int heightScale = 100;
    private int transparency = 88;
    private int themeIndex = 0;

    private int bg, key, accent, ink;

    private final int[][] themes = {
        {0xFF1B1B29, 0xFF3B394D, 0xFFD0BCFF, 0xFFF7F1FF},
        {0xFF101820, 0xFF263B50, 0xFF64D8CB, 0xFFFFFFFF},
        {0xFF24152F, 0xFF49305C, 0xFFFF8AC9, 0xFFFFFFFF},
        {0xFF17251D, 0xFF304D3B, 0xFF9BE7A5, 0xFFFFFFFF},
        {0xFF202020, 0xFF424242, 0xFFFFFFFF, 0xFFFFFFFF}
    };

    private final Map<String, String> corrections = new HashMap<>();

    private final String[] dictionary = {
        "привет", "приветик", "приветствие",
        "пока", "пожалуйста", "спасибо",
        "сегодня", "завтра", "вчера", "сейчас",
        "работа", "работает", "работать",
        "клавиатура", "телефон", "компьютер",
        "сообщение", "программа", "приложение",
        "разработка", "настройки", "хорошо",
        "отлично", "можно", "нужно", "почему",
        "потому", "давай", "люблю",
        "hello", "help", "keyboard", "phone",
        "computer", "thanks", "thank", "please",
        "good", "morning", "night", "today",
        "tomorrow", "beautiful", "working",
        "application", "settings", "message"
    };

    private final String[] emojis = {
        "😀","😃","😄","😁","😆","😅","😂","🤣",
        "😊","😇","🙂","🙃","😉","😍","🥰","😘",
        "😎","🤩","🥳","😭","😡","🤬","🤔","🤨",
        "😴","🥱","🤯","😱","😈","💀","👻","🤖",
        "❤️","🧡","💛","💚","💙","💜","🖤","🤍",
        "🔥","✨","⭐","🌙","⚡","💯","🎉","🎮",
        "👍","👎","👏","🙏","💪","🤝","🫶","👀",
        "🐱","🐶","🐼","🦊","🍕","🍔","🚀","💎"
    };

    private int dp(float value) {
        return (int)(value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private void loadSettings() {
        SharedPreferences p =
            getSharedPreferences("pulse_settings", MODE_PRIVATE);

        heightScale = p.getInt("height", 100);
        transparency = p.getInt("transparency", 88);
        themeIndex = p.getInt("theme", 0);
        animations = p.getBoolean("animations", true);

        themeIndex = Math.max(0,
            Math.min(themeIndex, themes.length - 1));

        corrections.put("превет", "привет");
        corrections.put("спосибо", "спасибо");
        corrections.put("пажалуйста", "пожалуйста");
        corrections.put("севодня", "сегодня");
        corrections.put("завтро", "завтра");
        corrections.put("привт", "привет");
        corrections.put("teh", "the");
        corrections.put("helo", "hello");
        corrections.put("thnaks", "thanks");
        corrections.put("recieve", "receive");

        applyTheme();
    }

    private void saveSettings() {
        getSharedPreferences("pulse_settings", MODE_PRIVATE)
            .edit()
            .putInt("height", heightScale)
            .putInt("transparency", transparency)
            .putInt("theme", themeIndex)
            .putBoolean("animations", animations)
            .apply();
    }

    private void applyTheme() {
        int[] t = themes[themeIndex];

        bg = t[0];
        key = t[1];
        accent = t[2];
        ink = t[3];

        bg = (bg & 0x00FFFFFF) |
            ((int)(255 * transparency / 100f) << 24);

        key = (key & 0x00FFFFFF) |
            ((int)(255 * transparency * 0.85f / 100f) << 24);
    }

    private GradientDrawable round(
        int color, int radius, int stroke, int width
    ) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));

        if (width > 0) {
            d.setStroke(dp(width), stroke);
        }

        return d;
    }

    @Override
    public View onCreateInputView() {
        loadSettings();

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(7), dp(8), dp(7), dp(8));
        root.setBackground(round(bg, 25, 0x665D5676, 1));

        build();
        return root;
    }

    private void toggleLanguage() {
        english = !english;
        symbols = false;
        currentWord = "";
        build();
    }

    private void build() {
        root.removeAllViews();

        LinearLayout tools = new LinearLayout(this);
        tools.setGravity(Gravity.CENTER_VERTICAL);

        tools.addView(
            chip("PULSE", accent, 0xFF211B32, null),
            new LinearLayout.LayoutParams(0, dp(38), 1)
        );

        tools.addView(
            chip(english ? "EN" : "RU", key, ink,
                () -> toggleLanguage()),
            new LinearLayout.LayoutParams(dp(43), dp(38))
        );

        tools.addView(
            chip("📋", key, ink, () -> showClipboard()),
            new LinearLayout.LayoutParams(dp(43), dp(38))
        );

        tools.addView(
            chip("⚙", key, ink, () -> showSettings()),
            new LinearLayout.LayoutParams(dp(43), dp(38))
        );

        tools.addView(
            chip("⌫", key, ink, () -> delete()),
            new LinearLayout.LayoutParams(dp(43), dp(38))
        );

        root.addView(tools,
            new LinearLayout.LayoutParams(-1, dp(42)));

        suggestionBar = new LinearLayout(this);
        suggestionBar.setGravity(Gravity.CENTER);

        root.addView(suggestionBar,
            new LinearLayout.LayoutParams(-1, dp(34)));

        updateSuggestions();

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

        String[] numbers = {
            "1","2","3","4","5",
            "6","7","8","9","0"
        };

        for (int r = 0; r < rows.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);

            for (int i = 0; i < rows[r].length(); i++) {
                final String value = rows[r].substring(i, i + 1);

                TextView t = keyView(value,
                    () -> type(value));

                if (r == 0 && !symbols && i < numbers.length) {
                    final String number = numbers[i];

                    t.setOnLongClickListener(v -> {
                        type(number);
                        return true;
                    });
                }

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(
                        0, dp(49 * heightScale / 100f), 1
                    );

                p.setMargins(dp(2), dp(3), dp(2), dp(3));
                line.addView(t, p);
            }

            root.addView(line,
                new LinearLayout.LayoutParams(
                    -1, dp(55 * heightScale / 100f)
                ));
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(0, 0, dp(40), 0);
        bottom.addView(
            chip("?123", key, ink, () -> {
                symbols = !symbols;
                build();
            }),
            new LinearLayout.LayoutParams(dp(53), dp(46))
        );

        bottom.addView(
            chip("😀", key, ink, () -> showEmojiPicker()),
            new LinearLayout.LayoutParams(dp(45), dp(46))
        );

        TextView space = chip(
            english ? "English" : "Русский",
            key, ink, null
        );

        space.setTextSize(14);

        LinearLayout.LayoutParams spaceParams =
            new LinearLayout.LayoutParams(0, dp(46), 1);

        spaceParams.setMargins(dp(3), 0, dp(3), 0);
        bottom.addView(space, spaceParams);

        space.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getX();
                    return true;

                case MotionEvent.ACTION_UP:
                    float dx = event.getX() - downX;

                    if (Math.abs(dx) > dp(35)) {
                        toggleLanguage();
                    } else {
                        type(" ");
                    }
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    return true;
            }
            return true;
        });

        bottom.addView(
            chip("🌐", key, ink,
                () -> toggleLanguage()),
            new LinearLayout.LayoutParams(dp(43), dp(46))
        );

        bottom.addView(
            chip(",", key, ink, () -> type(",")),
            new LinearLayout.LayoutParams(dp(35), dp(46))
        );

        bottom.addView(
            chip("↵", accent, 0xFF211B32,
                () -> type("\n")),
            new LinearLayout.LayoutParams(dp(45), dp(46))
        );

        root.addView(bottom,
            new LinearLayout.LayoutParams(-1, dp(51)));
    }

    private void showEmojiPicker() {
        GridView grid = new GridView(this);

        grid.setNumColumns(6);
        grid.setPadding(dp(8), dp(8), dp(8), dp(8));
        grid.setVerticalSpacing(dp(5));
        grid.setHorizontalSpacing(dp(5));

        grid.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return emojis.length;
            }

            @Override
            public Object getItem(int position) {
                return emojis[position];
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(
                int position, View convertView,
                android.view.ViewGroup parent
            ) {
                TextView item = new TextView(
                    PulseInputMethodService.this
                );

                item.setText(emojis[position]);
                item.setTextSize(27);
                item.setGravity(Gravity.CENTER);

                item.setLayoutParams(
                    new AbsListView.LayoutParams(
                        dp(48), dp(48)
                    )
                );

                return item;
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("PULSE EMOJI")
            .setView(grid)
            .setNegativeButton("Закрыть", null)
            .create();

        grid.setOnItemClickListener(
            (parent, view, position, id) -> {
                type(emojis[position]);
                dialog.dismiss();
            }
        );

        dialog.show();
    }

    private void updateSuggestions() {
        if (suggestionBar == null) return;

        suggestionBar.removeAllViews();

        if (currentWord.length() < 2) return;

        int count = 0;
        String prefix = currentWord.toLowerCase();

        for (String word : dictionary) {
            if (word.startsWith(prefix) &&
                !word.equals(prefix)) {

                final String candidate = word;

                TextView suggestion = chip(
                    candidate, key, ink,
                    () -> replaceWord(candidate)
                );

                suggestion.setTextSize(13);

                suggestionBar.addView(
                    suggestion,
                    new LinearLayout.LayoutParams(
                        0, dp(32), 1
                    )
                );

                count++;

                if (count >= 3) break;
            }
        }
    }

    private void replaceWord(String replacement) {
        InputConnection c = getCurrentInputConnection();

        if (c == null || currentWord.isEmpty()) return;

        c.deleteSurroundingText(currentWord.length(), 0);
        c.commitText(replacement, 1);

        currentWord = replacement;
        updateSuggestions();
    }

    private void type(String value) {
        InputConnection c = getCurrentInputConnection();
        if (c == null) return;

        if (value.equals(" ")) {
            String corrected = corrections.get(
                currentWord.toLowerCase()
            );

            if (corrected != null && !currentWord.isEmpty()) {
                c.deleteSurroundingText(currentWord.length(), 0);
                c.commitText(corrected + " ", 1);
            } else {
                c.commitText(" ", 1);
            }

            currentWord = "";
            updateSuggestions();
            return;
        }

        c.commitText(value, 1);

        if (value.length() == 1 &&
            Character.isLetter(value.charAt(0))) {
            currentWord += value;
        } else {
            currentWord = "";
        }

        updateSuggestions();
    }

    private void delete() {
        InputConnection c = getCurrentInputConnection();

        if (c != null) {
            c.deleteSurroundingText(1, 0);

            if (!currentWord.isEmpty()) {
                currentWord = currentWord.substring(
                    0, currentWord.length() - 1
                );
            }

            updateSuggestions();
        }
    }

    private void showClipboard() {
        ClipboardManager manager =
            (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);

        if (manager == null ||
            !manager.hasPrimaryClip()) {
            new AlertDialog.Builder(this)
                .setTitle("PULSE Clipboard")
                .setMessage("Буфер обмена пуст")
                .setPositiveButton("OK", null)
                .show();
            return;
        }

        ClipData clip = manager.getPrimaryClip();

        if (clip == null || clip.getItemCount() == 0) return;

        String[] entries = new String[clip.getItemCount()];

        for (int i = 0; i < clip.getItemCount(); i++) {
            CharSequence text =
                clip.getItemAt(i).coerceToText(this);

            entries[i] = text == null ? "" : text.toString();
        }

        new AlertDialog.Builder(this)
            .setTitle("PULSE Clipboard")
            .setItems(entries, (dialog, which) -> {
                type(entries[which]);
            })
            .setNegativeButton("Закрыть", null)
            .show();
    }

    private void showSettings() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(12), dp(20), dp(8));

        TextView heightLabel = new TextView(this);
        heightLabel.setText("Высота: " + heightScale + "%");
        panel.addView(heightLabel);

        SeekBar heightSeek = new SeekBar(this);
        heightSeek.setMax(60);
        heightSeek.setProgress(heightScale - 70);
        panel.addView(heightSeek);

        TextView transparencyLabel = new TextView(this);
        transparencyLabel.setText(
            "Непрозрачность: " + transparency + "%"
        );
        panel.addView(transparencyLabel);

        SeekBar transparencySeek = new SeekBar(this);
        transparencySeek.setMax(60);
        transparencySeek.setProgress(transparency - 40);
        panel.addView(transparencySeek);

        heightSeek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean user
                ) {
                    heightLabel.setText(
                        "Высота: " + (progress + 70) + "%"
                    );
                }

                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        transparencySeek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean user
                ) {
                    transparencyLabel.setText(
                        "Непрозрачность: " +
                        (progress + 40) + "%"
                    );
                }

                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        new AlertDialog.Builder(this)
            .setTitle("PULSE SETTINGS")
            .setView(panel)
            .setPositiveButton("Сохранить", (dialog, which) -> {
                heightScale = heightSeek.getProgress() + 70;
                transparency =
                    transparencySeek.getProgress() + 40;

                saveSettings();
                applyTheme();
                build();
            })
            .setNeutralButton("Следующая тема", (dialog, which) -> {
                themeIndex = (themeIndex + 1) % themes.length;
                applyTheme();
                saveSettings();
                build();
            })
            .setNegativeButton(
                animations ? "Отключить анимации" :
                    "Включить анимации",
                (dialog, which) -> {
                    animations = !animations;
                    saveSettings();
                }
            )
            .show();
    }

    private TextView keyView(String text, Runnable action) {
        TextView t = chip(text, key, ink, action);
        t.setTextSize(20);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private TextView chip(
        String text, int color, int foreground, Runnable action
    ) {
        TextView t = new TextView(this);

        t.setText(text);
        t.setTextColor(foreground);
        t.setTextSize(15);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(color, 15, 0x446F6688, 1));

        t.setOnClickListener(v -> {
            if (animations) {
                t.animate()
                    .scaleX(0.94f)
                    .scaleY(0.94f)
                    .setDuration(65)
                    .withEndAction(() ->
                        t.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(80)
                            .start()
                    )
                    .start();
            }

            if (action != null) action.run();
        });

        return t;
    }
}
