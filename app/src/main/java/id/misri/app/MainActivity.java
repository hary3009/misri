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
    final int UNGU = Color.rgb(109,74,196), UNGU2 = Color.rgb(147,102,230),
              KREM = Color.rgb(251,248,243), ABU = Color.rgb(130,125,140),
              GELAP = Color.rgb(38,32,56);

    int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }

    protected void onCreate(Bundle s){
        super.onCreate(s);
        if(getActionBar()!=null) getActionBar().hide();
        getWindow().setStatusBarColor(KREM);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        p = getSharedPreferences("misri_baru", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(KREM);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20),dp(14),dp(20),dp(20));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.WHITE);
        nav.setPadding(dp(6),dp(6),dp(6),dp(10));
        root.addView(nav);
        setContentView(root);
        gambarNav();
        tampil("Beranda");
    }

    GradientDrawable bulat(int warna,int radius){
        GradientDrawable g=new GradientDrawable();
        g.setColor(warna); g.setCornerRadius(dp(radius)); return g;
    }
    GradientDrawable gradasi(){
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{UNGU,UNGU2});
        g.setCornerRadius(dp(24)); return g;
    }
    TextView teks(String t,int ukuran,int warna,boolean tebal){
        TextView v=new TextView(this);
        v.setText(t); v.setTextSize(ukuran); v.setTextColor(warna);
        if(tebal) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }
    void judul(String t){ TextView v=teks(t,26,GELAP,true); v.setPadding(0,dp(4),0,dp(12)); content.addView(v); }
    void kecil(String t){ TextView v=teks(t,14,ABU,false); v.setPadding(0,dp(8),0,dp(8)); content.addView(v); }
    LinearLayout kartuDi(LinearLayout parent){
        LinearLayout k=new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setBackground(bulat(Color.WHITE,20));
        k.setPadding(dp(16),dp(14),dp(16),dp(14));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,dp(10)); k.setLayoutParams(lp);
        parent.addView(k); return k;
    }
    LinearLayout kartu(){ return kartuDi(content); }
    Button pil(String t,boolean utama,View.OnClickListener a){
        Button b=new Button(this);
        b.setText(t); b.setTextSize(15); b.setAllCaps(false);
        b.setTextColor(utama?Color.WHITE:UNGU);
        b.setBackground(utama?gradasi():bulat(Color.rgb(240,234,252),28));
        b.setOnClickListener(a);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));
        lp.setMargins(0,dp(5),0,dp(5)); b.setLayoutParams(lp);
        content.addView(b); return b;
    }
    EditText input(String hint,String kunci,boolean angka){
        EditText e=new EditText(this);
        e.setHint(hint); e.setText(p.getString(kunci,"")); e.setTextSize(15);
        e.setBackground(bulat(Color.WHITE,16));
        e.setPadding(dp(16),dp(14),dp(16),dp(14));
        if(angka) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(4),0,dp(4)); e.setLayoutParams(lp);
        content.addView(e); return e;
    }
    String rp(int n){ return "Rp"+NumberFormat.getInstance(new Locale("id","ID")).format(n); }
    int angka(EditText e){ try{return Integer.parseInt(e.getText().toString().trim());}catch(Exception x){return 0;} }
    int angkaSimpan(String k){ try{return Integer.parseInt(p.getString(k,"0"));}catch(Exception x){return 0;} }

    TextView ikonBulat(String emoji,int bg){
        TextView v=teks(emoji,18,GELAP,false);
        v.setGravity(Gravity.CENTER);
        v.setBackground(bulat(bg,99));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44)));
        return v;
    }
    String emojiKat(String kat){
        if(kat.contains("Istirahat")) return "🌙";
        if(kat.contains("Pekerjaan")) return "🛵";
        if(kat.contains("Ibadah")) return "🕌";
        if(kat.contains("Keluarga")) return "❤️";
        if(kat.contains("Keuangan")) return "💰";
        if(kat.contains("Peliharaan")) return "🐱";
        if(kat.contains("Perawatan")) return "🔧";
        return "⚡";
    }
    int warnaKat(String kat){
        if(kat.contains("Istirahat")) return Color.rgb(230,222,250);
        if(kat.contains("Pekerjaan")) return Color.rgb(220,242,230);
        if(kat.contains("Ibadah")) return Color.rgb(255,240,214);
        if(kat.contains("Keluarga")) return Color.rgb(255,228,236);
        if(kat.contains("Keuangan")) return Color.rgb(255,243,205);
        if(kat.contains("Peliharaan")) return Color.rgb(255,232,214);
        if(kat.contains("Perawatan")) return Color.rgb(222,238,255);
        return Color.rgb(238,232,250);
    }

    void gambarNav(){
        nav.removeAllViews();
        String[] menu={"Beranda","Kalender","+","Keuangan","Atur"};
        String[] ikon={"⌂","▦","+","◈","⚙"};
        for(int i=0;i<menu.length;i++){
            final String m=menu[i];
            LinearLayout sel=new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setOnClickListener(v->tampil(m.equals("+")?"Tambah":m));
            if(m.equals("+")){
                TextView b=teks("+",26,Color.WHITE,true);
                b.setGravity(Gravity.CENTER);
                b.setBackground(bulat(UNGU,99));
                b.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52)));
                sel.addView(b);
            } else {
                boolean aktif=m.equals(layar);
                TextView a=teks(ikon[i],19,aktif?UNGU:ABU,aktif);
                a.setGravity(Gravity.CENTER); sel.addView(a);
                TextView b=teks(m,11,aktif?UNGU:ABU,aktif);
                b.setGravity(Gravity.CENTER); sel.addView(b);
            }
            nav.addView(sel,new LinearLayout.LayoutParams(0,-2,1));
        }
    }
    void tampil(String m){
        layar=m; content.removeAllViews(); gambarNav();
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
    List<JSONObject> urut(JSONArray a){
        List<JSONObject> l=new ArrayList<>();
        for(int i=0;i<a.length();i++) l.add(a.optJSONObject(i));
        Collections.sort(l,(x,y)->x.optString("jam").compareTo(y.optString("jam")));
        return l;
    }

    void beranda(){
        LinearLayout atas=new LinearLayout(this);
        atas.setOrientation(LinearLayout.HORIZONTAL);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout kiri=new LinearLayout(this);
        kiri.setOrientation(LinearLayout.VERTICAL);
        String nama=p.getString("nama","");
        kiri.addView(teks("Assalamu'alaikum"+(nama.isEmpty()?"":", "+nama),14,ABU,false));
        kiri.addView(teks("Hari ini 👋",26,GELAP,true));
        atas.addView(kiri,new LinearLayout.LayoutParams(0,-2,1));
        TextView avatar=teks(nama.isEmpty()?"M":nama.substring(0,1).toUpperCase(),18,Color.WHITE,true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(bulat(UNGU,99));
        avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(46)));
        atas.addView(avatar);
        content.addView(atas);

        JSONArray a=agenda();
        LinearLayout ungu=new LinearLayout(this);
        ungu.setOrientation(LinearLayout.VERTICAL);
        ungu.setBackground(gradasi());
        ungu.setPadding(dp(20),dp(18),dp(20),dp(18));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(16),0,dp(6)); ungu.setLayoutParams(lp);
        if(a.length()==0){
            ungu.addView(teks("Belum ada agenda hari ini",19,Color.WHITE,true));
            ungu.addView(teks("Yuk atur dulu, mau diingatkan apa?",14,Color.WHITE,false));
        } else {
            JSONObject n=urut(a).get(0);
            ungu.addView(teks("Berikutnya",13,Color.WHITE,false));
            ungu.addView(teks(n.optString("jam"),38,Color.WHITE,true));
            ungu.addView(teks(n.optString("judul"),18,Color.WHITE,true));
            ungu.addView(teks(n.optString("kategori")+" • "+n.optString("hari"),13,Color.WHITE,false));
        }
        content.addView(ungu);

        kecil("Agenda Hari Ini");
        if(a.length()==0) pil("+ Tambah Agenda",true,v->tampil("Tambah"));
        for(JSONObject o:urut(a)) barisAgenda(o);

        kecil("Modul Saya");
        LinearLayout r1=new LinearLayout(this); r1.setOrientation(LinearLayout.HORIZONTAL);
        content.addView(r1);
        modulCard(r1,"🐱","Kucing","Giliran mandi",Color.rgb(255,232,214),v->tampil("ModulKucing"));
        modulCard(r1,"🛵","Motor","Oli & servis",Color.rgb(222,238,255),v->tampil("ModulMotor"));
        LinearLayout r2=new LinearLayout(this); r2.setOrientation(LinearLayout.HORIZONTAL);
        content.addView(r2);
        modulCard(r2,"🤲","Celengan Syukur",rp(p.getInt("celengan",0)),Color.rgb(230,222,250),v->tampil("ModulSyukur"));
        modulCard(r2,"🥫","Stok Pakan","Cek persediaan",Color.rgb(220,242,230),v->tampil("ModulKucing"));
    }
    void modulCard(LinearLayout row,String emoji,String judul,String sub,int bg,View.OnClickListener a){
        LinearLayout k=new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setBackground(bulat(Color.WHITE,20));
        k.setPadding(dp(14),dp(14),dp(14),dp(14));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.setMargins(dp(4),dp(4),dp(4),dp(4)); k.setLayoutParams(lp);
        k.addView(ikonBulat(emoji,bg));
        TextView j=teks(judul,15,GELAP,true); j.setPadding(0,dp(8),0,0); k.addView(j);
        k.addView(teks(sub,12,ABU,false));
        k.setOnClickListener(a);
        row.addView(k);
    }
    void barisAgenda(JSONObject o){
        LinearLayout k=new LinearLayout(this);
        k.setOrientation(LinearLayout.HORIZONTAL);
        k.setGravity(Gravity.CENTER_VERTICAL);
        k.setBackground(bulat(Color.WHITE,18));
        k.setPadding(dp(12),dp(10),dp(12),dp(10));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,dp(8)); k.setLayoutParams(lp);
        k.addView(ikonBulat(emojiKat(o.optString("kategori")),warnaKat(o.optString("kategori"))));
        LinearLayout tengah=new LinearLayout(this);
        tengah.setOrientation(LinearLayout.VERTICAL);
        tengah.setPadding(dp(12),0,0,0);
        tengah.addView(teks(o.optString("judul"),16,GELAP,true));
        tengah.addView(teks(o.optString("kategori")+" • "+o.optString("hari"),12,ABU,false));
        k.addView(tengah,new LinearLayout.LayoutParams(0,-2,1));
        k.addView(teks(o.optString("jam"),15,UNGU,true));
        TextView x=teks("  ×",18,ABU,false);
        x.setOnClickListener(v->{
            JSONArray lama=agenda(), baru=new JSONArray();
            for(int i=0;i<lama.length();i++){
                JSONObject y=lama.optJSONObject(i);
                if(y.optInt("id")!=o.optInt("id")) baru.put(y);
            }
            simpanAgenda(baru); tampil(layar);
        });
        k.addView(x);
        content.addView(k);
    }

    void kalender(){
        judul("Kalender");
        String[] bln={"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"};
        Calendar c=Calendar.getInstance();
        kecil(bln[c.get(Calendar.MONTH)]+" "+c.get(Calendar.YEAR));
        LinearLayout strip=new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        String[] hari={"Sen","Sel","Rab","Kam","Jum","Sab","Min"};
        int hariIni=(c.get(Calendar.DAY_OF_WEEK)+5)%7;
        c.add(Calendar.DAY_OF_MONTH,-hariIni);
        for(int i=0;i<7;i++){
            LinearLayout sel=new LinearLayout(this);
            sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setPadding(0,dp(8),0,dp(8));
            if(i==hariIni) sel.setBackground(bulat(UNGU,16));
            TextView h=teks(hari[i],12,i==hariIni?Color.WHITE:ABU,false);
            h.setGravity(Gravity.CENTER); sel.addView(h);
            TextView t=teks(""+c.get(Calendar.DAY_OF_MONTH),16,i==hariIni?Color.WHITE:GELAP,true);
            t.setGravity(Gravity.CENTER); sel.addView(t);
            strip.addView(sel,new LinearLayout.LayoutParams(0,-2,1));
            c.add(Calendar.DAY_OF_MONTH,1);
        }
        content.addView(strip);
        kecil("Agenda");
        JSONArray a=agenda();
        if(a.length()==0) kecil("Belum ada agenda. Pencet + di bawah buat nambah.");
        for(JSONObject o:urut(a)) barisAgenda(o);
    }

    final String[][] KATEGORI={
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
        LinearLayout ungu=new LinearLayout(this);
        ungu.setOrientation(LinearLayout.HORIZONTAL);
        ungu.setGravity(Gravity.CENTER_VERTICAL);
        ungu.setBackground(gradasi());
        ungu.setPadding(dp(18),dp(16),dp(18),dp(16));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,dp(8)); ungu.setLayoutParams(lp);
        ungu.addView(teks("⚡",24,Color.WHITE,false));
        LinearLayout t=new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL); t.setPadding(dp(12),0,0,0);
        t.addView(teks("Pengingat Dadakan",17,Color.WHITE,true));
        t.addView(teks("Sekali aja, buat yang mendadak",13,Color.WHITE,false));
        ungu.addView(t);
        ungu.setOnClickListener(v->tampil("Form:Dadakan|"));
        content.addView(ungu);

        kecil("Pilih Kategori");
        for(int i=0;i<KATEGORI.length;i+=2){
            LinearLayout row=new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            content.addView(row);
            for(int j=i;j<Math.min(i+2,KATEGORI.length);j++){
                final String kat=KATEGORI[j][0];
                modulCard(row,emojiKat(kat),kat,"",warnaKat(kat),v->tampil("Kat:"+kat));
            }
        }
    }
    void isiKategori(String kat){
        judul(kat);
        for(String[] k:KATEGORI) if(k[0].equals(kat)){
            for(int i=1;i<k.length;i++){
                final String item=k[i];
                pil(item,false,v->tampil("Form:"+kat+"|"+item));
            }
        }
        pil("Lainnya, tulis sendiri",false,v->tampil("Form:"+kat+"|"));
    }
    void form(String data){
        String[] bagian=data.split("\\|",-1);
        String kat=bagian[0], item=bagian.length>1?bagian[1]:"";
        judul("Atur Agenda");
        kecil("Kategori: "+kat);
        EditText nama=input("Nama agenda","",false); nama.setText(item);
        EditText jam=input("Jam, contoh 07:00","",false); jam.setText("07:00");
        kecil("Hari");
        String[] hari={"Sen","Sel","Rab","Kam","Jum","Sab","Min"};
        boolean[] pilih=new boolean[7];
        LinearLayout row=new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        content.addView(row);
        for(int i=0;i<7;i++){
            final int idx=i;
            TextView chip=teks(hari[i],13,ABU,true);
            chip.setGravity(Gravity.CENTER);
            chip.setBackground(bulat(Color.WHITE,99));
            chip.setPadding(0,dp(10),0,dp(10));
            chip.setOnClickListener(v->{
                pilih[idx]=!pilih[idx];
                chip.setBackground(bulat(pilih[idx]?UNGU:Color.WHITE,99));
                chip.setTextColor(pilih[idx]?Color.WHITE:ABU);
            });
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
            lp.setMargins(dp(2),0,dp(2),0); chip.setLayoutParams(lp);
            row.addView(chip);
        }
        CheckBox rutin=new CheckBox(this);
        rutin.setText("Rutin (berulang)"); rutin.setTextSize(16); rutin.setChecked(true);
        rutin.setPadding(0,dp(10),0,0);
        content.addView(rutin);
        pil("Simpan Agenda",true,v->{
            String j=jam.getText().toString().trim();
            if(!j.matches("\\d{1,2}:\\d{2}")){ Toast.makeText(this,"Jamnya contoh 07:00 ya",Toast.LENGTH_SHORT).show(); return; }
            if(j.length()==4) j="0"+j;
            StringBuilder h=new StringBuilder();
            for(int i=0;i<7;i++) if(pilih[i]) h.append(hari[i]).append(" ");
            if(h.length()==0) h.append("Tiap hari");
            int id=(int)(System.currentTimeMillis()%100000)+2000;
            try{
                JSONObject o=new JSONObject();
                o.put("id",id); o.put("judul",nama.getText().toString());
                o.put("jam",j); o.put("kategori",kat);
                o.put("hari",h.toString().trim());
                o.put("jenis",rutin.isChecked()?"Rutin":"Sekali aja");
                JSONArray a=agenda(); a.put(o); simpanAgenda(a);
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
        Uri app=Uri.parse("package:"+getPackageName());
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
        int total=angkaSimpan("masuk")+angkaSimpan("tips");
        int sisa=total-160000;
        kecil("Sisa hari ini");
        TextView besar=teks(rp(sisa),36,sisa<0?Color.RED:GELAP,true);
        content.addView(besar);
        kecil("Masuk "+rp(total)+" dari target aman "+rp(180000));
        FrameLayout bar=new FrameLayout(this);
        bar.setBackground(bulat(Color.rgb(238,232,250),99));
        bar.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(12)));
        View isi=new View(this);
        isi.setBackground(bulat(UNGU,99));
        int persen=Math.max(0,Math.min(100,total*100/180000));
        FrameLayout.LayoutParams fl=new FrameLayout.LayoutParams(dp(3*persen),dp(12));
        isi.setLayoutParams(fl);
        bar.addView(isi);
        content.addView(bar);

        kecil("Beban hari ini");
        String[][] beban={{"⛽","Bensin","30000"},{"🛵","Modal Grab","50000"},
                          {"🍚","Makan & rokok","30000"},{"❤️","Buat istri","50000"}};
        for(String[] b:beban){
            LinearLayout k=new LinearLayout(this);
            k.setOrientation(LinearLayout.HORIZONTAL);
            k.setGravity(Gravity.CENTER_VERTICAL);
            k.setBackground(bulat(Color.WHITE,18));
            k.setPadding(dp(12),dp(10),dp(12),dp(10));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.setMargins(0,0,0,dp(8)); k.setLayoutParams(lp);
            k.addView(ikonBulat(b[0],Color.rgb(240,234,252)));
            TextView nama=teks(b[1],15,GELAP,false);
            nama.setPadding(dp(12),0,0,0);
            k.addView(nama,new LinearLayout.LayoutParams(0,-2,1));
            k.addView(teks("-"+rp(Integer.parseInt(b[2])),15,Color.RED,false));
            content.addView(k);
        }
        kecil("Catat pemasukan");
        EditText masuk=input("Pemasukan order (Rp)","masuk",true);
        EditText tips=input("Tips (Rp)","tips",true);
        pil("Catat Transaksi",true,v->{
            p.edit().putString("masuk",masuk.getText().toString())
                    .putString("tips",tips.getText().toString()).apply();
            tampil("Keuangan");
        });
        kecil("Sisa utang Grab");
        EditText sisaUtang=input("Sisa utang modal Grab (Rp)","sisa_grab",true);
        TextView info=teks("",15,GELAP,false); content.addView(info);
        pil("Hitung perkiraan lunas",false,v->{
            p.edit().putString("sisa_grab",sisaUtang.getText().toString()).apply();
            int hari=(int)Math.ceil(angka(sisaUtang)/50000.0);
            info.setText("Kira-kira "+hari+" hari kerja lagi lunas.");
        });
        pil("🤲 Celengan Syukur: "+rp(p.getInt("celengan",0)),false,v->tampil("ModulSyukur"));
    }
    void modulSyukur(){
        judul("Celengan Syukur");
        kecil("Tanda terima kasih harian, disimpan buat majelis.");
        LinearLayout k=kartu();
        k.addView(teks(rp(p.getInt("celengan",0)),32,UNGU,true));
        pil("Masukkan Rp2.000",true,v->{p.edit().putInt("celengan",p.getInt("celengan",0)+2000).apply(); tampil("ModulSyukur");});
        pil("Masukkan Rp5.000",false,v->{p.edit().putInt("celengan",p.getInt("celengan",0)+5000).apply(); tampil("ModulSyukur");});
        pil("Sudah dibawa ke majelis",false,v->{p.edit().putInt("celengan",0).apply(); tampil("ModulSyukur");});
    }
    String namaKucing(int i){ return p.getString("kucing_"+i,"Kucing "+(i+1)); }
    void modulKucing(){
        judul("Kucing");
        int jumlah=p.getInt("jumlah_kucing",10);
        int g=p.getInt("giliran",0)%jumlah;
        LinearLayout k=kartu();
        k.addView(teks("Giliran mandi berikutnya",13,ABU,false));
        k.addView(teks("🐱 "+namaKucing(g),24,GELAP,true));
        pil("Sudah mandi hari ini",true,v->{p.edit().putInt("giliran",(g+1)%jumlah).apply(); tampil("ModulKucing");});
        for(int n=8;n<=10;n++){
            final int nn=n;
            pil("Jumlah kucing: "+n,false,v->{p.edit().putInt("jumlah_kucing",nn).apply(); tampil("ModulKucing");});
        }
        kecil("Nama kucing");
        EditText[] nama=new EditText[jumlah];
        for(int i=0;i<jumlah;i++){ nama[i]=input("Nama kucing "+(i+1),"",false); nama[i].setText(namaKucing(i)); }
        pil("Simpan nama",false,v->{
            SharedPreferences.Editor e=p.edit();
            for(int i=0;i<jumlah;i++) e.putString("kucing_"+i,nama[i].getText().toString());
            e.apply(); Toast.makeText(this,"Nama tersimpan",Toast.LENGTH_SHORT).show();
        });
    }
    void modulMotor(){
        judul("Motor");
        String[] item={"Ganti oli terakhir","Servis terakhir","Pajak/STNK jatuh tempo","SIM habis"};
        for(String it:item){
            kecil(it);
            EditText e=input("Contoh: 12 Jan 2027","motor_"+it,false);
            pil("Simpan "+it,false,v->{
                p.edit().putString("motor_"+it,e.getText().toString()).apply();
                Toast.makeText(this,"Tersimpan",Toast.LENGTH_SHORT).show();
            });
        }
    }
    void atur(){
        judul("Atur");
        kecil("Nama panggilan kamu di Misri");
        EditText nama=input("Nama panggilan","nama",false);
        pil("Simpan nama",true,v->{
            p.edit().putString("nama",nama.getText().toString()).apply();
            Toast.makeText(this,"Tersimpan",Toast.LENGTH_SHORT).show();
        });
        pil("Atur suara Misri",false,v->startActivity(new Intent(this,SuaraActivity.class)));
        pil("Izinkan alarm & bubble",false,v->izin());
        kecil("Misri 0.6 — Sederhana, tapi berguna.");
    }
}
