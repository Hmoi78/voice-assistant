package com.mohimen.assistant;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    TextToSpeech tts;
    TextView status;
    Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, st -> tts.setLanguage(new Locale("ar")));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(40, 40, 40, 40);

        status = new TextView(this);
        status.setText("اضغط تكلم وقل أمرك");
        status.setTextSize(20);

        Button enable = new Button(this);
        enable.setText("فعّل الخدمة");
        enable.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button talk = new Button(this);
        talk.setText("تكلم");
        talk.setOnClickListener(v -> listen());

        box.addView(status);
        box.addView(enable);
        box.addView(talk);
        setContentView(box);
    }

    void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar");
        startActivityForResult(i, 1);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1 && res == RESULT_OK && data != null) {
            ArrayList<String> r =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) handle(r.get(0));
        }
    }

    void say(String s) {
        status.setText(s);
        tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "a");
    }

    void handle(String t) {
        AssistantService s = AssistantService.instance;
        if (s == null) {
            say("فعّل الخدمة أولاً");
            return;
        }
        if (t.startsWith("افتح ")) {
            String name = t.substring(5);
            s.goHome();
            handler.postDelayed(() -> {
                if (!s.clickText(name)) say("ما لقيت " + name);
            }, 1000);
        } else if (t.startsWith("اضغط ")) {
            String name = t.substring(5);
            if (!s.clickText(name)) say("ما لقيت " + name);
        } else if (t.startsWith("اكتب ")) {
            s.typeText(t.substring(5));
        } else if (t.contains("ارجع")) {
            s.goBack();
        } else if (t.contains("الرئيسية")) {
            s.goHome();
        } else {
            say("ما فهمت: " + t);
        }
    }
}
