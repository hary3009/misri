package id.misri.app;

import android.app.*;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class LayarActivity extends Activity {
    private int id;
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getIntExtra("id", 0);
        String text = getIntent().getStringExtra("text");
        boolean secret = getIntent().getBooleanExtra("secret", false);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(48, 48, 48, 48);
        root.setBackgroundColor(Color.rgb(108, 74, 182));

        TextView title = new TextView(this);
        title.setText(secret ? "Pengingat pribadi (tap buat lihat)" : "Waktunya " + text);
        title.setOnClickListener(v -> title.setText("Waktunya " + text));
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        button("Selesai", () -> Jadwal.finish(this, id, "selesai"));
        button("Tunda 10 menit", () -> Jadwal.setAlarm(
                this, id, "tunda", System.currentTimeMillis() + 600000));
        button("Lewati", () -> Jadwal.finish(this, id, "lewati"));
        setContentView(root);
    }

    private void button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(20);
        b.setOnClickListener(v -> {
            action.run();
            getSystemService(NotificationManager.class).cancel(id);
            finish();
        });
        root.addView(b);
    }
}
