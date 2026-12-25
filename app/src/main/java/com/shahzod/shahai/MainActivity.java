package com.shahzod.shahai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    LinearLayout layout;

    public void onCreate(Bundle b) {
        super.onCreate(b);
        home();
    }

    void setup() {
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.rgb(8, 12, 25));
        setContentView(layout);
    }

    void home() {
        setup();
        layout.setGravity(Gravity.CENTER);
        TextView title = new TextView(this);
        title.setText("SHAH AI 4.0");
        title.setTextSize(32);
        title.setTextColor(Color.CYAN);
        layout.addView(title);
        Button chat = new Button(this);
        chat.setText("START AI CHAT");
        layout.addView(chat);
        chat.setOnClickListener(v -> chat());
    }

    void chat() {
        setup();
        TextView messages = new TextView(this);
        messages.setText("SHAH AI: Привет!");
        messages.setTextColor(Color.WHITE);
        messages.setTextSize(20);
        layout.addView(messages, new LinearLayout.LayoutParams(-1, 0, 1));
        EditText input = new EditText(this);
        input.setHint("Напиши сообщение...");
        input.setTextColor(Color.WHITE);
        layout.addView(input);
        Button send = new Button(this);
        send.setText("SEND");
        layout.addView(send);
        send.setOnClickListener(v -> {
            String msg = input.getText().toString().trim();
            if (!msg.isEmpty()) {
                messages.append("\nВы: " + msg);
                input.setText("");
            }
        });
    }
}
