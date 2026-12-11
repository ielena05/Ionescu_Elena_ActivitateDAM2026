package com.laborator10;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;

public class ListActivity extends AppCompatActivity {
    private ListView listViewTelevizoare;
    private ArrayList<Televizor> listaTelevizor;
    private ArrayAdapter<Televizor> adapter;
    private Intent intent;
    private BazaDeDate bazaDeDate;
    private TelevizorDAO televizorDAO;
    private static final int REQUEST_CODE_EDIT=3;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list);
        bazaDeDate = Room.databaseBuilder(
                getApplicationContext(),
                BazaDeDate.class,
                "baza_televizoare"
        ).allowMainThreadQueries().build();

        televizorDAO = bazaDeDate.getTelevizorDAO();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listViewTelevizoare= findViewById(R.id.lvTelevizoareId);
        listaTelevizor = new ArrayList<>(televizorDAO.getAll());
        Toast.makeText(this,
                "Numar televizoare: " +
                        (listaTelevizor == null ? "null" : listaTelevizor.size()),
                Toast.LENGTH_LONG).show();
        if (listaTelevizor != null) {
            adapter = new ArrayAdapter<Televizor>(
                    this,
                    android.R.layout.simple_list_item_1,
                    listaTelevizor
            ) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {

                    TextView text = (TextView) super.getView(
                            position, convertView, parent);

                    SetariText.aplica(ListActivity.this, text);

                    return text;
                }
            };

            listViewTelevizoare.setAdapter(adapter);
            listViewTelevizoare.setOnItemClickListener((parent, view, position, id) -> {

                Televizor televizor = listaTelevizor.get(position);

                Intent intent = new Intent(this, AddActivity.class);

                intent.putExtra("televizorEdit", televizor);
                intent.putExtra("pozitie", position);

                startActivityForResult(intent, REQUEST_CODE_EDIT);

            });
            listViewTelevizoare.setOnItemLongClickListener((parent, view, position, id) -> {

                Televizor televizor = listaTelevizor.get(position);
                salveazaSharePreferences(televizor);

//                televizorDAO.delete(televizor);
//
//                listaTelevizor.clear();
//                listaTelevizor.addAll(televizorDAO.getAll());
//
//                adapter.notifyDataSetChanged();
//                Intent rezultat = new Intent();
//                rezultat.putExtra("listaTelevizoare", listaTelevizor);
//                setResult(RESULT_OK, rezultat);
//
                Toast.makeText(this,
                   "Televizor salvat cu succes!",
                        Toast.LENGTH_SHORT).show();

                return true;
            });


        }
    }

    public void salveazaSharePreferences(Televizor televizor) {
        SharedPreferences sp;
        sp = getSharedPreferences("sharedPref", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();

        int nr = sp.getInt("nrFavorite", 0);

        editor.putString("televizor" + nr, televizor.toString());
        editor.putInt("nrFavorite", nr + 1);

        //editor.putString("mesaj", "text salvat in preferinte");
        //editor.putInt("valoare", 321);
        editor.commit();
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_EDIT &&
                resultCode == RESULT_OK && data != null) {

            Televizor televizorModificat =
                    (Televizor) data.getSerializableExtra(AddActivity.ADD_TELEVIZOR);

            int pozitie = data.getIntExtra("pozitie", -1);

            if (televizorModificat != null &&
                    pozitie >= 0 && pozitie < listaTelevizor.size()) {

                televizorModificat.setId(listaTelevizor.get(pozitie).getId());

                televizorDAO.update(televizorModificat);

                listaTelevizor.clear();
                listaTelevizor.addAll(televizorDAO.getAll());

                adapter.notifyDataSetChanged();
            }
        }
    }
    @Override
    protected void onResume() {
        super.onResume();

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}