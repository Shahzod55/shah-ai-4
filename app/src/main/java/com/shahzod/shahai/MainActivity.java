package com.shahzod.shahai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.common.util.concurrent.*;

public class MainActivity extends Activity {
    LinearLayout layout;
    TextView messages;
    EditText input;
    Button send;
    GenerativeModelFutures model;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        FirebaseApp.initializeApp(this);

        FirebaseAppCheck appCheck = FirebaseAppCheck.getInstance();
        appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        );

        GenerativeModel ai = FirebaseAI.getInstance(
            GenerativeBackend.googleAI()
        ).generativeModel("gemini-4-hydrogen");

        model = GenerativeModelFutures.from(ai);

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
        title.setText("Shahzod AI");
        title.setTextSize(32);
        title.setTextColor(Color.CYAN);
        layout.addView(title);

        Button chat = new Button(this);
        chat.setText("START AI CHAT");
        layout.addView(chat);
        chat.setOnClickListener(v -> chat());

        Button debug = new Button(this);
        debug.setText("DEBUG TOKEN");
        layout.addView(debug);
        debug.setOnClickListener(v -> showDebugToken());
    }

    void chat() {
        setup();

        messages = new TextView(this);
        messages.setText("Shahzod AI: Привет! Я Shahzod AI. Чем могу помочь?");
        messages.setTextColor(Color.WHITE);
        messages.setTextSize(18);
        layout.addView(messages, new LinearLayout.LayoutParams(-1, 0, 1));

        input = new EditText(this);
        input.setHint("Напиши сообщение...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        layout.addView(input);

        send = new Button(this);
        send.setText("SEND");
        layout.addView(send);
        send.setOnClickListener(v -> sendMessage());
    }

    void sendMessage() {
        String msg = input.getText().toString().trim();

        if (msg.isEmpty()) return;

        messages.append("\n\nВы: " + msg);
        input.setText("");
        send.setEnabled(false);
        send.setText("ОЖИДАЙ...");

        Content prompt = new Content.Builder()
            .addText(msg)
            .build();

        ListenableFuture<GenerateContentResponse> response =
            model.generateContent(prompt);

        Futures.addCallback(response,
            new FutureCallback<GenerateContentResponse>() {
                @Override
                public void onSuccess(GenerateContentResponse result) {
                    runOnUiThread(() -> {
                        messages.append("\n\nShahzod AI: " + result.getText());
                        send.setEnabled(true);
                        send.setText("SEND");
                    });
                }

                @Override
                public void onFailure(Throwable t) {
                    runOnUiThread(() -> {
                        messages.append("\n\nОшибка: " + t.getMessage());
                        send.setEnabled(true);
                        send.setText("SEND");
                    });
                }
            },
            MoreExecutors.directExecutor()
        );
    }

    void showDebugToken() {
        FirebaseAppCheck.getInstance().getAppCheckToken(true)
            .addOnCompleteListener(task -> {
                new Thread(() -> {
                    String token = null;
                    try {
                        Process p = new ProcessBuilder(
                            "logcat", "-d",
                            "--pid=" + android.os.Process.myPid(),
                            "-s", "DebugAppCheckProvider"
                        ).start();

                        java.io.BufferedReader r =
                            new java.io.BufferedReader(
                                new java.io.InputStreamReader(
                                    p.getInputStream()));

                        String line;
                        while ((line = r.readLine()) != null) {
                            java.util.regex.Matcher m =
                                java.util.regex.Pattern.compile(
                                "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
                                ).matcher(line);
                            if (m.find()) token = m.group();
                        }
                    } catch (Exception ignored) {}

                    final String value = token;
                    runOnUiThread(() -> {
                        new android.app.AlertDialog.Builder(this)
                            .setTitle("App Check Debug")
                            .setMessage(value == null
                                ? "Токен не найден"
                                : value)
                            .setPositiveButton("OK", null)
                            .show();
                    });
                }).start();
            });
    }
}
