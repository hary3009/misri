package id.misri.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.View;
import android.widget.*;
import java.util.*;

public class SuaraActivity extends Activity {
    private TextToSpeech tts;
    private final ArrayList<String> names = new ArrayList<>();
    private Spinner voice;
    private SeekBar speed, pitch;

    static void apply(Context c, TextToSpeech t) {
        SharedPreferences p = c.getSharedPreferences("tanda", MODE_PRIVATE);
        t.setLanguage(new Locale("id", "ID"));
        t.setSpeechRate(p.getFloat("laju", 1f));
        t.setPitch(p.getFloat("nada", 1f));
        String name = p.getString("suara", "");
        Set<Voice> all = t.getVoices();
        if (all == null) return;
        for (Voice v : all) {
            if (v.getName().equals(name)) t.setVoice(v);
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) build();
            else Toast.makeText(this, "Text-to-Speech gagal", Toast.LENGTH_LONG).show();
        });
    }

    private void build() {
        SharedPreferences p = getSharedPreferences("tanda", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        names.add("");
        Set<Voice> all = tts.getVoices();
        if (all != null) {
            for (Voice v : all) {
                String lang = v.getLocale().getLanguage();
                if ((lang.equals("id") || lang.equals("in") || lang.equals("ind"))
                        && !v.getFeatures().contains(
                                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) {
                    names.add(v.getName());
                }
            }
        }
        ArrayList<String> labels = new ArrayList<>();
        labels.add("Bawaan HP");
        for (int i = 1; i < names.size(); i++) {
            labels.add("Suara " + i + " (" + names.get(i) + ")");
        }
        voice = new Spinner(this);
        voice.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, labels));
        voice.setSelection(Math.max(0, names.indexOf(p.getString("suara", ""))));
        root.addView(voice);

        speed = slider(root, "Kecepatan", p.getFloat("laju", 1f));
        pitch = slider(root, "Nada (kiri berat, kanan cempreng)", p.getFloat("nada", 1f));

        button(root, "Coba", v -> {
            save();
            apply(this, tts);
            tts.speak("Bro, isi bensin dulu sebelum narik",
                    TextToSpeech.QUEUE_FLUSH, null, "coba");
        });
        button(root, "Simpan", v -> {
            save();
            finish();
        });
        setContentView(root);
    }

    private SeekBar slider(LinearLayout root, String label, float value) {
        TextView t = new TextView(this);
        t.setText(label);
        root.addView(t);
        SeekBar s = new SeekBar(this);
        s.setMax(100);
        s.setProgress(Math.round(value * 100) - 50);
        root.addView(s);
        return s;
    }

    private void button(LinearLayout root, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(action);
        root.addView(b);
    }

    private void save() {
        getSharedPreferences("tanda", MODE_PRIVATE).edit()
                .putString("suara", names.get(voice.getSelectedItemPosition()))
                .putFloat("laju", (speed.getProgress() + 50) / 100f)
                .putFloat("nada", (pitch.getProgress() + 50) / 100f)
                .apply();
    }

    @Override
    protected void onDestroy() {
        tts.shutdown();
        super.onDestroy();
    }
}
