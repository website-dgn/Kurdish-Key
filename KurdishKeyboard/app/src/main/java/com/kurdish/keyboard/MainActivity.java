package com.kurdish.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        Button enable = new Button(this);
        enable.setText("١. کیبۆردەکە چالاک بکە");
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));

        Button choose = new Button(this);
        choose.setText("٢. کیبۆردەکە هەڵبژێرە");
        choose.setOnClickListener(v ->
                ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());

        EditText test = new EditText(this);
        test.setHint("لێرە تاقی بکەرەوە");

        root.addView(enable);
        root.addView(choose);
        root.addView(test, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }
}
