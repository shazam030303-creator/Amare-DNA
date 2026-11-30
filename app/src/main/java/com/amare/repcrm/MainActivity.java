
package com.amare.repcrm;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.View;

public class MainActivity extends Activity {

    String[] hududlar = {
        "Qo‘qon", "Uchko‘prik", "Buvayda", "Dang‘ara",
        "O‘zbekiston tumani", "Bag‘dod", "Furqat", "Yaypan"
    };

    LinearLayout mainLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(30, 30, 30, 30);
        mainLayout.setBackgroundColor(Color.rgb(245, 247, 250));

        scroll.addView(mainLayout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("AMARE PHARMCO");
        title.setTextSize(26);
        title.setTextColor(Color.rgb(20, 75, 110));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 10);
        mainLayout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Tibbiy vakil CRM tizimi");
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(Color.DKGRAY);
        mainLayout.addView(subtitle);

        addButton("HUDUDLAR", "Hududlar bo‘limi");
        for (String hudud : hududlar) {
            addButton(hudud, hudud);
        }

        addButton("SHIFOKORLAR", "Shifokorlar");
        addButton("TASHRIFLAR TARIXI", "Tashriflar tarixi");
        addButton("MAHSULOTLAR VA NARXLAR", "Mahsulotlar va narxlar");
        addButton("ESLATMALAR", "Eslatmalar");
        addButton("ZAXIRA VA BAZA", "Zaxira va baza");
    }

    void addButton(String text, String message) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(15);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
        params.setMargins(0, 10, 0, 5);

        mainLayout.addView(button, params);

        button.setOnClickListener(v ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        );
    }
}
