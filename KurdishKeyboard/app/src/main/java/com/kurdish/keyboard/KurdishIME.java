package com.kurdish.keyboard;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class KurdishIME extends InputMethodService {
    private static final int LETTERS = 0, SYMBOLS = 1, EMOJI = 2;

    // Visual order, left to right. Each row is split on spaces.
    private static final String[] LETTER_ROWS = {
            "1 2 3 4 5 6 7 8 9 0",
            "پ ئ ق ف غ ع ھ ە ت خ ح",
            "ج چ ش س ی ێ ل ڵ ا ن ب",
            "ز ژ ڕ ر ۆ و ڤ ک گ د"
    };
    private static final String[] SYMBOL_ROWS = {
            "١ ٢ ٣ ٤ ٥ ٦ ٧ ٨ ٩ ٠",
            "- / : ؛ ( ) $ & @ \" «",
            ". ، ؟ ! ' » _ + = % *",
            "# [ ] { } ^ | ~ < >"
    };
    private static final String[] EMOJI_ROWS = {
            "💯 ✅ ❌ ⭐ 🌙 🌷 ☕ 🎂",
            "😀 😂 🤣 😊 😍 🥰 😘 😎",
            "😢 😭 😡 🤔 😅 🙂 😉 😴",
            "👍 👎 👏 🙏 💪 👌 👋 ❤️"
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable repeatDelete = new Runnable() {
        @Override
        public void run() {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
            handler.postDelayed(this, 70);
        }
    };

    private LinearLayout keyboard;
    private TextView enterKey;
    private int page = LETTERS;

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        keyboard.setBackgroundColor(Color.rgb(31, 31, 31));
        keyboard.setPadding(dp(3), dp(6), dp(3), dp(6));
        build();
        return keyboard;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (enterKey != null) enterKey.setText(enterLabel());
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        handler.removeCallbacks(repeatDelete);
        super.onFinishInputView(finishingInput);
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    private void build() {
        keyboard.removeAllViews();
        String[] rows = page == LETTERS ? LETTER_ROWS : page == SYMBOLS ? SYMBOL_ROWS : EMOJI_ROWS;

        for (int i = 0; i < rows.length; i++) {
            boolean numberRow = page == LETTERS && i == 0;
            LinearLayout row = newRow(numberRow ? 40 : 50);
            for (String s : rows[i].split(" ")) {
                TextView key = addKey(row, s, page == EMOJI ? 24 : 22, 81);
                key.setOnClickListener(v -> type(v, s));
            }
            // the number row has one empty slot on the right, as in the design
            if (numberRow) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 81));
            if (i == rows.length - 1) addDelete(row);
        }

        LinearLayout bottom = newRow(50);
        TextView switcher = addKey(bottom, page == LETTERS ? "١٢٣" : "ئبپ", 17, 120);
        switcher.setOnClickListener(v -> show(page == LETTERS ? SYMBOLS : LETTERS));

        TextView emoji = addKey(bottom, "😀", 20, 121);
        emoji.setOnClickListener(v -> show(EMOJI));

        TextView globe = addKey(bottom, "🌐", 20, 120);
        globe.setOnClickListener(v -> nextKeyboard());

        TextView space = addKey(bottom, "بۆشایی", 17, 410);
        space.setOnClickListener(v -> type(v, " "));

        enterKey = addKey(bottom, enterLabel(), 17, 263);
        enterKey.setOnClickListener(v -> enter());
    }

    private void show(int newPage) {
        page = newPage;
        build();
    }

    private LinearLayout newRow(int height) {
        LinearLayout row = new LinearLayout(this);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        keyboard.addView(row, new LinearLayout.LayoutParams(-1, dp(height)));
        return row;
    }

    private TextView addKey(LinearLayout row, String label, int size, float weight) {
        TextView key = new TextView(this);
        key.setText(label);
        key.setGravity(Gravity.CENTER);
        key.setIncludeFontPadding(false);
        key.setSingleLine(true);
        key.setTextColor(Color.WHITE);
        key.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);

        StateListDrawable background = new StateListDrawable();
        background.addState(new int[]{android.R.attr.state_pressed}, rounded(Color.rgb(115, 115, 115)));
        background.addState(new int[]{}, rounded(Color.rgb(70, 70, 70)));
        key.setBackground(background);
        key.setClickable(true);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, weight);
        params.setMargins(dp(2), dp(4), dp(2), dp(4));
        row.addView(key, params);
        return key;
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(8));
        return shape;
    }

    private void addDelete(LinearLayout row) {
        TextView delete = addKey(row, "⌫", 22, 101);
        delete.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.setPressed(true);
                    feedback(v);
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                    handler.postDelayed(repeatDelete, 400);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.setPressed(false);
                    handler.removeCallbacks(repeatDelete);
                    break;
            }
            return true;
        });
    }

    private void feedback(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private void type(View v, String text) {
        InputConnection input = getCurrentInputConnection();
        if (input == null) return;
        feedback(v);
        input.commitText(text, 1);
    }

    private int action() {
        EditorInfo info = getCurrentInputEditorInfo();
        if (info == null || (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            return EditorInfo.IME_ACTION_NONE;
        }
        return info.imeOptions & EditorInfo.IME_MASK_ACTION;
    }

    private String enterLabel() {
        switch (action()) {
            case EditorInfo.IME_ACTION_SEARCH: return "search";
            case EditorInfo.IME_ACTION_GO: return "go";
            case EditorInfo.IME_ACTION_SEND: return "send";
            case EditorInfo.IME_ACTION_DONE: return "done";
            case EditorInfo.IME_ACTION_NEXT: return "next";
            default: return "⏎";
        }
    }

    private void enter() {
        InputConnection input = getCurrentInputConnection();
        if (input == null) return;
        int action = action();
        if (action == EditorInfo.IME_ACTION_NONE || action == EditorInfo.IME_ACTION_UNSPECIFIED) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
        } else {
            input.performEditorAction(action);
        }
    }

    private void nextKeyboard() {
        boolean switched = Build.VERSION.SDK_INT >= 28 && switchToNextInputMethod(false);
        if (!switched) {
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
