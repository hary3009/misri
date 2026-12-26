package id.misri.app;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.RingtoneManager;
import android.os.IBinder;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.HashMap;

public class BubbleService extends Service {
    private WindowManager wm;
    private final HashMap<Integer, View> cards = new HashMap<>();

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(
                "misri", "Misri", NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
        startForeground(1, new Notification.Builder(this, "misri")
                .setContentTitle("Misri lagi ngingetin")
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .build());
        wm = getSystemService(WindowManager.class);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && Settings.canDrawOverlays(this)) {
            show(intent.getIntExtra("id", 0), intent.getStringExtra("text"));
        } else if (cards.isEmpty()) {
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private void show(int id, String text) {
        View old = cards.remove(id);
        if (old != null) wm.removeView(old);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 48, 48, 48);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.WHITE);
        shape.setCornerRadius(48);
        shape.setStroke(6, Color.rgb(108, 74, 182));
        box.setBackground(shape);
        TextView title = new TextView(this);
        title.setText("Misri: waktunya " + text);
        title.setTextSize(20);
        title.setTextColor(Color.BLACK);
        box.addView(title);
        button(box, "Selesai", () -> {
            Jadwal.finish(this, id, "selesai");
            close(id);
        });
        button(box, "Tunda 10 menit", () -> {
            Jadwal.setAlarm(this, id, "tunda", System.currentTimeMillis() + 600000);
            close(id);
        });
        button(box, "Lewati", () -> {
            Jadwal.finish(this, id, "lewati");
            close(id);
        });

        wm.addView(box, new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT));
        cards.put(id, box);
        RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_NOTIFICATION)).play();
    }

    private void button(LinearLayout box, String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }

    private void close(int id) {
        View card = cards.remove(id);
        if (card != null) wm.removeView(card);
        if (cards.isEmpty()) stopSelf();
    }

    @Override
    public void onDestroy() {
        for (View card : cards.values()) wm.removeView(card);
        cards.clear();
        super.onDestroy();
    }
}
