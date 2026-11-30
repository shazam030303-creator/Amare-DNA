
package com.amare.repcrm;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import org.json.*;

public class MainActivity extends Activity {

    String[] areas = {
        "Qo‘qon", "Uchko‘prik", "Buvayda", "Dang‘ara",
        "O‘zbekiston tumani", "Bag‘dod", "Furqat", "Yaypan"
    };

    LinearLayout layout;
    String selectedArea = "Qo‘qon";
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("AmareCRM", MODE_PRIVATE);
        showHome();
    }

    void setup(String heading) {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.rgb(245,247,250));
        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText(heading);
        title.setTextSize(24);
        title.setTextColor(Color.rgb(20,75,110));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,15,0,20);
        layout.addView(title);
    }

    void btn(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        layout.addView(b);
        b.setOnClickListener(v -> action.run());
    }

    void showHome() {
        setup("AMARE PHARMCO\nTibbiy vakil CRM");

        btn("Shifokorlar", this::showDoctors);
        btn("Yangi shifokor qo‘shish", this::addDoctor);
        btn("Tashriflar tarixi", this::showVisits);
        btn("Mahsulotlar", this::showProducts);

        TextView t = new TextView(this);
        t.setText("\nHUDUDLAR");
        t.setTextSize(18);
        layout.addView(t);

        for (String area : areas) {
            btn(area, () -> {
                selectedArea = area;
                showDoctors();
            });
        }
    }

    JSONArray getDoctors() {
        try {
            return new JSONArray(prefs.getString("doctors", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    void addDoctor() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(1);

        EditText name = field("Shifokor F.I.Sh.");
        EditText spec = field("Mutaxassisligi");
        EditText phone = field("Telefon raqami");
        EditText clinic = field("Klinika nomi");

        form.addView(name);
        form.addView(spec);
        form.addView(phone);
        form.addView(clinic);

        new AlertDialog.Builder(this)
            .setTitle("Shifokor qo‘shish: " + selectedArea)
            .setView(form)
            .setPositiveButton("Saqlash", (d,w) -> {
                if (name.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this, "Ismni kiriting", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    JSONObject doc = new JSONObject();
                    doc.put("name", name.getText().toString());
                    doc.put("spec", spec.getText().toString());
                    doc.put("phone", phone.getText().toString());
                    doc.put("clinic", clinic.getText().toString());
                    doc.put("area", selectedArea);

                    JSONArray list = getDoctors();
                    list.put(doc);
                    prefs.edit().putString("doctors", list.toString()).apply();

                    Toast.makeText(this, "Shifokor saqlandi", Toast.LENGTH_SHORT).show();
                    showDoctors();
                } catch (Exception e) {
                    Toast.makeText(this, "Xatolik yuz berdi", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Bekor qilish", null)
            .show();
    }

    EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        return e;
    }

    void showDoctors() {
        setup("Shifokorlar — " + selectedArea);
        btn("+ Yangi shifokor", this::addDoctor);

        JSONArray list = getDoctors();
        boolean found = false;

        for (int i = 0; i < list.length(); i++) {
            JSONObject doc = list.optJSONObject(i);
            if (doc == null || !selectedArea.equals(doc.optString("area"))) continue;
            found = true;

            TextView item = new TextView(this);
            item.setText(
                "\n" + doc.optString("name") +
                "\nMutaxassislik: " + doc.optString("spec") +
                "\nTelefon: " + doc.optString("phone") +
                "\nKlinika: " + doc.optString("clinic") + "\n"
            );
            item.setTextSize(16);
            item.setPadding(12,12,12,12);
            layout.addView(item);

            final int index = i;
            btn("Tashrif yozish", () -> addVisit(doc.optString("name")));
            btn("O‘chirish: " + doc.optString("name"), () -> {
                new AlertDialog.Builder(this)
                    .setMessage("Shifokorni o‘chirasizmi?")
                    .setPositiveButton("Ha", (a,b) -> {
                        JSONArray updated = getDoctors();
                        JSONArray result = new JSONArray();
                        for (int j = 0; j < updated.length(); j++) {
                            if (j != index) result.put(updated.optJSONObject(j));
                        }
                        prefs.edit().putString("doctors", result.toString()).apply();
                        showDoctors();
                    })
                    .setNegativeButton("Yo‘q", null).show();
            });
        }

        if (!found) {
            TextView empty = new TextView(this);
            empty.setText("Bu hududda shifokorlar hali kiritilmagan.");
            layout.addView(empty);
        }

        btn("Bosh sahifa", this::showHome);
    }

    void addVisit(String doctor) {
        EditText note = field("Suhbat va tashrif natijasi");
        new AlertDialog.Builder(this)
            .setTitle(doctor + " — tashrif")
            .setView(note)
            .setPositiveButton("Saqlash", (d,w) -> {
                try {
                    JSONArray visits;
                    try {
                        visits = new JSONArray(prefs.getString("visits","[]"));
                    } catch (Exception e) {
                        visits = new JSONArray();
                    }

                    JSONObject visit = new JSONObject();
                    visit.put("doctor", doctor);
                    visit.put("area", selectedArea);
                    visit.put("note", note.getText().toString());
                    visit.put("date", java.text.DateFormat.getDateTimeInstance().format(new java.util.Date()));
                    visits.put(visit);
                    prefs.edit().putString("visits", visits.toString()).apply();
                    Toast.makeText(this, "Tashrif saqlandi", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {}
            })
            .setNegativeButton("Bekor qilish", null).show();
    }

    void showVisits() {
        setup("Tashriflar tarixi");
        try {
            JSONArray visits = new JSONArray(prefs.getString("visits","[]"));
            for (int i = visits.length()-1; i >= 0; i--) {
                JSONObject v = visits.getJSONObject(i);
                TextView item = new TextView(this);
                item.setText("\n" + v.optString("date") +
                    "\n" + v.optString("doctor") +
                    "\n" + v.optString("area") +
                    "\n" + v.optString("note") + "\n");
                item.setTextSize(16);
                layout.addView(item);
            }
        } catch (Exception e) {}
        btn("Bosh sahifa", this::showHome);
    }

    void showProducts() {
        setup("Amare Pharmco mahsulotlari");
        String[] products = {
            "Amareyod", "Sinbotik", "Reproduktol",
            "Dolmasto", "Fersikard", "Aratro 200"
        };
        for (String p : products) {
            TextView t = new TextView(this);
            t.setText(p);
            t.setTextSize(18);
            t.setPadding(10,15,10,15);
            layout.addView(t);
        }
        btn("Bosh sahifa", this::showHome);
    }
}
