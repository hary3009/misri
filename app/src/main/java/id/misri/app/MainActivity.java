package id.misri.app;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.NumberFormat;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout content, nav;
    SharedPreferences p;
    String layar = "Beranda";
    final int UNGU = Color.rgb(108,74,182), KREM = Color.rgb(250,247,242),
              ABU = Color.rgb(120,120,130), GELAP = Color.rgb(35,30,50);

    protected void onCreate(Bundle s){
        super.onCreate(s);
        p = getSharedPreferences("misri_baru", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(KREM);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(44,44,44,44);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.WHITE);
        nav.setPadding(10,14,10,20);
        root.addView(nav);
        setContentView(root);
        gambarNav();
        tampil("Beranda");
    }

    GradientDrawable bulat(int warna, int radius){
        GradientDrawable g = new GradientDrawable();
        g.setColor(warna); g.setCornerRadius(radius); return g;
    }
    TextView teks(String t,int ukuran,int warna,boolean tebal){
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(ukuran); v.setTextColor(warna);
        if(tebal) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }
    void judul(String t){ TextView v=teks(t,30,GELAP,true); v.setPadding(0,10,0,18); content.addView(v); }
    void kecil(String t){ TextView v=teks(t,15,ABU,false); v.setPadding(0,4,0,10); content.addView(v); }
    LinearLayout kartu(){
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setBackground(bulat(Color.WHITE,36));
        k.setPadding(36,30,36,30);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,24); k.setLayoutParams(lp);
        content.addView(k); return k;
    }
    Button pil(String t, boolean utama, View.OnClickListener a){
        Button b = new Button(this);
        b.setText(t); b.setTextSize(16); b.setAllCaps(false);
        b.setTextColor(utama?Color.WHITE:UNGU);
        b.setBackground(bulat(utama?UNGU:Color.rgb(238,232,250),60));
        b.setOnClickListener(a);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,10,0,10); b.setLayoutParams(lp);
        content.addView(b); return b;
    }
    EditText input(String hint,String kunci,boolean angka){
        EditText e = new EditText(this);
        e.setHint(hint); e.setText(p.getString(kunci,""));
        e.setBackground(bulat(Color.WHITE,28)); e.setPadding(32,26,32,26);
        if(angka) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,8,0,8); e.setLayoutParams(lp);
        content.addView(e); return e;
    }
    String rp(int n){ return "Rp"+NumberFormat.getInstance(new Locale("id","ID")).format(n); }
    int angka(EditText e){ try{return Integer.parseInt(e.getText().toString().trim());}catch(Exception x){return 0;} }

    void gambarNav(){
        nav.removeAllViews();
        String[] menu = {"Beranda","Kalender","+","Keuangan","Atur"};
        String[] ikon = {"⌂","▦","+","◈","⚙"};
        for(int i=0;i<menu.length;i++){
            final String m = menu[i];
            TextView b = teks(ikon[i]+"\n"+(m.equals("+")?"":m), m.equals("+")?30:13,
                              m.equals(layar)?UNGU:ABU, m.equals(layar));
            b.setGravity(Gravity.CENTER);
            if(m.equals("+")){ b.setTextColor(Color.WHITE); b.setBackground(bulat(UNGU,80)); }
            b.setOnClickListener(v -> tampil(m.equals("+")?"Tambah":m));
            nav.addView(b, new LinearLayout.LayoutParams(0,-2,1));
        }
    }
    void tampil(String m){
        layar = m; content.removeAllViews(); gambarNav();
        if(m.equals("Beranda")) beranda();
        else if(m.equals("Kalender")) kalender();
        else if(m.equals("Tambah")) tambah();
        else if(m.equals("Keuangan")) keuangan();
        else if(m.equals("Atur")) atur();
        else if(m.startsWith("Kat:")) isiKategori(m.substring(4));
        else if(m.startsWith("Form:")) form(m.substring(5));
        else if(m.equals("ModulKucing")) modulKucing();
        else if(m.equals("ModulMotor")) modulMotor();
        else if(m.equals("ModulSyukur")) modulSyukur();
    }

    JSONArray agenda(){
        try{ return new JSONArray(p.getString("agenda","[]")); }
        catch(Exception e){ return new JSONArray(); }
    }
    void simpanAgenda(JSONArray a){ p.edit().putString("agenda",a.toString()).apply(); }

    void beranda(){
        String nama = p.getString("nama","");
        kecil("Assalamu'alaikum"+(nama.isEmpty()?"":", "+nama));
        judul("Hari ini");
        JSONArray a = agenda();
        if(a.length()==0){
            LinearLayout k = kartu();
            k.addView(teks("Belum ada agenda hari ini",20,GELAP,true));
            k.addView(teks("Yuk atur dulu, mau diingatkan apa?",15,ABU,false));
            pil("+ Tambah Agenda", true, v->tampil("Tambah"));
        } else {
            List<JSONObject> list = urut(a);
            JSONObject next = list.get(0);
            LinearLayout k = new LinearLayout(this);
            k.setOrientation(LinearLayout.VERTICAL);
            k.setBackground(bulat(UNGU,44)); k.setPadding(40,36,40,36);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
            lp.setMargins(0,0,0,28); k.setLayoutParams(lp);
            k.addView(teks("Berikutnya",14,Color.WHITE,false));
            k.addView(teks(next.optString("jam"),38,Color.WHITE,true));
            k.addView(teks(next.optString("judul"),20,Color.WHITE,true));
            content.addView(k);
            kecil("Agenda Hari Ini");
            for(JSONObject o: list) barisAgenda(o);
            pil("+ Tambah Agenda", false, v->tampil("Tambah"));
        }
        kecil("Modul Saya");
        pil("Kucing", false, v->tampil("ModulKucing"));
        pil("Motor", false, v->tampil("ModulMotor"));
        pil("Celengan Syukur", false, v->tampil("ModulSyukur"));
    }
    List<JSONObject> urut(JSONArray a){
        List<JSONObject> l = new ArrayList<>();
        for(int i=0;i<a.length();i++) l.add(a.optJSONObject(i));
        Collections.sort(l,(x,y)->x.optString("jam").compareTo(y.optString("jam")));
        return l;
    }
    void barisAgenda(JSONObject o){
        LinearLayout k = kartu();
        k.addView(teks(o.optString("jam")+"  "+o.optString("judul"),18,GELAP,true));
        k.addView(teks(o.optString("kategori")+"  •  "+o.optString("hari")+"  •  "+o.optString("jenis"),14,ABU,false));
        Button hapus = new Button(this);
        hapus.setText("Hapus"); hapus.setAllCaps(false); hapus.setTextColor(Color.RED);
        hapus.setBackgroundColor(Color.TRANSPARENT);
        hapus.setOnClickListener(v->{
            JSONArray a = agenda(); JSONArray baru = new JSONArray();
            for(int i=0;i<a.length();i++){
                JSONObject x = a.optJSONObject(i);
                if(x.optInt("id")!=o.optInt("id")) baru.put(x);
            }
            simpanAgenda(baru); tampil(layar);
        });
        k.addView(hapus);
    }
    void kalender(){
        judul("Kalender");
        JSONArray a = agenda();
        if(a.length()==0) kecil("Belum ada agenda. Pencet + di bawah buat nambah.");
        for(JSONObject o: urut(a)) barisAgenda(o);
    }

    final String[][] KATEGORI = {
        {"Istirahat","Tidur","Bangun","Berhenti scroll"},
        {"Pekerjaan","Siap narik","Istirahat di tengah narik","Selesai narik"},
        {"Ibadah & Kegiatan","Pengajian","Celengan Syukur","Zikir"},
        {"Acara Keluarga","Jemput istri","Acara keluarga"},
        {"Keuangan","Setoran istri","Target harian","Sisa utang Grab"},
        {"Peliharaan","Mandi kucing","Stok pakan"},
        {"Perawatan & Servis","Ganti oli","Servis motor","Pajak/STNK"}
    };
    void tambah(){
        judul("Tambah Agenda");
        kecil("Apa yang ingin kamu ingatkan?");
        pil("Pengingat Dadakan", true, v->tampil("Form:Dadakan|"));
        kecil("Pilih Kategori");
        for(String[] k: KATEGORI) pil(k[0], false, v->tampil("Kat:"+k[0]));
    }
    void isiKategori(String kat){
        judul(kat);
        for(String[] k: KATEGORI) if(k[0].equals(kat)){
            for(int i=1;i<k.length;i++){
                final String item = k[i];
                pil(item, false, v->tampil("Form:"+kat+"|"+item));
            }
        }
        pil("Lainnya, tulis sendiri", false, v->tampil("Form:"+kat+"|"));
    }
    void form(String data){
        String[] bagian = data.split("\\|",-1);
        String kat = bagian[0], item = bagian.length>1?bagian[1]:"";
        judul("Atur Agenda");
        kecil("Kategori: "+kat);
        EditText nama = input("Nama agenda","",false); nama.setText(item);
        EditText jam = input("Jam, contoh 07:00","",false); jam.setText("07:00");
        kecil("Hari");
        String[] hari = {"Sen","Sel","Rab","Kam","Jum","Sab","Min"};
        CheckBox[] cek = new CheckBox[hari.length];
        for(int i=0;i<hari.length;i++){
            cek[i] = new CheckBox(this); cek[i].setText(hari[i]); cek[i].setTextSize(17);
            content.addView(cek[i]);
        }
        CheckBox rutin = new CheckBox(this);
        rutin.setText("Rutin (berulang)"); rutin.setTextSize(17); rutin.setChecked(true);
        content.addView(rutin);
        pil("Simpan & Pasang Alarm", true, v->{
            String j = jam.getText().toString().trim();
            if(!j.matches("\\d{1,2}:\\d{2}")){ Toast.makeText(this,"Jamnya contoh 07:00 ya",Toast.LENGTH_SHORT).show(); return; }
            if(j.length()==4) j = "0"+j;
            StringBuilder h = new StringBuilder();
            for(int i=0;i<hari.length;i++) if(cek[i].isChecked()) h.append(hari[i]).append(" ");
            if(h.length()==0) h.append("Tiap hari");
            int id = (int)(System.currentTimeMillis()%100000)+2000;
            try{
                JSONObject o = new JSONObject();
                o.put("id",id); o.put("judul",nama.getText().toString());
                o.put("jam",j); o.put("kategori",kat);
                o.put("hari",h.toString().trim());
                o.put("jenis",rutin.isChecked()?"Rutin":"Sekali aja");
                JSONArray a = agenda(); a.put(o); simpanAgenda(a);
            }catch(Exception e){}
            pasangAlarm(id,j,nama.getText().toString());
            Toast.makeText(this,"Tersimpan, alarm terpasang "+j,Toast.LENGTH_LONG).show();
            tampil("Beranda");
        });
    }
    boolean izin(){
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},1); return false;
        }
        Uri app = Uri.parse("package:"+getPackageName());
        if(!Settings.canDrawOverlays(this)){ startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,app)); return false; }
        if(Build.VERSION.SDK_INT>=31 && !getSystemService(AlarmManager.class).canScheduleExactAlarms()){
            startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,app)); return false;
        }
        return true;
    }
    void pasangAlarm(int id,String jam,String teksAgenda){
        if(!izin()) return;
        Jadwal.data(this).edit().putString(""+id,jam+"|1|"+teksAgenda).apply();
        Jadwal.schedule(this,id);
    }

    void keuangan(){
        judul("Keuangan");
        kecil("Target bertahan Rp160.000, aman Rp180.000");
        EditText masuk = input("Pemasukan order (Rp)","masuk",true);
        EditText tips = input("Tips (Rp)","tips",true);
        TextView hasil = teks("",17,GELAP,false); content.addView(hasil);
        pil("Hitung", true, v->{
            p.edit().putString("masuk",masuk.getText().toString())
                    .putString("tips",tips.getText().toString()).apply();
            int total = angka(masuk)+angka(tips), selisih = total-160000;
            String status = total<160000?"Minus":total<180000?"Bertahan":total<200000?"Aman":"Longgar";
            hasil.setText("Total masuk: "+rp(total)+"\nStatus: "+status+"\nSelisih dari beban: "+rp(selisih));
        });
        kecil("Sisa utang Grab");
        EditText sisa = input("Sisa utang modal Grab (Rp)","sisa_grab",true);
        TextView info = teks("",16,GELAP,false); content.addView(info);
        pil("Hitung perkiraan lunas", false, v->{
            p.edit().putString("sisa_grab",sisa.getText().toString()).apply();
            int hari = (int)Math.ceil(angka(sisa)/50000.0);
            info.setText("Kira-kira "+hari+" hari kerja lagi lunas.");
        });
        pil("Celengan Syukur: "+rp(p.getInt("celengan",0)), false, v->tampil("ModulSyukur"));
    }
    void modulSyukur(){
        judul("Celengan Syukur");
        kecil("Tanda terima kasih harian, disimpan buat majelis.");
        LinearLayout k = kartu();
        k.addView(teks(rp(p.getInt("celengan",0)),32,UNGU,true));
        pil("Masukkan Rp2.000", true, v->{p.edit().putInt("celengan",p.getInt("celengan",0)+2000).apply(); tampil("ModulSyukur");});
        pil("Masukkan Rp5.000", false, v->{p.edit().putInt("celengan",p.getInt("celengan",0)+5000).apply(); tampil("ModulSyukur");});
        pil("Sudah dibawa ke majelis", false, v->{p.edit().putInt("celengan",0).apply(); tampil("ModulSyukur");});
    }
    String namaKucing(int i){ return p.getString("kucing_"+i,"Kucing "+(i+1)); }
    void modulKucing(){
        judul("Kucing");
        int jumlah = p.getInt("jumlah_kucing",10);
        int g = p.getInt("giliran",0)%jumlah;
        LinearLayout k = kartu();
        k.addView(teks("Giliran mandi berikutnya",14,ABU,false));
        k.addView(teks(namaKucing(g),26,GELAP,true));
        pil("Sudah mandi hari ini", true, v->{p.edit().putInt("giliran",(g+1)%jumlah).apply(); tampil("ModulKucing");});
        for(int n=8;n<=10;n++){
            final int nn=n;
            pil("Jumlah kucing: "+n, false, v->{p.edit().putInt("jumlah_kucing",nn).apply(); tampil("ModulKucing");});
        }
        kecil("Nama kucing");
        EditText[] nama = new EditText[jumlah];
        for(int i=0;i<jumlah;i++){ nama[i]=input("Nama kucing "+(i+1),"",false); nama[i].setText(namaKucing(i)); }
        pil("Simpan nama", false, v->{
            SharedPreferences.Editor e=p.edit();
            for(int i=0;i<jumlah;i++) e.putString("kucing_"+i,nama[i].getText().toString());
            e.apply(); Toast.makeText(this,"Nama tersimpan",Toast.LENGTH_SHORT).show();
        });
    }
    void modulMotor(){
        judul("Motor");
        String[] item = {"Ganti oli terakhir","Servis terakhir","Pajak/STNK jatuh tempo","SIM habis"};
        for(String it: item){
            kecil(it);
            EditText e = input("Contoh: 12 Jan 2027","motor_"+it,false);
            pil("Simpan "+it, false, v->{
                p.edit().putString("motor_"+it,e.getText().toString()).apply();
                Toast.makeText(this,"Tersimpan",Toast.LENGTH_SHORT).show();
            });
        }
    }
    void atur(){
        judul("Atur");
        kecil("Nama panggilan kamu di Misri");
        EditText nama = input("Nama panggilan","nama",false);
        pil("Simpan nama", true, v->{
            p.edit().putString("nama",nama.getText().toString()).apply();
            Toast.makeText(this,"Tersimpan",Toast.LENGTH_SHORT).show();
        });
        pil("Atur suara Misri", false, v->startActivity(new Intent(this,SuaraActivity.class)));
        pil("Izinkan alarm & bubble", false, v->izin());
        kecil("Misri 0.5 — Sederhana, tapi berguna.");
    }
}
