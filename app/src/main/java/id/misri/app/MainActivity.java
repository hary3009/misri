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
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout content, nav;
    SharedPreferences p;
    String layar="Beranda";
    List<String> riwayat=new ArrayList<>();
    boolean dariBack=false;
    final int UNGU=Color.rgb(109,74,196), UNGU2=Color.rgb(147,102,230),
              KREM=Color.rgb(251,248,243), ABU=Color.rgb(130,125,140),
              GELAP=Color.rgb(38,32,56);
    final String[] SEMUA_MODUL={"Istirahat","Pekerjaan","Ibadah & Kegiatan","Keluarga","Keuangan","Peliharaan","Perawatan & Servis"};

    int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }
    protected void onCreate(Bundle s){
        super.onCreate(s);
        if(getActionBar()!=null) getActionBar().hide();
        getWindow().setStatusBarColor(KREM);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        p=getSharedPreferences("misri_baru",MODE_PRIVATE);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(KREM);
        ScrollView scroll=new ScrollView(this);
        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20),dp(14),dp(20),dp(20));
        scroll.addView(content);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.WHITE); nav.setPadding(dp(6),dp(6),dp(6),dp(10));
        root.addView(nav); setContentView(root);
        gambarNav();
        tampil(p.getString("modul","").isEmpty()?"PilihModul":"Beranda");
    }
    public void onBackPressed(){
        if(riwayat.size()>1){
            riwayat.remove(riwayat.size()-1);
            dariBack=true; tampil(riwayat.get(riwayat.size()-1));
        } else super.onBackPressed();
    }
    GradientDrawable bulat(int w,int r){ GradientDrawable g=new GradientDrawable(); g.setColor(w); g.setCornerRadius(dp(r)); return g; }
    GradientDrawable gradasi(){ GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{UNGU,UNGU2}); g.setCornerRadius(dp(24)); return g; }
    TextView teks(String t,int u,int w,boolean b){ TextView v=new TextView(this); v.setText(t); v.setTextSize(u); v.setTextColor(w); if(b)v.setTypeface(Typeface.DEFAULT_BOLD); return v; }
    void kepala(String t,boolean back){
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        if(back){
            TextView panah=teks("←",24,GELAP,true);
            panah.setGravity(Gravity.CENTER); panah.setBackground(bulat(Color.WHITE,99));
            panah.setLayoutParams(new LinearLayout.LayoutParams(dp(42),dp(42)));
            panah.setOnClickListener(v->onBackPressed()); row.addView(panah);
            TextView sp=teks("  ",16,GELAP,false); row.addView(sp);
        }
        row.addView(teks(t,25,GELAP,true));
        row.setPadding(0,dp(2),0,dp(12)); content.addView(row);
    }
    void kecil(String t){ TextView v=teks(t,14,ABU,false); v.setPadding(0,dp(10),0,dp(8)); content.addView(v); }
    LinearLayout kartu(){
        LinearLayout k=new LinearLayout(this); k.setOrientation(LinearLayout.VERTICAL);
        k.setBackground(bulat(Color.WHITE,20)); k.setPadding(dp(16),dp(14),dp(16),dp(14));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,dp(10)); k.setLayoutParams(lp); content.addView(k); return k;
    }
    Button pil(String t,boolean utama,View.OnClickListener a){
        Button b=new Button(this); b.setText(t); b.setTextSize(15); b.setAllCaps(false);
        b.setTextColor(utama?Color.WHITE:UNGU);
        b.setBackground(utama?gradasi():bulat(Color.rgb(240,234,252),28));
        b.setOnClickListener(a);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));
        lp.setMargins(0,dp(5),0,dp(5)); b.setLayoutParams(lp); content.addView(b); return b;
    }
    EditText input(String hint,String kunci,boolean angka){
        EditText e=new EditText(this); e.setHint(hint); e.setText(p.getString(kunci,"")); e.setTextSize(15);
        e.setBackground(bulat(Color.WHITE,16)); e.setPadding(dp(16),dp(14),dp(16),dp(14));
        if(angka)e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(4),0,dp(4)); e.setLayoutParams(lp); content.addView(e); return e;
    }
    String rp(int n){ return "Rp"+NumberFormat.getInstance(new Locale("id","ID")).format(n); }
    int angka(EditText e){ try{return Integer.parseInt(e.getText().toString().trim());}catch(Exception x){return 0;} }
    TextView ikonBulat(String e,int bg){
        TextView v=teks(e,18,GELAP,false); v.setGravity(Gravity.CENTER);
        v.setBackground(bulat(bg,99)); v.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44))); return v;
    }
    String emojiKat(String k){
        if(k.contains("Istirahat"))return "🌙"; if(k.contains("Pekerjaan"))return "💼";
        if(k.contains("Ibadah"))return "🕌"; if(k.contains("Keluarga"))return "❤️";
        if(k.contains("Keuangan"))return "💰"; if(k.contains("Peliharaan"))return "🐾";
        if(k.contains("Perawatan"))return "🔧"; return "⚡";
    }
    int warnaKat(String k){
        if(k.contains("Istirahat"))return Color.rgb(230,222,250);
        if(k.contains("Pekerjaan"))return Color.rgb(220,242,230);
        if(k.contains("Ibadah"))return Color.rgb(255,240,214);
        if(k.contains("Keluarga"))return Color.rgb(255,228,236);
        if(k.contains("Keuangan"))return Color.rgb(255,243,205);
        if(k.contains("Peliharaan"))return Color.rgb(255,232,214);
        if(k.contains("Perawatan"))return Color.rgb(222,238,255);
        return Color.rgb(238,232,250);
    }
    void gambarNav(){
        nav.removeAllViews();
        String[] menu={"Beranda","Kalender","+","Keuangan","Atur"};
        String[] ikon={"⌂","▦","+","◈","⚙"};
        for(int i=0;i<menu.length;i++){
            final String m=menu[i];
            LinearLayout sel=new LinearLayout(this); sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER);
            sel.setOnClickListener(v->{ riwayat.clear(); tampil(m.equals("+")?"Tambah":m); });
            if(m.equals("+")){
                TextView b=teks("+",26,Color.WHITE,true); b.setGravity(Gravity.CENTER);
                b.setBackground(bulat(UNGU,99));
                b.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52))); sel.addView(b);
            } else {
                boolean aktif=m.equals(layar);
                TextView a=teks(ikon[i],19,aktif?UNGU:ABU,aktif); a.setGravity(Gravity.CENTER); sel.addView(a);
                TextView b=teks(m,11,aktif?UNGU:ABU,aktif); b.setGravity(Gravity.CENTER); sel.addView(b);
            }
            nav.addView(sel,new LinearLayout.LayoutParams(0,-2,1));
        }
    }
    void tampil(String m){
        layar=m;
        if(!dariBack) riwayat.add(m); dariBack=false;
        content.removeAllViews(); gambarNav();
        if(m.equals("PilihModul")) pilihModul();
        else if(m.equals("Beranda")) beranda();
        else if(m.equals("Kalender")) kalender();
        else if(m.equals("Tambah")) tambah();
        else if(m.equals("Keuangan")) keuangan();
        else if(m.equals("Atur")) atur();
        else if(m.startsWith("Kat:")) isiKategori(m.substring(4));
        else if(m.startsWith("Form:")) form(m.substring(5));
        else if(m.equals("AturKeuangan")) aturKeuangan();
    }
    JSONArray agenda(){ try{return new JSONArray(p.getString("agenda","[]"));}catch(Exception e){return new JSONArray();} }
    void simpanAgenda(JSONArray a){ p.edit().putString("agenda",a.toString()).apply(); }
    List<JSONObject> urut(JSONArray a){
        List<JSONObject> l=new ArrayList<>();
        for(int i=0;i<a.length();i++)l.add(a.optJSONObject(i));
        Collections.sort(l,(x,y)->x.optString("jam").compareTo(y.optString("jam"))); return l;
    }
    String hariIni(){
        String[] h={"Min","Sen","Sel","Rab","Kam","Jum","Sab"};
        return h[Calendar.getInstance().get(Calendar.DAY_OF_WEEK)-1];
    }
    boolean agendaHariIni(JSONObject o){
        String h=o.optString("hari");
        return h.contains("Tiap hari")||h.contains(hariIni());
    }
    List<String> modulSaya(){
        List<String> l=new ArrayList<>();
        for(String s:p.getString("modul","").split("\\|")) if(!s.isEmpty())l.add(s);
        return l;
    }
    void pilihModul(){
        kepala("Halo, selamat datang!",false);
        kecil("Pilih modul kategori yang kamu butuhkan. Bisa diubah lagi nanti di menu Atur.");
        boolean[] pilih=new boolean[SEMUA_MODUL.length];
        List<String> lama=modulSaya();
        for(int i=0;i<SEMUA_MODUL.length;i++){
            final int idx=i; pilih[i]=lama.contains(SEMUA_MODUL[i]);
            LinearLayout k=new LinearLayout(this); k.setOrientation(LinearLayout.HORIZONTAL);
            k.setGravity(Gravity.CENTER_VERTICAL);
            k.setBackground(bulat(pilih[i]?Color.rgb(240,234,252):Color.WHITE,18));
            k.setPadding(dp(12),dp(10),dp(12),dp(10));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.setMargins(0,0,0,dp(8)); k.setLayoutParams(lp);
            k.addView(ikonBulat(emojiKat(SEMUA_MODUL[i]),warnaKat(SEMUA_MODUL[i])));
            TextView nama=teks(SEMUA_MODUL[i],16,GELAP,true); nama.setPadding(dp(12),0,0,0);
            k.addView(nama,new LinearLayout.LayoutParams(0,-2,1));
            TextView cek=teks(pilih[i]?"☑":"☐",22,UNGU,false); k.addView(cek);
            k.setOnClickListener(v->{
                pilih[idx]=!pilih[idx];
                cek.setText(pilih[idx]?"☑":"☐");
                k.setBackground(bulat(pilih[idx]?Color.rgb(240,234,252):Color.WHITE,18));
            });
            content.addView(k);
        }
        pil("Lanjut →",true,v->{
            StringBuilder sb=new StringBuilder();
            for(int i=0;i<SEMUA_MODUL.length;i++) if(pilih[i])sb.append(SEMUA_MODUL[i]).append("|");
            if(sb.length()==0){ Toast.makeText(this,"Pilih minimal 1 modul ya",Toast.LENGTH_SHORT).show(); return; }
            p.edit().putString("modul",sb.toString()).apply();
            riwayat.clear(); tampil("Beranda");
        });
    }
    void beranda(){
        LinearLayout atas=new LinearLayout(this); atas.setOrientation(LinearLayout.HORIZONTAL);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout kiri=new LinearLayout(this); kiri.setOrientation(LinearLayout.VERTICAL);
        String nama=p.getString("nama","");
        kiri.addView(teks("Assalamu'alaikum"+(nama.isEmpty()?"":", "+nama),14,ABU,false));
        kiri.addView(teks("Hari ini 👋",26,GELAP,true));
        atas.addView(kiri,new LinearLayout.LayoutParams(0,-2,1));
        TextView avatar=teks(nama.isEmpty()?"M":nama.substring(0,1).toUpperCase(),18,Color.WHITE,true);
        avatar.setGravity(Gravity.CENTER); avatar.setBackground(bulat(UNGU,99));
        avatar.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(46))); atas.addView(avatar);
        content.addView(atas);

        List<JSONObject> hariIni=new ArrayList<>();
        for(JSONObject o:urut(agenda())) if(agendaHariIni(o))hariIni.add(o);
        LinearLayout ungu=new LinearLayout(this); ungu.setOrientation(LinearLayout.VERTICAL);
        ungu.setBackground(gradasi()); ungu.setPadding(dp(20),dp(18),dp(20),dp(18));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(16),0,dp(6)); ungu.setLayoutParams(lp);
        if(hariIni.isEmpty()){
            ungu.addView(teks("Belum ada agenda hari ini",19,Color.WHITE,true));
            ungu.addView(teks("Yuk atur dulu, mau diingatkan apa?",14,Color.WHITE,false));
        } else {
            JSONObject n=hariIni.get(0);
            ungu.addView(teks("Berikutnya",13,Color.WHITE,false));
            ungu.addView(teks(n.optString("jam"),38,Color.WHITE,true));
            ungu.addView(teks(n.optString("judul"),18,Color.WHITE,true));
            ungu.addView(teks(n.optString("kategori")+" • "+n.optString("tingkat","Penting"),13,Color.WHITE,false));
        }
        content.addView(ungu);
        kecil("Agenda Hari Ini");
        if(hariIni.isEmpty()) pil("+ Tambah Agenda",true,v->tampil("Tambah"));
        for(JSONObject o:hariIni) barisAgenda(o,true);
        kecil("Modul Saya");
        List<String> modul=modulSaya();
        for(int i=0;i<modul.size();i+=2){
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            content.addView(row);
            for(int j=i;j<Math.min(i+2,modul.size());j++){
                final String kat=modul.get(j);
                int jumlah=0;
                for(JSONObject o:urut(agenda())) if(o.optString("kategori").equals(kat)&&agendaHariIni(o))jumlah++;
                modulCard(row,emojiKat(kat),kat,jumlah+" agenda hari ini",warnaKat(kat),
                    v->{ if(kat.equals("Keuangan"))tampil("Keuangan"); else tampil("Kat:"+kat); });
            }
        }
    }
    void modulCard(LinearLayout row,String emoji,String judul,String sub,int bg,View.OnClickListener a){
        LinearLayout k=new LinearLayout(this); k.setOrientation(LinearLayout.VERTICAL);
        k.setBackground(bulat(Color.WHITE,20)); k.setPadding(dp(14),dp(14),dp(14),dp(14));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.setMargins(dp(4),dp(4),dp(4),dp(4)); k.setLayoutParams(lp);
        k.addView(ikonBulat(emoji,bg));
        TextView j=teks(judul,15,GELAP,true); j.setPadding(0,dp(8),0,0); k.addView(j);
        k.addView(teks(sub,12,ABU,false)); k.setOnClickListener(a); row.addView(k);
    }
    String kunciSelesai(int id){
        return "selesai_"+new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date())+"_"+id;
    }
    void barisAgenda(JSONObject o,boolean bisaCentang){
        boolean selesai=p.getBoolean(kunciSelesai(o.optInt("id")),false);
        LinearLayout k=new LinearLayout(this); k.setOrientation(LinearLayout.HORIZONTAL);
        k.setGravity(Gravity.CENTER_VERTICAL);
        k.setBackground(bulat(selesai?Color.rgb(240,240,244):Color.WHITE,18));
        k.setPadding(dp(12),dp(10),dp(12),dp(10));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,dp(8)); k.setLayoutParams(lp);
        if(bisaCentang){
            TextView cek=teks(selesai?"☑":"☐",24,selesai?UNGU:ABU,false);
            cek.setOnClickListener(v->{
                p.edit().putBoolean(kunciSelesai(o.optInt("id")),!selesai).apply();
                dariBack=true; tampil(layar);
            });
            k.addView(cek); k.addView(teks(" ",14,GELAP,false));
        }
        k.addView(ikonBulat(emojiKat(o.optString("kategori")),warnaKat(o.optString("kategori"))));
        LinearLayout tengah=new LinearLayout(this); tengah.setOrientation(LinearLayout.VERTICAL);
        tengah.setPadding(dp(12),0,0,0);
        TextView judul=teks(o.optString("judul"),16,selesai?ABU:GELAP,true);
        if(selesai)judul.setPaintFlags(judul.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
        tengah.addView(judul);
        tengah.addView(teks(o.optString("kategori")+" • "+o.optString("hari")+" • "+o.optString("tingkat","Penting"),12,ABU,false));
        k.addView(tengah,new LinearLayout.LayoutParams(0,-2,1));
        k.addView(teks(o.optString("jam"),15,UNGU,true));
        TextView x=teks("  ×",18,ABU,false);
        x.setOnClickListener(v->{
            JSONArray lama=agenda(),baru=new JSONArray();
            for(int i=0;i<lama.length();i++){
                JSONObject y=lama.optJSONObject(i);
                if(y.optInt("id")!=o.optInt("id"))baru.put(y);
            }
            simpanAgenda(baru); dariBack=true; tampil(layar);
        });
        k.addView(x); content.addView(k);
    }
    void kalender(){
        kepala("Kalender",false);
        String[] bln={"Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember"};
        Calendar c=Calendar.getInstance();
        kecil(bln[c.get(Calendar.MONTH)]+" "+c.get(Calendar.YEAR));
        LinearLayout strip=new LinearLayout(this); strip.setOrientation(LinearLayout.HORIZONTAL);
        String[] hari={"Sen","Sel","Rab","Kam","Jum","Sab","Min"};
        int hariIni=(c.get(Calendar.DAY_OF_WEEK)+5)%7;
        c.add(Calendar.DAY_OF_MONTH,-hariIni);
        for(int i=0;i<7;i++){
            LinearLayout sel=new LinearLayout(this); sel.setOrientation(LinearLayout.VERTICAL);
            sel.setGravity(Gravity.CENTER); sel.setPadding(0,dp(8),0,dp(8));
            if(i==hariIni)sel.setBackground(bulat(UNGU,16));
            TextView h=teks(hari[i],12,i==hariIni?Color.WHITE:ABU,false); h.setGravity(Gravity.CENTER); sel.addView(h);
            TextView t=teks(""+c.get(Calendar.DAY_OF_MONTH),16,i==hariIni?Color.WHITE:GELAP,true); t.setGravity(Gravity.CENTER); sel.addView(t);
            strip.addView(sel,new LinearLayout.LayoutParams(0,-2,1));
            c.add(Calendar.DAY_OF_MONTH,1);
        }
        content.addView(strip);
        kecil("Semua Agenda");
        if(agenda().length()==0)kecil("Belum ada agenda. Pencet + di bawah buat nambah.");
        for(JSONObject o:urut(agenda()))barisAgenda(o,false);
    }
    final String[][] ISI_KATEGORI={
        {"Istirahat","Tidur","Bangun","Berhenti scroll"},
        {"Pekerjaan","Mulai kerja","Istirahat di tengah kerja","Selesai kerja"},
        {"Ibadah & Kegiatan","Pengajian","Celengan Syukur","Zikir"},
        {"Keluarga","Jemput keluarga","Acara keluarga"},
        {"Keuangan","Setoran","Target harian","Bayar cicilan"},
        {"Peliharaan","Mandi hewan","Stok pakan","Ke dokter hewan"},
        {"Perawatan & Servis","Ganti oli","Servis kendaraan","Pajak/STNK"}
    };
    void tambah(){
        kepala("Tambah Agenda",true);
        kecil("Apa yang ingin kamu ingatkan?");
        LinearLayout ungu=new LinearLayout(this); ungu.setOrientation(LinearLayout.HORIZONTAL);
        ungu.setGravity(Gravity.CENTER_VERTICAL); ungu.setBackground(gradasi());
        ungu.setPadding(dp(18),dp(16),dp(18),dp(16));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,dp(8)); ungu.setLayoutParams(lp);
        ungu.addView(teks("⚡",24,Color.WHITE,false));
        LinearLayout t=new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setPadding(dp(12),0,0,0);
        t.addView(teks("Pengingat Dadakan",17,Color.WHITE,true));
        t.addView(teks("Sekali aja, buat yang mendadak",13,Color.WHITE,false));
        ungu.addView(t); ungu.setOnClickListener(v->tampil("Form:Dadakan|"));
        content.addView(ungu);
        kecil("Pilih Kategori");
        List<String> modul=modulSaya();
        for(int i=0;i<modul.size();i+=2){
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            content.addView(row);
            for(int j=i;j<Math.min(i+2,modul.size());j++){
                final String kat=modul.get(j);
                modulCard(row,emojiKat(kat),kat,"",warnaKat(kat),v->tampil("Kat:"+kat));
            }
        }
    }
    void isiKategori(String kat){
        kepala(kat,true);
        kecil("Agenda di kategori ini");
        boolean ada=false;
        for(JSONObject o:urut(agenda())) if(o.optString("kategori").equals(kat)){ barisAgenda(o,false); ada=true; }
        if(!ada)kecil("Belum ada agenda di sini.");
        kecil("Tambah baru");
        for(String[] k:ISI_KATEGORI) if(k[0].equals(kat)){
            for(int i=1;i<k.length;i++){
                final String item=k[i];
                pil(item,false,v->tampil("Form:"+kat+"|"+item));
            }
        }
        pil("Lainnya, tulis sendiri",false,v->tampil("Form:"+kat+"|"));
    }
    void form(String data){
        String[] bagian=data.split("\\|",-1);
        String kat=bagian[0],item=bagian.length>1?bagian[1]:"";
        kepala("Atur Agenda",true);
        kecil("Kategori: "+kat);
        EditText nama=input("Nama agenda","",false); nama.setText(item);
        EditText jam=input("Jam, contoh 07:00","",false); jam.setText("07:00");
        kecil("Hari");
        String[] hari={"Sen","Sel","Rab","Kam","Jum","Sab","Min"};
        boolean[] pilih=new boolean[7];
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        content.addView(row);
        for(int i=0;i<7;i++){
            final int idx=i;
            TextView chip=teks(hari[i],13,ABU,true); chip.setGravity(Gravity.CENTER);
            chip.setBackground(bulat(Color.WHITE,99)); chip.setPadding(0,dp(10),0,dp(10));
            chip.setOnClickListener(v->{
                pilih[idx]=!pilih[idx];
                chip.setBackground(bulat(pilih[idx]?UNGU:Color.WHITE,99));
                chip.setTextColor(pilih[idx]?Color.WHITE:ABU);
            });
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
            lp.setMargins(dp(2),0,dp(2),0); chip.setLayoutParams(lp); row.addView(chip);
        }
        kecil("Tingkat Penting");
        String[] tingkat={"Biasa","Penting","Penting Banget"};
        String[] ket={"Notif aja","Bubble di atas aplikasi lain","Alarm layar penuh"};
        final String[] tingkatDipilih={"Penting"};
        LinearLayout[] kartuTingkat=new LinearLayout[3];
        for(int i=0;i<3;i++){
            final int idx=i;
            LinearLayout k=new LinearLayout(this); k.setOrientation(LinearLayout.HORIZONTAL);
            k.setGravity(Gravity.CENTER_VERTICAL);
            k.setBackground(bulat(i==1?Color.rgb(240,234,252):Color.WHITE,18));
            k.setPadding(dp(14),dp(12),dp(14),dp(12));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
            lp.setMargins(0,0,0,dp(8)); k.setLayoutParams(lp);
            LinearLayout t=new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL);
            t.addView(teks(tingkat[i],16,GELAP,true));
            t.addView(teks(ket[i],12,ABU,false));
            k.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            TextView radio=teks(i==1?"◉":"○",20,UNGU,false); k.addView(radio);
            kartuTingkat[i]=k;
            k.setOnClickListener(v->{
                tingkatDipilih[0]=tingkat[idx];
                for(int j=0;j<3;j++){
                    kartuTingkat[j].setBackground(bulat(j==idx?Color.rgb(240,234,252):Color.WHITE,18));
                    ((TextView)kartuTingkat[j].getChildAt(1)).setText(j==idx?"◉":"○");
                }
            });
            content.addView(k);
        }
        CheckBox rutin=new CheckBox(this);
        rutin.setText("Rutin (berulang)"); rutin.setTextSize(16); rutin.setChecked(true);
        content.addView(rutin);
        pil("Simpan Agenda",true,v->{
            String j=jam.getText().toString().trim();
            if(!j.matches("\\d{1,2}:\\d{2}")){ Toast.makeText(this,"Jamnya contoh 07:00 ya",Toast.LENGTH_SHORT).show(); return; }
            if(j.length()==4)j="0"+j;
            StringBuilder h=new StringBuilder();
            for(int i=0;i<7;i++)if(pilih[i])h.append(hari[i]).append(" ");
            if(h.length()==0)h.append("Tiap hari");
            int id=(int)(System.currentTimeMillis()%100000)+2000;
            try{
                JSONObject o=new JSONObject();
                o.put("id",id); o.put("judul",nama.getText().toString());
                o.put("jam",j); o.put("kategori",kat);
                o.put("hari",h.toString().trim());
                o.put("tingkat",tingkatDipilih[0]);
                o.put("jenis",rutin.isChecked()?"Rutin":"Sekali aja");
                JSONArray a=agenda(); a.put(o); simpanAgenda(a);
            }catch(Exception e){}
            pasangAlarm(id,j,nama.getText().toString());
            Toast.makeText(this,"Tersimpan, alarm terpasang "+j,Toast.LENGTH_LONG).show();
            riwayat.clear(); tampil("Beranda");
        });
    }
    boolean izin(){
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},1); return false;
        }
        Uri app=Uri.parse("package:"+getPackageName());
        if(!Settings.canDrawOverlays(this)){ startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,app)); return false; }
        if(Build.VERSION.SDK_INT>=31&&!getSystemService(AlarmManager.class).canScheduleExactAlarms()){
            startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,app)); return false;
        }
        return true;
    }
    void pasangAlarm(int id,String jam,String teksAgenda){
        if(!izin())return;
        Jadwal.data(this).edit().putString(""+id,jam+"|1|"+teksAgenda).apply();
        Jadwal.schedule(this,id);
    }
    JSONArray daftarUang(String kunci){
        try{return new JSONArray(p.getString(kunci,"[]"));}catch(Exception e){return new JSONArray();}
    }
    int totalDaftar(JSONArray a){ int t=0; for(int i=0;i<a.length();i++)t+=a.optJSONObject(i).optInt("nominal"); return t; }
    void keuangan(){
        kepala("Keuangan",false);
        JSONArray sumber=daftarUang("uang_sumber"),beban=daftarUang("uang_beban");
        if(sumber.length()==0&&beban.length()==0){
            LinearLayout k=kartu();
            k.addView(teks("Atur keuanganmu dulu yuk",19,GELAP,true));
            k.addView(teks("Isi sumber pemasukan dan beban rutinmu sendiri. Sekali isi, tersimpan jadi profilmu.",14,ABU,false));
            pil("Mulai Atur",true,v->tampil("AturKeuangan"));
            return;
        }
        int masukHariIni=p.getInt("uang_masuk_"+new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date()),0);
        int totalBeban=totalDaftar(beban);
        int sisa=masukHariIni-totalBeban;
        kecil("Sisa hari ini");
        content.addView(teks(rp(sisa),36,sisa<0?Color.RED:GELAP,true));
        kecil("Masuk hari ini "+rp(masukHariIni)+" • Beban rutin "+rp(totalBeban));
        int target=p.getInt("uang_target",0);
        if(target>0){
            kecil("Target: "+rp(target));
            FrameLayout bar=new FrameLayout(this);
            bar.setBackground(bulat(Color.rgb(238,232,250),99));
            bar.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(12)));
            View isi=new View(this); isi.setBackground(bulat(UNGU,99));
            int persen=Math.max(0,Math.min(100,masukHariIni*100/target));
            isi.setLayoutParams(new FrameLayout.LayoutParams(dp(3*persen),dp(12)));
            bar.addView(isi); content.addView(bar);
        }
        kecil("Catat pemasukan hari ini");
        EditText masuk=input("Nominal masuk (Rp)","",true);
        pil("Catat",true,v->{
            String kunci="uang_masuk_"+new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date());
            p.edit().putInt(kunci,p.getInt(kunci,0)+angka(masuk)).apply();
            dariBack=true; tampil("Keuangan");
        });
        kecil("Profilmu");
        for(int i=0;i<sumber.length();i++){
            JSONObject o=sumber.optJSONObject(i);
            barisUang("💵",o.optString("nama"),"+"+rp(o.optInt("nominal")),Color.rgb(30,140,80));
        }
        for(int i=0;i<beban.length();i++){
            JSONObject o=beban.optJSONObject(i);
            barisUang("🧾",o.optString("nama"),"-"+rp(o.optInt("nominal")),Color.RED);
        }
        pil("Ubah Profil Keuangan",false,v->tampil("AturKeuangan"));
    }
    void barisUang(String emoji,String nama,String nominal,int warna){
        LinearLayout k=new LinearLayout(this); k.setOrientation(LinearLayout.HORIZONTAL);
        k.setGravity(Gravity.CENTER_VERTICAL); k.setBackground(bulat(Color.WHITE,18));
        k.setPadding(dp(12),dp(10),dp(12),dp(10));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,0,0,dp(8)); k.setLayoutParams(lp);
        k.addView(ikonBulat(emoji,Color.rgb(240,234,252)));
        TextView n=teks(nama,15,GELAP,false); n.setPadding(dp(12),0,0,0);
        k.addView(n,new LinearLayout.LayoutParams(0,-2,1));
        k.addView(teks(nominal,15,warna,false));
        content.addView(k);
    }
    void aturKeuangan(){
        kepala("Profil Keuangan",true);
        kecil("Sumber pemasukan");
        JSONArray sumber=daftarUang("uang_sumber");
        for(int i=0;i<sumber.length();i++){
            JSONObject o=sumber.optJSONObject(i);
            barisUang("💵",o.optString("nama"),rp(o.optInt("nominal")),GELAP);
        }
        EditText namaSumber=input("Nama sumber, misal Order","",false);
        EditText nominalSumber=input("Perkiraan nominal (Rp)","",true);
        pil("+ Tambah Sumber",false,v->{
            try{
                JSONObject o=new JSONObject();
                o.put("nama",namaSumber.getText().toString());
                o.put("nominal",angka(nominalSumber));
                JSONArray a=daftarUang("uang_sumber"); a.put(o);
                p.edit().putString("uang_sumber",a.toString()).apply();
            }catch(Exception e){}
            dariBack=true; tampil("AturKeuangan");
        });
        kecil("Beban rutin");
        JSONArray beban=daftarUang("uang_beban");
        for(int i=0;i<beban.length();i++){
            JSONObject o=beban.optJSONObject(i);
            barisUang("🧾",o.optString("nama"),rp(o.optInt("nominal")),GELAP);
        }
        EditText namaBeban=input("Nama beban, misal Bensin","",false);
        EditText nominalBeban=input("Nominal (Rp)","",true);
        pil("+ Tambah Beban",false,v->{
            try{
                JSONObject o=new JSONObject();
                o.put("nama",namaBeban.getText().toString());
                o.put("nominal",angka(nominalBeban));
                JSONArray a=daftarUang("uang_beban"); a.put(o);
                p.edit().putString("uang_beban",a.toString()).apply();
            }catch(Exception e){}
            dariBack=true; tampil("AturKeuangan");
        });
        kecil("Target harian (boleh kosong)");
        EditText target=input("Target (Rp)","",true);
        if(p.getInt("uang_target",0)>0)target.setText(""+p.getInt("uang_target",0));
        pil("Simpan Profil",true,v->{
            p.edit().putInt("uang_target",angka(target)).apply();
            Toast.makeText(this,"Profil keuangan tersimpan",Toast.LENGTH_SHORT).show();
            riwayat.clear(); tampil("Keuangan");
        });
    }
    void atur(){
        kepala("Atur",false);
        kecil("Nama panggilan kamu di Misri");
        EditText nama=input("Nama panggilan","nama",false);
        pil("Simpan nama",true,v->{
            p.edit().putString("nama",nama.getText().toString()).apply();
            Toast.makeText(this,"Tersimpan",Toast.LENGTH_SHORT).show();
        });
        pil("Ubah Modul Saya",false,v->tampil("PilihModul"));
        pil("Atur suara Misri",false,v->startActivity(new Intent(this,SuaraActivity.class)));
        pil("Izinkan alarm & bubble",false,v->izin());
        kecil("Misri 0.7 — Sederhana, tapi berguna.");
    }
}
