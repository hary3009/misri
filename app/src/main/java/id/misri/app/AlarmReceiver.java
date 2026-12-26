package id.misri.app;

import android.content.*;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            for (String key : Jadwal.data(c).getAll().keySet()) {
                Jadwal.schedule(c, Integer.parseInt(key));
            }
            return;
        }
        int id = intent.getIntExtra("id", 0);
        String value = Jadwal.data(c).getString("" + id, null);
        if (value == null) return;
        String[] part = value.split("\\|", 3);
        if (part[1].equals("1")) Jadwal.schedule(c, id);
        if (Jadwal.isQuiet(c)) {
            int end = Jadwal.atur(c).getInt("akhir", 0);
            Jadwal.setAlarm(c, id, "tunda", Jadwal.next(end / 60, end % 60));
            return;
        }
        c.startForegroundService(new Intent(c, BubbleService.class)
                .putExtra("id", id)
                .putExtra("text", part[2]));
    }
}
