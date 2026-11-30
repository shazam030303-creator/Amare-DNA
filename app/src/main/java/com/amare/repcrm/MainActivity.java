
package com.amare.repcrm;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {

    private LinearLayout root;
    private SharedPreferences prefs;
    private JSONArray clinics = new JSONArray();
    private JSONArray doctors = new JSONArray();
    private JSONArray visits = new JSONArray();

    private final String[] areas = {
        "Qo‘qon", "Uchko‘prik", "Buvayda", "Dang‘ara",
        "O‘zbekiston tumani", "Bag‘dod", "Furqat", "Yaypan"
    };

    private final String[][] products = {
        {"Амарейод капли 20мл", "198", "130000", "119600"},
        {"Дол Масто капли 50мл", "96", "126000", "115920"},
        {"Репродуктол таб №30", "236", "198000", "182160"},
        {"Синботик капли 50мл", "72", "150000", "130607.15"},
        {"Ферсикард таб №30", "120", "179000", "164680"},
        {"Аратро 200 мг/5мл", "24", "37103.08", "38958.24"}
    };

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("amare_data", MODE_PRIVATE);
        loadData();
        showHome();
    }

    private void loadData() {
        try {
            clinics = new JSONArray(prefs.getString("clinics", "[]"));
            doctors = new JSONArray(prefs.getString("doctors", "[]"));
            visits = new JSONArray(prefs.getString("visits", "[]"));
        } catch (Exception e) {
            clinics = new JSONArray();
            doctors = new JSONArray();
            visits = new JSONArray();
        }
    }

    private void saveData() {
        prefs.edit()
            .putString("clinics", clinics.toString())
            .putString("doctors", doctors.toString())
            .putString("visits", visits.toString())
            .apply();
    }

    private void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 18, 18, 18);
        root.setBackgroundColor(Color.rgb(245, 247, 250));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);

        TextView heading = new TextView(this);
        heading.setText("AMARE PHARMCO\nTIBBIY VAKIL CRM");
        heading.setTextSize(23);
        heading.setTextColor(Color.rgb(20, 65, 100));
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(5, 15, 5, 25);
        root.addView(heading);

        addButton("Hududlar", this::showAreas);
        addButton("Klinikalar  (" + clinics.length() + ")", this::showClinics);
        addButton("Shifokorlar  (" + doctors.length() + ")", this::showDoctors);
        addButton("Mahsulotlar va narxlar", this::showProducts);
        addButton("Tashriflar tarixi  (" + visits.length() + ")", this::showVisits);
        addButton("Keyingi tashriflar", this::showReminders);
        addButton("Zaxira nusxa olish / tiklash", this::showBackup);

        setContentView(scroll);
    }

    private void addButton(String text, Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            -1, -2
        );
        lp.setMargins(0, 5, 0, 5);
        root.addView(button, lp);
    }

    private void addBackButton() {
        addButton("← Bosh sahifa", this::showHome);
    }

    private void showAreas() {
        page("HUDUDLAR");
        for (String area : areas) {
            int count = 0;
            for (int i = 0; i < clinics.length(); i++) {
                if (clinics.optJSONObject(i).optString("area").equals(area)) {
                    count++;
                }
            }
            addButton(area + "  •  " + count + " ta klinika",
                () -> showAreaClinics(area));
        }
    }

    private void showAreaClinics(String area) {
        page(area.toUpperCase());
        addButton("+ Klinika qo‘shish", () -> addClinic(area));

        for (int i = 0; i < clinics.length(); i++) {
            JSONObject c = clinics.optJSONObject(i);
            if (c.optString("area").equals(area)) {
                String id = c.optString("id");
                String name = c.optString("name");
                addButton(name, () -> showClinicDetails(id));
            }
        }
    }

    private void showClinics() {
        page("KLINIKALAR");
        addButton("+ Klinika qo‘shish", () -> chooseAreaForClinic());

        for (int i = 0; i < clinics.length(); i++) {
            JSONObject c = clinics.optJSONObject(i);
            String id = c.optString("id");
            String name = c.optString("name");
            String area = c.optString("area");
            addButton(name + " — " + area, () -> showClinicDetails(id));
        }
    }

    private void chooseAreaForClinic() {
        new AlertDialog.Builder(this)
            .setTitle("Hududni tanlang")
            .setItems(areas, (d, which) -> addClinic(areas[which]))
            .show();
    }

    private void addClinic(String area) {
        LinearLayout form = formLayout();
        EditText name = field("Klinika nomi");
        EditText address = field("Manzili");
        EditText phone = field("Telefon");
        form.addView(name);
        form.addView(address);
        form.addView(phone);

        new AlertDialog.Builder(this)
            .setTitle(area + " — yangi klinika")
            .setView(form)
            .setNegativeButton("Bekor", null)
            .setPositiveButton("Saqlash", (d, w) -> {
                if (name.getText().toString().trim().isEmpty()) {
                    toast("Klinika nomini kiriting");
                    return;
                }
                JSONObject c = new JSONObject();
                try {
                    c.put("id", UUID.randomUUID().toString());
                    c.put("area", area);
                    c.put("name", name.getText().toString());
                    c.put("address", address.getText().toString());
                    c.put("phone", phone.getText().toString());
                    clinics.put(c);
                    saveData();
                    toast("Klinika saqlandi");
                    showAreaClinics(area);
                } catch (Exception e) {
                    toast("Xatolik");
                }
            }).show();
    }

    private void showClinicDetails(String id) {
        JSONObject c = findById(clinics, id);
        if (c == null) return;

        String info = "Hudud: " + c.optString("area")
            + "\nManzil: " + c.optString("address")
            + "\nTelefon: " + c.optString("phone");

        new AlertDialog.Builder(this)
            .setTitle(c.optString("name"))
            .setMessage(info)
            .setPositiveButton("Shifokorlar", (d, w) -> showClinicDoctors(id))
            .setNeutralButton("Yopish", null)
            .show();
    }

    private void showClinicDoctors(String clinicId) {
        page("KLINIKA SHIFOKORLARI");
        addButton("+ Shifokor qo‘shish", () -> addDoctor(clinicId));

        for (int i = 0; i < doctors.length(); i++) {
            JSONObject doc = doctors.optJSONObject(i);
            if (doc.optString("clinicId").equals(clinicId)) {
                String id = doc.optString("id");
                addButton(doc.optString("name") + " — " + doc.optString("specialty"),
                    () -> showDoctorDetails(id));
            }
        }
    }

    private void showDoctors() {
        page("SHIFOKORLAR");
        addButton("+ Shifokor qo‘shish", () -> chooseClinicForDoctor());

        for (int i = 0; i < doctors.length(); i++) {
            JSONObject doc = doctors.optJSONObject(i);
            String id = doc.optString("id");
            addButton(doc.optString("name") + " — " + doc.optString("specialty"),
                () -> showDoctorDetails(id));
        }
    }

    private void chooseClinicForDoctor() {
        if (clinics.length() == 0) {
            toast("Avval klinika qo‘shing");
            return;
        }
        String[] names = new String[clinics.length()];
        for (int i = 0; i < clinics.length(); i++) {
            JSONObject c = clinics.optJSONObject(i);
            names[i] = c.optString("name") + " — " + c.optString("area");
        }
        new AlertDialog.Builder(this)
            .setTitle("Klinikani tanlang")
            .setItems(names, (d, w) ->
                addDoctor(clinics.optJSONObject(w).optString("id")))
            .show();
    }

    private void addDoctor(String clinicId) {
        LinearLayout form = formLayout();
        EditText name = field("Shifokor F.I.Sh.");
        EditText specialty = field("Mutaxassisligi");
        EditText phone = field("Telefon raqami");
        EditText hours = field("Qabul vaqti");

        form.addView(name);
        form.addView(specialty);
        form.addView(phone);
        form.addView(hours);

        new AlertDialog.Builder(this)
            .setTitle("Yangi shifokor")
            .setView(form)
            .setNegativeButton("Bekor", null)
            .setPositiveButton("Saqlash", (d, w) -> {
                if (name.getText().toString().trim().isEmpty()) {
                    toast("Shifokor ismini kiriting");
                    return;
                }
                JSONObject doc = new JSONObject();
                try {
                    doc.put("id", UUID.randomUUID().toString());
                    doc.put("clinicId", clinicId);
                    doc.put("name", name.getText().toString());
                    doc.put("specialty", specialty.getText().toString());
                    doc.put("phone", phone.getText().toString());
                    doc.put("hours", hours.getText().toString());
                    doctors.put(doc);
                    saveData();
                    toast("Shifokor saqlandi");
                    showClinicDoctors(clinicId);
                } catch (Exception e) {
                    toast("Xatolik");
                }
            }).show();
    }

    private void showDoctorDetails(String id) {
        JSONObject doc = findById(doctors, id);
        if (doc == null) return;

        JSONObject clinic = findById(clinics, doc.optString("clinicId"));
        String clinicName = clinic == null ? "" : clinic.optString("name");

        String info = "Mutaxassisligi: " + doc.optString("specialty")
            + "\nTelefon: " + doc.optString("phone")
            + "\nQabul vaqti: " + doc.optString("hours")
            + "\nKlinika: " + clinicName;

        new AlertDialog.Builder(this)
            .setTitle(doc.optString("name"))
            .setMessage(info)
            .setPositiveButton("Tashrif yozish", (d, w) -> addVisit(id))
            .setNeutralButton("Yopish", null)
            .show();
    }

    private void showProducts() {
        page("MAHSULOTLAR VA NARXLAR");

        TextView note = new TextView(this);
        note.setText("Narxlar oldingi ro‘yxatdagi ma’lumotlar asosida kiritilgan. Manba sanasi: 15.09.2026.");
        note.setTextSize(13);
        root.addView(note);

        for (String[] p : products) {
            TextView t = new TextView(this);
            t.setText(
                "\n" + p[0]
                + "\nOriginal upakovka: " + p[1]
                + "\nNarxi: " + p[2] + " so‘m"
                + "\nRo‘yxatdagi chegirmali narx: " + p[3] + " so‘m\n"
            );
            t.setTextSize(15);
            t.setPadding(8, 8, 8, 8);
            root.addView(t);
            addDivider();
        }

        TextView warning = new TextView(this);
        warning.setText("Eslatma: Sinbotik va Aratro bo‘yicha chegirmali qiymatlar 8% chegirmaga mos kelmasligi mumkin. Narxlarni kompaniyaning amaldagi rasmiy praysi bilan tekshiring.");
        warning.setTextColor(Color.rgb(170, 70, 20));
        warning.setPadding(5, 12, 5, 12);
        root.addView(warning);
    }

    private void addVisit(String doctorId) {
        LinearLayout form = formLayout();

        EditText date = field("Tashrif sanasi (masalan 30.11.2026)");
        date.setText(today());
        EditText result = field("Natija (masalan: qiziqdi, buyurtma, qayta aloqa)");
        EditText note = field("Suhbat va tashrif haqida izoh");
        EditText next = field("Keyingi tashrif sanasi (masalan 05.12.2026)");

        form.addView(date);
        form.addView(result);
        form.addView(note);
        form.addView(next);

        TextView label = new TextView(this);
        label.setText("Tanishtirilgan mahsulotlar:");
        label.setPadding(5, 12, 5, 5);
        form.addView(label);

        boolean[] checked = new boolean[products.length];
        String[] names = new String[products.length];
        for (int i = 0; i < products.length; i++) names[i] = products[i][0];

        Button choose = new Button(this);
        choose.setText("Mahsulotlarni tanlash");
        form.addView(choose);

        choose.setOnClickListener(v ->
            new AlertDialog.Builder(this)
                .setTitle("Mahsulotlar")
                .setMultiChoiceItems(names, checked,
                    (dialog, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton("Tayyor", null)
                .show()
        );

        new AlertDialog.Builder(this)
            .setTitle("Yangi tashrif")
            .setView(form)
            .setNegativeButton("Bekor", null)
            .setPositiveButton("Saqlash", (d, w) -> {
                try {
                    JSONArray selected = new JSONArray();
                    for (int i = 0; i < checked.length; i++) {
                        if (checked[i]) selected.put(names[i]);
                    }

                    JSONObject visit = new JSONObject();
                    visit.put("id", UUID.randomUUID().toString());
                    visit.put("doctorId", doctorId);
                    visit.put("date", date.getText().toString());
                    visit.put("result", result.getText().toString());
                    visit.put("note", note.getText().toString());
                    visit.put("nextDate", next.getText().toString());
                    visit.put("products", selected);

                    visits.put(visit);
                    saveData();
                    toast("Tashrif saqlandi");
                    showVisits();
                } catch (Exception e) {
                    toast("Saqlashda xatolik");
                }
            }).show();
    }

    private void showVisits() {
        page("TASHRIFLAR TARIXI");

        for (int i = visits.length() - 1; i >= 0; i--) {
            JSONObject v = visits.optJSONObject(i);
            JSONObject doc = findById(doctors, v.optString("doctorId"));
            String doctorName = doc == null ? "Shifokor o‘chirilgan" : doc.optString("name");

            String id = v.optString("id");
            addButton(v.optString("date") + " — " + doctorName,
                () -> showVisitDetails(id));
        }
    }

    private void showVisitDetails(String id) {
        JSONObject v = findById(visits, id);
        if (v == null) return;

        JSONObject doc = findById(doctors, v.optString("doctorId"));
        String doctorName = doc == null ? "" : doc.optString("name");

        String info = "Shifokor: " + doctorName
            + "\nSana: " + v.optString("date")
            + "\nNatija: " + v.optString("result")
            + "\nIzoh: " + v.optString("note")
            + "\nTanishtirilgan mahsulotlar: " + v.optJSONArray("products")
            + "\nKeyingi tashrif: " + v.optString("nextDate");

        new AlertDialog.Builder(this)
            .setTitle("Tashrif ma’lumoti")
            .setMessage(info)
            .setPositiveButton("Yopish", null)
            .show();
    }

    private void showReminders() {
        page("KEYINGI TASHRIFLAR");

        boolean found = false;
        for (int i = 0; i < visits.length(); i++) {
            JSONObject v = visits.optJSONObject(i);
            String next = v.optString("nextDate").trim();
            if (!next.isEmpty()) {
                JSONObject doc = findById(doctors, v.optString("doctorId"));
                String name = doc == null ? "Shifokor" : doc.optString("name");

                TextView t = new TextView(this);
                t.setText(next + "  —  " + name);
                t.setTextSize(16);
                t.setPadding(8, 12, 8, 12);
                root.addView(t);
                found = true;
            }
        }
        if (!found) addText("Hozircha keyingi tashrif sanalari kiritilmagan.");
        addText("Bu ro‘yxat ilova ichida ko‘rinadi. Hozircha telefon bildirishnomasi yubormaydi.");
    }

    private void showBackup() {
        page("ZAXIRA NUSXA");

        addButton("Zaxira nusxasini saqlash", () -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "Amare_CRM_backup.json");
            startActivityForResult(intent, 101);
        });

        addButton("Zaxira nusxasini tiklash", () -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            startActivityForResult(intent, 102);
        });

        addText("Zaxira faylida klinikalar, shifokorlar va tashriflar saqlanadi. Uni xavfsiz joyda saqlang.");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();

        try {
            if (requestCode == 101) {
                JSONObject backup = new JSONObject();
                backup.put("clinics", clinics);
                backup.put("doctors", doctors);
                backup.put("visits", visits);

                OutputStream out = getContentResolver().openOutputStream(uri);
                out.write(backup.toString(2).getBytes("UTF-8"));
                out.close();
                toast("Zaxira nusxasi saqlandi");
            }

            if (requestCode == 102) {
                InputStream in = getContentResolver().openInputStream(uri);
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] bytes = new byte[4096];
                int n;
                while ((n = in.read(bytes)) != -1) buffer.write(bytes, 0, n);
                in.close();

                JSONObject backup = new JSONObject(buffer.toString("UTF-8"));
                clinics = backup.getJSONArray("clinics");
                doctors = backup.getJSONArray("doctors");
                visits = backup.getJSONArray("visits");
                saveData();
                toast("Zaxira tiklandi");
                showHome();
            }
        } catch (Exception e) {
            toast("Fayl bilan ishlashda xatolik");
        }
    }

    private void page(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 16);
        root.setBackgroundColor(Color.rgb(245, 247, 250));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(21);
        heading.setTextColor(Color.rgb(20, 65, 100));
        heading.setPadding(5, 10, 5, 15);
        root.addView(heading);

        addBackButton();
    }

    private LinearLayout formLayout() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(15, 5, 15, 5);
        return layout;
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(false);
        return e;
    }

    private void addText(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(15);
        t.setPadding(8, 12, 8, 12);
        root.addView(t);
    }

    private void addDivider() {
        View line = new View(this);
        line.setBackgroundColor(Color.LTGRAY);
        root.addView(line, new LinearLayout.LayoutParams(-1, 1));
    }

    private JSONObject findById(JSONArray array, String id) {
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj != null && obj.optString("id").equals(id)) return obj;
        }
        return null;
    }

    private String today() {
        return new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
