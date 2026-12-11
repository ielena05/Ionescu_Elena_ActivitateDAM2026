package com.laborator10;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class FavoriteActivity extends AppCompatActivity {
    private ListView favorite;
    private ArrayList<String> listaFavorite = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorite);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        favorite= findViewById(R.id.lvFavorite);

        SharedPreferences sp;
        sp = getSharedPreferences("sharedPref", MODE_PRIVATE);
        Toast.makeText(this, sp.getAll().toString(),
                Toast.LENGTH_LONG).show();

        int nr = sp.getInt("nrFavorite", 0);
        //Toast.makeText(this, "Numar favorite: " + nr,
         //       Toast.LENGTH_LONG).show();

        for (int i = 0; i < nr; i++) {
            String televizor = sp.getString("televizor" + i, "nu exista tv" + i);
            listaFavorite.add(televizor);
            Log.d("Favorite", "Televizor " + i + ": " + televizor);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                listaFavorite
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {

                TextView text = (TextView) super.getView(
                        position, convertView, parent);

                SetariText.aplica(FavoriteActivity.this, text);

                return text;
            }
        };

        favorite.setAdapter(adapter);

        favorite.setAdapter(adapter);
    }

}