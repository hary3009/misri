package id.misri.app;

import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.*;
import android.widget.TextView;
import android.widget.Toast;

public class BubbleService extends Service {
    private WindowManager wm;
    private TextView bubble;

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationChannel channel = new NotificationChannel(
                "misri", "Misri", NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
        startForeground(1, new Notification.Builder(this, "misri")
                .setContentTitle("Misri aktif")
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .build());

        wm = getSystemService(WindowManager.class);
        bubble = new TextView(this);
        bubble.setText("M");
        bubble.setTextSize(24);
        bubble.setTextColor(Color.WHITE);
        bubble.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(108, 74, 182));
        bubble.setBackground(circle);

        int size = (int) (60 * getResources().getDisplayMetrics().density);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(size, size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.y = 300;

        bubble.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY;
            float touchX, touchY;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = p.x;
                    startY = p.y;
                    touchX = e.getRawX();
                    touchY = e.getRawY();
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    p.x = startX + (int) (e.getRawX() - touchX);
                    p.y = startY + (int) (e.getRawY() - touchY);
                    wm.updateViewLayout(bubble, p);
                } else if (e.getAction() == MotionEvent.ACTION_UP
                        && Math.abs(e.getRawX() - touchX) < 10
                        && Math.abs(e.getRawY() - touchY) < 10) {
                    Toast.makeText(BubbleService.this, "Halo, gue Misri!",
                            Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });
        wm.addView(bubble, p);
    }

    @Override
    public void onDestroy() {
        if (bubble != null) wm.removeView(bubble);
        super.onDestroy();
    }
}
