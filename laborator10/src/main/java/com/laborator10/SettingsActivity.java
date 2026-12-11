package com.laborator10;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {
    private EditText dimensiune;
    private Spinner spculoare;
    private Button btnSalveazaSetari;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dimensiune= findViewById(R.id.edDimeniuneId);
        spculoare= findViewById(R.id.spinnerCuloareId);
        btnSalveazaSetari= findViewById(R.id.btnSalveazaSetari);
        ArrayAdapter<Culoare> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                Culoare.values()
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spculoare.setAdapter(adapter);
        SharedPreferences sp = getSharedPreferences("setari", MODE_PRIVATE);

        int dimensiuneSalvata = sp.getInt("dimensiune", 16);
        dimensiune.setText(String.valueOf(dimensiuneSalvata));
        String culoareSalvata = sp.getString(
                "culoare", Culoare.values()[0].name());

        try {
            Culoare culoare = Culoare.valueOf(culoareSalvata);
            spculoare.setSelection(culoare.ordinal());
        } catch (IllegalArgumentException e) {
            spculoare.setSelection(0);
        }


        btnSalveazaSetari.setOnClickListener(v -> {

            if (dimensiune.getText().toString().isEmpty()) {
                dimensiune.setError("Introduceti dimensiunea!");
                return;
            }

            int Dimensiune = Integer.parseInt(
                    dimensiune.getText().toString());

            Culoare culoareSelectata = (Culoare) spculoare.getSelectedItem();

            SharedPreferences.Editor editor = sp.edit();

            editor.putInt("dimensiune", Dimensiune);
            editor.putString("culoare", culoareSelectata.name());

            editor.commit();

            Toast.makeText(this, "Setari salvate!",
                    Toast.LENGTH_SHORT).show();

            finish();
        });
    }
    @Override
    protected void onResume() {
        super.onResume();

        SetariText.aplica(this, dimensiune);
        SetariText.aplica(this, btnSalveazaSetari);
    }
}