package com.laborator10;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.TextView;

public class SetariText {

    public static void aplica(Context context, TextView textView) {

        SharedPreferences sp =
                context.getSharedPreferences("setari", Context.MODE_PRIVATE);

        int dimensiune = sp.getInt("dimensiune", 16);
        String culoare = sp.getString("culoare", "Negru");

        textView.setTextSize(dimensiune);

        switch (culoare) {
            case "NEGRU":
                textView.setTextColor(Color.BLACK);
                break;

            case "ROSU":
                textView.setTextColor(Color.RED);
                break;

            case "ALBASTRU":
                textView.setTextColor(Color.BLUE);
                break;

            case "VERDE":
                textView.setTextColor(Color.GREEN);
                break;
        }
    }
}