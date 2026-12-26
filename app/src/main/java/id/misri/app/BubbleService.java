package id.misri.app;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.view.*;
import android.widget.*;
import java.util.*;

public class BubbleService extends Service {
    private WindowManager wm;
    private final HashMap<Integer, View> cards = new HashMap<>();
    private final ArrayList<String> pending = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private boolean ready;
    private int waiting;

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(
                "misri", "Misri", NotificationManager.IMPORTANCE_LOW));
        nm.createNotificationChannel(new NotificationChannel(
                "penting", "Pengingat", NotificationManager.IMPORTANCE_HIGH));
        startForeground(1, new Notification.Builder(this, "misri")
                .setContentTitle("Misri lagi ngingetin")
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .build());
        wm = getSystemService(WindowManager.class);
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.SUCCESS) {
                waiting = 0;
                pending.clear();
                handler.post(this::stopIfIdle);
                return;
            }
            SuaraActivity.apply(this, tts);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String u) { }
                @Override
                public void onDone(String u) { handler.post(() -> spoken()); }
                @Override
                public void onError(String u) { handler.post(() -> spoken()); }
            });
            ready = true;
            for (String s : pending) speak(s);
            pending.clear();
        });
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            stopIfIdle();
            return START_NOT_STICKY;
        }
        int id = intent.getIntExtra("id", 0);
        String text = intent.getStringExtra("text");
        int mark = getSharedPreferences("tanda", MODE_PRIVATE).getInt("" + id, 0);
        boolean important = (mark & 1) != 0;
        boolean secret = (mark & 2) != 0;
        boolean mute = getSharedPreferences("tanda", MODE_PRIVATE)
                .getBoolean("bisu", false);
        boolean talk = !mute && !secret;
        boolean locked = getSystemService(KeyguardManager.class).isKeyguardLocked()
                || !getSystemService(PowerManager.class).isInteractive();

        if (locked || !Settings.canDrawOverlays(this)) {
            alert(id, text, important, secret);
        } else {
            show(id, text);
            if (!talk) RingtoneManager.getRingtone(this, RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_NOTIFICATION)).play();
        }
        if (talk) {
            waiting++;
            if (ready) speak(text);
            else pending.add(text);
        }
        stopIfIdle();
        return START_NOT_STICKY;
    }

    private void speak(String s) {
        tts.playSilentUtterance(1500, TextToSpeech.QUEUE_ADD, null);
        if (tts.speak(s, TextToSpeech.QUEUE_ADD, null, "misri") == TextToSpeech.ERROR) {
            spoken();
        }
    }

    private void spoken() {
        if (waiting > 0) waiting--;
        stopIfIdle();
    }

    private void stopIfIdle() {
        if (cards.isEmpty() && waiting == 0) stopSelf();
    }

    private void alert(int id, String text, boolean important, boolean secret) {
        Intent i = new Intent(this, LayarActivity.class)
                .setData(Uri.parse("misri://layar/" + id))
                .putExtra("id", id)
                .putExtra("text", text)
                .putExtra("secret", secret);
        PendingIntent open = PendingIntent.getActivity(this, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = new Notification.Builder(this, "penting")
                .setContentTitle("Misri")
                .setContentText(secret ? "Ada pengingat" : text)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(secret ? Notification.VISIBILITY_PRIVATE
                        : Notification.VISIBILITY_PUBLIC)
                .setContentIntent(open);
        if (important) b.setFullScreenIntent(open, true);
        getSystemService(NotificationManager.class).notify(id, b.build());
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
        title.setText(text);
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
                WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = 60;
        wm.addView(box, p);
        cards.put(id, box);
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
        stopIfIdle();
    }

    @Override
    public void onDestroy() {
        for (View card : cards.values()) wm.removeView(card);
        cards.clear();
        tts.shutdown();
        super.onDestroy();
    }
}
