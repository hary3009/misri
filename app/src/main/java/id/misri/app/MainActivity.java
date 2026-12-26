package id.misri.app;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.text.NumberFormat;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout content;
    private SharedPreferences p;
    private final int UNGU = Color.rgb(108,74,182);
    private final int KREM = Color.rgb(250,246,238);

    protected void onCreate(Bundle s){
        super.onCreate(s);
        p = getSharedPreferences("misri_baru", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(KREM);
        TextView judul = teks("Misri", 30, UNGU);
        judul.setPadding(40,36,40,4);
        root.addView(judul);
        TextView sub = teks("Sederhana di depan, kaya di dalam.", 15, Color.DKGRAY);
        sub.setPadding(40,0,40,16);
        root.addView(sub);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(36,12,36,36);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.WHITE);
        String[] menu = {"Beranda","Hari Ini","Uang","Syukur","Kucing","Motor"};
        for(String m: menu){
            Button b = new Button(this);
            b.setText(m); b.setTextSize(12);
            final String tujuan = m;
            b.setOnClickListener(v -> tampil(tujuan));
            nav.addView(b, new LinearLayout.LayoutParams(0,-2,1));
        }
        root.addView(nav);
        setContentView(root);
        tampil("Beranda");
    }

    private TextView teks(String t,int ukuran,int warna){
        TextView v=new TextView(this); v.setText(t); v.setTextSize(ukuran); v.setTextColor(warna); return v;
    }
    private void judulBagian(String t){ TextView v=teks(t,24,UNGU); v.setPadding(0,18,0,12); content.addView(v); }
    private void baris(String t){ TextView v=teks(t,17,Color.BLACK); v.setPadding(0,8,0,8); content.addView(v); }
    private Button tombol(String t, View.OnClickListener a){
        Button b=new Button(this); b.setText(t); b.setTextSize(17); b.setOnClickListener(a); content.addView(b); return b;
    }
    private EditText input(String hint,String kunci){
        EditText e=new EditText(this); e.setHint(hint); e.setText(p.getString(kunci,""));
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); content.addView(e); return e;
    }
    private int angka(EditText e){ try{return Integer.parseInt(e.getText().toString().trim());}catch(Exception x){return 0;} }
    private String rp(int n){ return "Rp"+NumberFormat.getInstance(new Locale("id","ID")).format(n); }
    private void simpan(String k,String v){ p.edit().putString(k,v).apply(); }

    private void tampil(String menu){
        content.removeAllViews();
        if(menu.equals("Beranda")) beranda();
        else if(menu.equals("Hari Ini")) hariIni();
        else if(menu.equals("Uang")) uang();
        else if(menu.equals("Syukur")) syukur();
        else if(menu.equals("Kucing")) kucing();
        else motor();
    }

    private void beranda(){
        judulBagian("Hari ini");
        baris("Mode: Narik (Senin-Jumat)  |  Sabtu: Pengajian  |  Minggu: "+p.getString("minggu","Libur"));
        baris("Target uang: bertahan "+rp(160000)+", aman "+rp(180000));
        baris("Celengan Syukur: "+rp(p.getInt("celengan",0)));
        baris("Giliran mandi: "+namaKucing(p.getInt("giliran",0)));
        baris("Tidur target 23.00, bangun 05.00. Jam 22.00 berhenti scroll.");
        tombol("Hari Ini", v->tampil("Hari Ini"));
        tombol("Uang", v->tampil("Uang"));
        tombol("Syukur", v->tampil("Syukur"));
        tombol("Kucing", v->tampil("Kucing"));
        tombol("Motor", v->tampil("Motor"));
        tombol("Pasang jadwal Misri (22.00, 05.00)", v->pasangJadwal());
        tombol("Atur suara Misri", v->startActivity(new Intent(this,SuaraActivity.class)));
    }

    private void hariIni(){
        judulBagian("Hari Ini");
        String[] item={"05.00 Bangun","Celengan Syukur pagi","Siap narik","Istirahat dan minum di tengah narik","Selesai narik, catat uang","22.00 Berhenti scroll","22.30 Cas HP, siap tidur","23.00 Tidur"};
        for(String it:item){
            CheckBox c=new CheckBox(this); c.setText(it); c.setTextSize(18);
            c.setChecked(p.getBoolean("cek_"+it,false));
            c.setOnCheckedChangeListener((b,cek)->p.edit().putBoolean("cek_"+it,cek).apply());
            content.addView(c);
        }
        baris("Mode Minggu:");
        for(String m:new String[]{"Libur","Narik","Pengajian"}){
            tombol("Minggu: "+m, v->{simpan("minggu",m); Toast.makeText(this,"Minggu: "+m,Toast.LENGTH_SHORT).show();});
        }
        tombol("Reset centang hari ini", v->{
            SharedPreferences.Editor e=p.edit();
            for(String it:item) e.remove("cek_"+it);
            e.apply(); tampil("Hari Ini");
        });
    }

    private void uang(){
        judulBagian("Uang Narik");
        baris("Beban tetap: bensin 30rb + Grab auto-debit 50rb + makan/rokok 30rb + istri 50rb = "+rp(160000));
        EditText masuk=input("Pemasukan order (Rp)","masuk");
        EditText tips=input("Tips (Rp)","tips");
        EditText bensin=input("Bensin hari ini (Rp)","bensin");
        EditText makan=input("Makan + rokok (Rp)","makan");
        EditText istri=input("Setoran istri (Rp)","istri");
        TextView hasil=teks("",18,Color.BLACK); content.addView(hasil);
        tombol("Hitung", v->{
            simpan("masuk",masuk.getText().toString()); simpan("tips",tips.getText().toString());
            simpan("bensin",bensin.getText().toString()); simpan("makan",makan.getText().toString());
            simpan("istri",istri.getText().toString());
            int total=angka(masuk)+angka(tips);
            int selisih=total-160000;
            String status = total<160000?"Minus": total<180000?"Bertahan": total<200000?"Aman":"Longgar";
            String s="Total masuk: "+rp(total)+"\nStatus: "+status+"\nSelisih dari beban: "+rp(selisih);
            if(selisih>0) s+="\nSaran sisa: motor/tabungan "+rp(selisih/2)+", syukur "+rp(selisih/4)+", bebas/rumah "+rp(selisih-selisih/2-selisih/4);
            hasil.setText(s);
        });
        judulBagian("Sisa utang Grab");
        EditText sisa=input("Sisa utang modal Grab (Rp)","sisa_grab");
        TextView info=teks("",17,Color.BLACK); content.addView(info);
        tombol("Hitung perkiraan lunas", v->{
            simpan("sisa_grab",sisa.getText().toString());
            int hari=(int)Math.ceil(angka(sisa)/50000.0);
            info.setText("Sisa "+rp(angka(sisa))+", auto-debit +-Rp50.000/hari kerja, kira-kira "+hari+" hari kerja lagi lunas.");
        });
    }

    private void syukur(){
        judulBagian("Celengan Syukur");
        baris("Bukan tagihan. Tanda terima kasih harian, disimpan buat majelis.");
        baris("Total celengan: "+rp(p.getInt("celengan",0)));
        tombol("Masukkan Rp2.000", v->{p.edit().putInt("celengan",p.getInt("celengan",0)+2000).apply(); tampil("Syukur");});
        tombol("Masukkan Rp5.000 (rezeki lagi longgar)", v->{p.edit().putInt("celengan",p.getInt("celengan",0)+5000).apply(); tampil("Syukur");});
        tombol("Sudah dibawa ke majelis", v->{p.edit().putInt("celengan",0).apply(); tampil("Syukur");});
    }

    private String namaKucing(int i){ return p.getString("kucing_"+i,"Kucing "+(i+1)); }
    private void kucing(){
        judulBagian("Kucing: Giliran Mandi");
        int jumlah=p.getInt("jumlah_kucing",10);
        baris("Jumlah kucing: "+jumlah+"  |  Ritme ringan Senin-Rabu-Jumat, 1 ekor");
        baris("Target: "+p.getString("target_mandi","Sebulan sekali"));
        tombol("Jumlah kucing: 8", v->{p.edit().putInt("jumlah_kucing",8).apply(); tampil("Kucing");});
        tombol("Jumlah kucing: 9", v->{p.edit().putInt("jumlah_kucing",9).apply(); tampil("Kucing");});
        tombol("Jumlah kucing: 10", v->{p.edit().putInt("jumlah_kucing",10).apply(); tampil("Kucing");});
        tombol("Target sebulan sekali", v->{simpan("target_mandi","Sebulan sekali"); tampil("Kucing");});
        tombol("Target dua minggu sekali", v->{simpan("target_mandi","Dua minggu sekali"); tampil("Kucing");});
        int g=p.getInt("giliran",0)%jumlah;
        baris("Giliran berikutnya: "+namaKucing(g));
        tombol("Sudah mandi hari ini", v->{p.edit().putInt("giliran",(g+1)%jumlah).apply(); tampil("Kucing");});
        judulBagian("Nama kucing");
        EditText[] nama=new EditText[jumlah];
        for(int i=0;i<jumlah;i++){
            nama[i]=new EditText(this); nama[i].setText(namaKucing(i)); content.addView(nama[i]);
        }
        tombol("Simpan nama", v->{
            SharedPreferences.Editor e=p.edit();
            for(int i=0;i<jumlah;i++) e.putString("kucing_"+i,nama[i].getText().toString());
            e.apply(); Toast.makeText(this,"Nama tersimpan",Toast.LENGTH_SHORT).show();
        });
    }

    private void motor(){
        judulBagian("Motor");
        baris("Alat kerja jangan sampai mogok. Isi tanggal/bulan terakhir, Misri ingatkan dari jadwal.");
        String[] item={"Ganti oli terakhir","Servis terakhir","Pajak/STNK jatuh tempo","SIM habis"};
        for(String it:item){
            baris(it);
            EditText e=new EditText(this); e.setHint("Contoh: 12 Jan 2027"); e.setText(p.getString("motor_"+it,""));
            content.addView(e);
            tombol("Simpan "+it, v->{simpan("motor_"+it,e.getText().toString()); Toast.makeText(this,"Tersimpan",Toast.LENGTH_SHORT).show();});
        }
        baris("Pos maintenance disisihkan dari sisa uang harian di menu Uang.");
    }

    private boolean allowed(){
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},1); return false;
        }
        Uri app=Uri.parse("package:"+getPackageName());
        if(!Settings.canDrawOverlays(this)){
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,app)); return false;
        }
        if(Build.VERSION.SDK_INT>=31 && !getSystemService(AlarmManager.class).canScheduleExactAlarms()){
            startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,app)); return false;
        }
        return true;
    }
    private void jadwalTetap(int id,String jam,String teks,int tanda){
        Jadwal.data(this).edit().putString(""+id,jam+"|1|"+teks).apply();
        getSharedPreferences("tanda",MODE_PRIVATE).edit().putInt(""+id,tanda).apply();
        Jadwal.schedule(this,id);
    }
    private void pasangJadwal(){
        if(!allowed()) return;
        jadwalTetap(1001,"22:00","Udah, berhenti scroll. Besok bangun jam lima.",0);
        jadwalTetap(1002,"22:30","Cas HP, siap tidur.",0);
        jadwalTetap(1003,"05:00","Bangun. Celengan Syukur dulu, lalu siap narik.",1);
        Toast.makeText(this,"Jadwal Misri terpasang",Toast.LENGTH_LONG).show();
    }
}
