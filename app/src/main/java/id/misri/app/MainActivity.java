package id.misri.app;

import android.app.*;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private EditText name;
    private CheckBox daily;
    private Button quiet;
    private LinearLayout list;
    private CheckBox important, secret;
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        name = new EditText(this);
        name.setHint("Ingetin apa?");
        root.addView(name);
        daily = new CheckBox(this);
        daily.setText("Ulangi tiap hari");
        daily.setChecked(true);
        root.addView(daily);
        important = new CheckBox(this);
        important.setText("Penting (nyalain layar)");
        root.addView(important);
        secret = new CheckBox(this);
        secret.setText("Pribadi (jangan dibacain)");
        root.addView(secret);
        button(root, "Pilih jam & simpan", v -> pick());
        for (String t : new String[]{"Makan", "Tidur", "Salat", "Kasih makan kucing"}) {
            button(root, "+ " + t, v -> {
                name.setText(t);
                name.setSelection(name.getText().length());
                name.requestFocus();
                pick();
            });
        }
        quiet = button(root, "", v -> new AlertDialog.Builder(this)
                .setMessage("Jam tenang")
                .setPositiveButton("Atur", (d, w) -> setQuiet())
                .setNegativeButton("Matikan", (d, w) -> {
                    Jadwal.atur(this).edit().clear().apply();
                    refresh();
                })
                .show());
                SharedPreferences marks = getSharedPreferences("tanda", MODE_PRIVATE);
        Button sound = button(root, marks.getBoolean("bisu", false)
                ? "Suara: mati" : "Suara: nyala", v -> { });
        sound.setOnClickListener(v -> {
            boolean mute = !marks.getBoolean("bisu", false);
            marks.edit().putBoolean("bisu", mute).apply();
            sound.setText(mute ? "Suara: mati" : "Suara: nyala");
        });
                button(root, "Atur suara",
                v -> startActivity(new Intent(this, SuaraActivity.class)));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private Button button(LinearLayout parent, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(action);
        parent.addView(b);
        return b;
    }

    private void pick() {
        String text = name.getText().toString().trim();
        if (text.isEmpty()) {
            name.setError("Isi dulu");
            return;
        }
        if (!allowed()) return;
        new TimePickerDialog(this, (p, h, m) -> {
            int id = (int) (System.currentTimeMillis() / 1000);
            Jadwal.data(this).edit().putString("" + id,
                    String.format("%02d:%02d|%s|%s", h, m,
                            daily.isChecked() ? "1" : "0", text)).apply();
                        getSharedPreferences("tanda", MODE_PRIVATE).edit().putInt("" + id,
                    (important.isChecked() ? 1 : 0) | (secret.isChecked() ? 2 : 0))
                    .apply();
            Jadwal.schedule(this, id);
            name.setText("");
            refresh();
        }, 12, 0, true).show();
    }

    private void setQuiet() {
        Toast.makeText(this, "Pilih jam MULAI", Toast.LENGTH_SHORT).show();
        new TimePickerDialog(this, (p, h, m) -> {
            Toast.makeText(this, "Pilih jam SELESAI", Toast.LENGTH_SHORT).show();
            new TimePickerDialog(this, (p2, h2, m2) -> {
                Jadwal.atur(this).edit()
                        .putInt("mulai", h * 60 + m)
                        .putInt("akhir", h2 * 60 + m2)
                        .apply();
                refresh();
            }, 5, 0, true).show();
        }, 22, 0, true).show();
    }

    private boolean allowed() {
        Uri app = Uri.parse("package:" + getPackageName());
        if (!Settings.canDrawOverlays(this)) {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, app));
            return false;
        }
        if (Build.VERSION.SDK_INT >= 31
                && !getSystemService(AlarmManager.class).canScheduleExactAlarms()) {
            startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, app));
            return false;
        }
        return true;
    }

    private String clock(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    private void refresh() {
        int s = Jadwal.atur(this).getInt("mulai", -1);
        int e = Jadwal.atur(this).getInt("akhir", -1);
        quiet.setText(s < 0 ? "Jam tenang: mati"
                : "Jam tenang: " + clock(s) + " - " + clock(e));
        list.removeAllViews();
        List<Map.Entry<String, ?>> items =
                new ArrayList<>(Jadwal.data(this).getAll().entrySet());
        items.sort((a, b) -> a.getValue().toString().compareTo(b.getValue().toString()));
        for (Map.Entry<String, ?> item : items) {
            String[] part = item.getValue().toString().split("\\|", 3);
            TextView row = new TextView(this);
            row.setTextSize(18);
            row.setPadding(0, 24, 0, 24);
            row.setText(part[0] + "  " + part[2]
                    + (part[1].equals("1") ? "  (tiap hari)" : ""));
            row.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setMessage("Hapus jadwal ini?")
                    .setPositiveButton("Hapus", (d, w) -> {
                        Jadwal.remove(this, Integer.parseInt(item.getKey()));
                        refresh();
                    })
                    .setNegativeButton("Batal", null)
                    .show());
            list.addView(row);
        }
    }
}
