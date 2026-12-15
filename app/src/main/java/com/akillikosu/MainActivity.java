
package com.akillikosu;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.*;
import android.widget.*;

import org.json.*;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class MainActivity extends Activity {

    SharedPreferences p;
    LinearLayout root, body;
    Handler h = new Handler();
    TextView clock;
    String tab = "Ana Sayfa", kind;
    LocalDate today() {
        return LocalDate.now();
    }

    int level() {
        return p.getInt("level", 0);
    }

    int[] sets;

    final Runnable refresh = new Runnable() {
        public void run() {
            if (clock != null && p.getBoolean("active", false)) {
                long left = p.getBoolean("waiting", false) ? 0 :
                        p.getLong("end", 0) == 0 ?
                                p.getLong("remaining", 0) :
                                Math.max(0, p.getLong("end", 0) - System.currentTimeMillis());

                clock.setText(String.format(Locale.US, "%02d:%02d",
                        (left + 999) / 60000,
                        ((left + 999) / 1000) % 60));

                if (p.getBoolean("waiting", false) && !shownWaiting)
                    render();
            }
            h.postDelayed(this, 250);
        }
    };

    boolean shownWaiting;

    public void onCreate(Bundle b) {
        super.onCreate(b);

        p = Store.p(this);

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                        != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }

        Reminder.schedule(this);

        if (p.getBoolean("active", false))
            service();

        render();
        h.post(refresh);

        if (!p.getBoolean("profile", false))
            profile();
    }

    void service() {
        startForegroundService(new Intent(this, WorkoutService.class));
    }

    public void onDestroy() {
        h.removeCallbacks(refresh);
        super.onDestroy();
    }

    void render() {
        clock = null;

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(0xfff2f7f6);
        setContentView(root);

        ScrollView scroll = new ScrollView(this);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        body = new LinearLayout(this);
        body.setOrientation(1);
        body.setPadding(24, 24, 24, 24);
        scroll.addView(body);

        if (p.getBoolean("active", false)) {
            timer();
            return;
        }

        title("Akıllı Koşu");

        switch (tab) {
            case "Takvim":
                calendar();
                break;
            case "İstatistik":
                stats();
                break;
            case "Ayarlar":
                settings();
                break;
            default:
                home();
        }

        LinearLayout nav = new LinearLayout(this);
        root.addView(nav);

        for (String s : new String[]{"Ana Sayfa", "Takvim", "İstatistik", "Ayarlar"}) {
            Button b = new Button(this);
            b.setText(s);
            b.setTextSize(11);
            nav.addView(b, new LinearLayout.LayoutParams(0, 64, 1));

            b.setOnClickListener(v -> {
                tab = s;
                render();
            });
        }
    }

    TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(0xff173b37);
        t.setPadding(8, 12, 8, 12);
        body.addView(t);
        return t;
    }

    void title(String s) {
        text(s, 26);
    }

    void button(String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setMinHeight(64);
        body.addView(b, new LinearLayout.LayoutParams(-1, -2));
        b.setOnClickListener(v -> r.run());
    }

    String planned(LocalDate d) {
        String k = Plan.kind(d);
        JSONObject last = lastRecord();

        if (last.optString("pain").equals("Belirgin"))
            return "Dinlenme";

        if (d.equals(today()) &&
                p.getString("readiness_" + d, "").equals("rest"))
            return "Dinlenme";

        return k;
    }

    JSONObject lastRecord() {
        LocalDate d = Store.last(this);
        return d == null ? new JSONObject() : Store.day(this, d);
    }

    int effective() {
        LocalDate d = Store.last(this);
        long gap = d == null ? 0 : ChronoUnit.DAYS.between(d, today());
        JSONObject j = lastRecord();

        return Plan.safeLevel(
                level(),
                gap,
                !j.optString("pain", "Hayır").equals("Hayır"),
                j.optString("difficulty").equals("Zor") ||
                        j.optString("energy").equals("Düşük")
        );
    }

    void home() {
        kind = planned(today());

        text(today().format(
                java.time.format.DateTimeFormatter.ofPattern(
                        "dd MMMM yyyy EEEE", new Locale("tr"))), 18);

        long day = ChronoUnit.DAYS.between(Plan.START, today()) + 1;

        text(day <= 90 ?
                "Başlangıç yolculuğu • Gün " + Math.max(1, day) + " / 90" :
                "Süresiz bakım dönemi • Gün " + day, 16);

        ProgressBar bar = new ProgressBar(
                this, null, android.R.attr.progressBarStyleHorizontal);

        bar.setMax(90);
        bar.setProgress((int) Math.max(0, Math.min(90, day)));
        body.addView(bar);

        title("Bugün: " + kind);

        text(kind.equals("Koşu") ?
                        Plan.describe(Plan.intervals(effective())) :
                        kind.equals("Dinlenme") ?
                                "Toparlanma da gelişimin parçası." :
                                "20 dakika rahat yürüyüş", 18);

        text("Durum: " +
                Store.day(this, today()).optString("status", "Bekliyor"), 16);

        text("Yarın: " + planned(today().plusDays(1)) +
                " • Son kayıtlarına göre yeniden değerlendirilir.", 16);

        if (effective() < level())
            text("Son antrenman veya ara nedeniyle daha hafif seviye önerildi.", 16);

        button("♡ Bugün kendimi nasıl hissediyorum?", this::readiness);

        if (!kind.equals("Dinlenme")) {
            button("▶ Normal Başla", () -> start(false));
            button("⏰ Alarmla Başla", () -> start(true));
        }

        button("✓ Tamamladım",
                () -> confirm("Aktiviteyi gerçekten tamamladın mı?",
                        () -> feedback(0, 0, 0, false)));

        button("Bugünü pas geç", () -> {
            Store.save(this, today(),
                    Store.obj("status", "Atlandı", "kind", kind));
            render();
        });

        button("Kaydı geri al", () ->
                confirm("Bugünkü kayıt silinsin mi?", () -> {
                    p.edit().remove("day_" + today()).apply();
                    render();
                }));

        if (today().getDayOfWeek() == DayOfWeek.SATURDAY)
            button("Yüzme kaydet", () -> {
                kind = "Yüzme";
                feedback(0, 0, 0, false);
            });

        if (lastRecord().optString("pain").equals("Belirgin"))
            text("Belirgin veya devam eden ağrıda egzersizi bırak ve sağlık profesyoneline danış.", 16);
    }

    void confirm(String s, Runnable r) {
        new AlertDialog.Builder(this)
                .setMessage(s)
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Onayla", (d, w) -> r.run())
                .show();
    }

    void readiness() {
        new AlertDialog.Builder(this)
                .setTitle("Bugünkü hazırlık")
                .setItems(new String[]{
                        "İyi hissediyorum",
                        "Uykum kötü / enerjim düşük / yorgunum",
                        "Ağrım var / hazır değilim",
                        "Kontrolü geç"
                }, (d, w) -> {
                    if (w < 3)
                        p.edit().putString(
                                "readiness_" + today(),
                                w == 0 ? "good" : "rest"
                        ).apply();

                    if (w == 2)
                        new AlertDialog.Builder(this)
                                .setMessage("Ağrı devam ediyorsa egzersiz yapma. Göğüs ağrısı, bayılma veya ciddi nefes darlığında acil yardım al.")
                                .setPositiveButton("Tamam", null)
                                .show();

                    render();
                }).show();
    }

    void start(boolean alarm) {
        confirm("Güvenli rota, uygun ayakkabı ve ısınma. Hazır mısın?", () -> {
            sets = kind.equals("Koşu") ?
                    Plan.intervals(effective()) :
                    new int[]{1200};

            StringBuilder s = new StringBuilder();

            for (int x : sets) {
                if (s.length() > 0)
                    s.append(",");
                s.append(x);
            }

            p.edit()
                    .putString("sets", s.toString())
                    .putString("workKind", kind)
                    .putString("workDate", today().toString())
                    .putBoolean("active", true)
                    .putBoolean("alarm", alarm)
                    .putBoolean("waiting", false)
                    .putInt("index", 0)
                    .putInt("run", 0)
                    .putInt("walk", 0)
                    .putInt("done", 0)
                    .putLong("end", System.currentTimeMillis() + sets[0] * 1000L)
                    .apply();

            service();
            render();
        });
    }

    int[] readSets() {
        String[] a = p.getString("sets", "60").split(",");
        int[] b = new int[a.length];

        for (int i = 0; i < a.length; i++)
            b[i] = Integer.parseInt(a[i]);

        return b;
    }

    void timer() {
        sets = readSets();

        int i = p.getInt("index", 0);
        shownWaiting = p.getBoolean("waiting", false);
        String k = p.getString("workKind", "Koşu");

        title(k.equals("Koşu") ?
                (i % 2 == 0 ? "KOŞU" : "YÜRÜYÜŞ") : k);

        text("Set " + (i + 1) + " / " + sets.length, 20);
        clock = text("--:--", 64);

        if (shownWaiting) {
            text("Set tamamlandı. Sonraki aşama için OK'ye bas.", 20);
            button("✓ OK / Devam Et", () -> advance(true));
        } else {
            button(p.getLong("end", 0) == 0 ?
                            "▶ Devam et" : "Ⅱ Duraklat", () -> {
                        long end = p.getLong("end", 0);

                        if (end == 0)
                            p.edit().putLong(
                                    "end",
                                    System.currentTimeMillis() +
                                            p.getLong("remaining", 0)
                            ).apply();
                        else
                            p.edit()
                                    .putLong("remaining",
                                            Math.max(0, end - System.currentTimeMillis()))
                                    .putLong("end", 0)
                                    .apply();

                        service();
                        render();
                    });

            button("Seti atla", () ->
                    confirm("Bu set tamamlanmadan atlansın mı?",
                            () -> advance(false)));
        }

        button("Antrenmanı bitir / Acil durdur", () ->
                confirm("Antrenman durdurulsun mu?",
                        () -> finishWorkout(false)));
    }

    void advance(boolean complete) {
        int i = p.getInt("index", 0);
        int[] a = readSets();

        SharedPreferences.Editor e = p.edit();

        if (complete) {
            String key = p.getString("workKind", "").equals("Koşu") &&
                    i % 2 == 0 ? "run" : "walk";

            e.putInt(key, p.getInt(key, 0) + a[i])
                    .putInt("done", p.getInt("done", 0) + 1);
        }

        e.putBoolean("waiting", false).apply();

        if (i + 1 >= a.length) {
            finishWorkout(p.getInt("done", 0) == a.length);
            return;
        }

        p.edit()
                .putInt("index", i + 1)
                .putLong("end", System.currentTimeMillis() + a[i + 1] * 1000L)
                .apply();

        service();
        render();
    }

    void finishWorkout(boolean full) {
        kind = p.getString("workKind", "Koşu");

        p.edit()
                .putBoolean("active", false)
                .putBoolean("waiting", false)
                .putLong("end", 0)
                .apply();

        stopService(new Intent(this, WorkoutService.class));

        feedback(
                p.getInt("run", 0),
                p.getInt("walk", 0),
                p.getInt("done", 0),
                full
        );

        render();
    }

    Spinner spin(LinearLayout l, String[] a) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_dropdown_item, a));
        l.addView(s);
        return s;
    }

    EditText field(LinearLayout l, String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        l.addView(e);
        return e;
    }

    void feedback(int run, int walk, int done, boolean full) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);

        Spinner diff = spin(l, new String[]{"Normal", "Kolay", "Zor"});
        Spinner pain = spin(l, new String[]{"Hayır", "Hafif", "Belirgin"});
        Spinner energy = spin(l, new String[]{"İyi", "Orta", "Düşük"});

        EditText note = field(l, "Not", "");
        String k = kind;

        new AlertDialog.Builder(this)
                .setTitle("Zorluk / Ağrı / Enerji")
                .setView(l)
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Kaydet", (d, w) -> {
                    String df = diff.getSelectedItem().toString();
                    String pa = pain.getSelectedItem().toString();
                    String en = energy.getSelectedItem().toString();

                    Store.save(this, today(), Store.obj(
                            "status", full || done == 0 ? "Tamamlandı" : "Kısmi",
                            "kind", k,
                            "run", run,
                            "walk", walk,
                            "sets", done,
                            "difficulty", df,
                            "pain", pa,
                            "energy", en,
                            "note", note.getText().toString(),
                            "timed", done > 0
                    ));

                    if (full && k.equals("Koşu") &&
                            !df.equals("Zor") &&
                            pa.equals("Hayır") &&
                            !en.equals("Düşük")) {

                        int n = p.getInt("success", 0) + 1;
                        p.edit().putInt("success", n).apply();

                        if (n >= 3 && level() < 12)
                            confirm("Üç rahat antrenman kaydedildi. Bir sonraki seviyeyi denemek ister misin?", () -> {
                                p.edit()
                                        .putInt("level", level() + 1)
                                        .putInt("success", 0)
                                        .apply();
                                render();
                            });

                    } else {
                        p.edit().putInt("success", 0).apply();
                    }

                    render();
                }).show();
    }

    void calendar() {
        title("Takvim");

        for (int i = -14; i < 90; i++) {
            LocalDate d = today().plusDays(i);
            JSONObject j = Store.day(this, d);

            button(d + " • " +
                            j.optString("kind", planned(d)) +
                            " • " + j.optString("status", "Plan"),
                    () -> new AlertDialog.Builder(this)
                            .setTitle(d.toString())
                            .setMessage(j.length() == 0 ? planned(d) : j.toString())
                            .setPositiveButton("Tamam", null)
                            .show());
        }
    }

    void stats() {
        title("İstatistikler");

        int count = 0, run = 0, walk = 0, sets = 0;

        for (String key : p.getAll().keySet()) {
            if (key.startsWith("day_")) {
                JSONObject j = Store.day(
                        this, LocalDate.parse(key.substring(4)));

                if (j.optString("status").equals("Tamamlandı"))
                    count++;

                run += j.optInt("run");
                walk += j.optInt("walk");
                sets += j.optInt("sets");
            }
        }

        text("Tamamlanan gün: " + count +
                "\nKoşu: " + run / 60.0 + " dk" +
                "\nYürüyüş: " + walk / 60.0 + " dk" +
                "\nSet: " + sets, 22);

        title("Koşu yolculuğu");

        text(count > 0 ? "🏅 İlk kayıt" :
                "İlk kaydınla yolculuk başlar.", 18);

        if (count >= 5)
            text("🏅 Beş kayıt", 18);
    }

    void profile() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);

        EditText age = field(l, "Yaş", p.getString("age", "34"));
        EditText height = field(l, "Boy cm", p.getString("height", "181"));
        EditText weight = field(l, "Kilo kg", p.getString("weight", "85"));

        new AlertDialog.Builder(this)
                .setTitle("Kişisel profil")
                .setView(l)
                .setPositiveButton("Kaydet", (d, w) -> {
                    try {
                        double a = Double.parseDouble(height.getText().toString());
                        double b = Double.parseDouble(weight.getText().toString());

                        if (a <= 0 || b <= 0)
                            throw new Exception();

                        p.edit()
                                .putString("age", age.getText().toString())
                                .putString("height", height.getText().toString())
                                .putString("weight", weight.getText().toString())
                                .putBoolean("profile", true)
                                .apply();

                        render();

                    } catch (Exception e) {
                        Toast.makeText(this, "Geçerli boy ve kilo gir",
                                Toast.LENGTH_LONG).show();
                        profile();
                    }
                }).show();
    }

    void settings() {
        title("Ayarlar");

        button("Kişisel profil", this::profile);

        try {
            double ht = Double.parseDouble(
                    p.getString("height", "181")) / 100;

            text(String.format(Locale.US,
                    "BMI: %.1f • Yalnızca bilgilendirme",
                    Double.parseDouble(p.getString("weight", "85")) / (ht * ht)), 16);

        } catch (Exception e) {
            text("Profil bilgisi eksik", 16);
        }

        for (String[] a : new String[][]{
                {"remind", "Hatırlatma"},
                {"sound", "Alarm sesi"},
                {"vibrate", "Titreşim"}
        }) {
            Switch s = new Switch(this);
            s.setText(a[1]);
            s.setChecked(p.getBoolean(a[0], true));
            body.addView(s);

            s.setOnCheckedChangeListener((v, c) -> {
                p.edit().putBoolean(a[0], c).apply();
                Reminder.schedule(this);
            });
        }

        button("Hatırlatma saati", () ->
                new TimePickerDialog(this,
                        (v, hr, m) -> {
                            p.edit()
                                    .putInt("hour", hr)
                                    .putInt("minute", m)
                                    .apply();

                            Reminder.schedule(this);
                            render();
                        },
                        p.getInt("hour", 19),
                        p.getInt("minute", 0),
                        true
                ).show());

        text("Android pil kısıtlamaları bildirimleri geciktirebilir. Alarm modu daima OK bekler.", 16);

        button("Verileri dışa aktar", () -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT,
                    new JSONObject(p.getAll()).toString());

            startActivity(Intent.createChooser(i, "Verileri paylaş"));
        });

        button("Tüm verileri sil", () ->
                confirm("Tüm kayıtlar silinecek.", () ->
                        confirm("Bu işlem geri alınamaz. Emin misin?", () -> {
                            p.edit().clear().apply();
                            Reminder.schedule(this);
                            render();
                        })));
    }
}
