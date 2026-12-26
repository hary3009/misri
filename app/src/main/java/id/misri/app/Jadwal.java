package id.misri.app;

import android.app.*;
import android.content.*;
import android.net.Uri;
import java.util.Calendar;

class Jadwal {
    static SharedPreferences data(Context c) {
        return c.getSharedPreferences("jadwal", Context.MODE_PRIVATE);
    }

    static SharedPreferences atur(Context c) {
        return c.getSharedPreferences("atur", Context.MODE_PRIVATE);
    }

    static PendingIntent pi(Context c, int id, String kind) {
        Intent i = new Intent(c, AlarmReceiver.class)
                .setData(Uri.parse("misri://" + kind + "/" + id))
                .putExtra("id", id);
        return PendingIntent.getBroadcast(c, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void setAlarm(Context c, int id, String kind, long time) {
        c.getSystemService(AlarmManager.class).setAlarmClock(
                new AlarmManager.AlarmClockInfo(time, null), pi(c, id, kind));
    }

    static long next(int hour, int minute) {
        Calendar t = Calendar.getInstance();
        t.set(Calendar.HOUR_OF_DAY, hour);
        t.set(Calendar.MINUTE, minute);
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        if (t.getTimeInMillis() <= System.currentTimeMillis()) t.add(Calendar.DATE, 1);
        return t.getTimeInMillis();
    }

    static void schedule(Context c, int id) {
        String value = data(c).getString("" + id, null);
        if (value == null) return;
        String[] hm = value.split("\\|", 3)[0].split(":");
        setAlarm(c, id, "utama",
                next(Integer.parseInt(hm[0]), Integer.parseInt(hm[1])));
    }

    static boolean isQuiet(Context c) {
        int s = atur(c).getInt("mulai", -1);
        int e = atur(c).getInt("akhir", -1);
        if (s < 0 || s == e) return false;
        Calendar t = Calendar.getInstance();
        int now = t.get(Calendar.HOUR_OF_DAY) * 60 + t.get(Calendar.MINUTE);
        return s < e ? now >= s && now < e : now >= s || now < e;
    }

    static void finish(Context c, int id, String status) {
        SharedPreferences log = c.getSharedPreferences("catatan", Context.MODE_PRIVATE);
        Calendar t = Calendar.getInstance();
        String key = t.get(Calendar.YEAR) + "-" + t.get(Calendar.DAY_OF_YEAR) + status;
        log.edit().putInt(key, log.getInt(key, 0) + 1).apply();
        if (data(c).getString("" + id, "").contains("|0|")) remove(c, id);
    }

    static void remove(Context c, int id) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        am.cancel(pi(c, id, "utama"));
        am.cancel(pi(c, id, "tunda"));
        data(c).edit().remove("" + id).apply();
    }
}
