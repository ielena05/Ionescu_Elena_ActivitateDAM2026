package com.laborator9;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddActivity extends AppCompatActivity {
    private static final String APIKEY= "";
    private EditText numeOras;
    private Button btnApi;
    private final ExecutorService executor= Executors.newSingleThreadExecutor();
    private final Handler handler= new Handler(Looper.getMainLooper());
    private TextView textView;
    private Spinner spinner;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        numeOras = findViewById(R.id.editNumeOrasId);
        textView= findViewById(R.id.tvAfisareCodId);
        spinner= findViewById(R.id.spinnerZileId);
        String[] zile = {"1 zi", "5 zile"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                zile
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
        btnApi = findViewById(R.id.btnAPIId);
        btnApi.setOnClickListener(view -> {
            String oras = numeOras.getText().toString().trim();

            if (oras.isEmpty()) {
                numeOras.setError("Introduceti numele orasului!");
            } else {
                cautaOras(oras);
            }

        });
    }

        private void cautaOras(String numeOras) {
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    String link = "https://dataservice.accuweather.com/locations/v1/cities/search?apikey=" + APIKEY + "&q=" + numeOras;
                    try {
                        URL url = new URL(link);
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.setRequestMethod("GET");
                        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        StringBuilder builder = new StringBuilder("");
                        String linie;
                        while ((linie = reader.readLine()) != null) {
                            builder.append(linie);
                        }
                        JSONArray jsonArray = new JSONArray(builder.toString());
                        JSONObject jsonObject = jsonArray.getJSONObject(0);
                        String cheieOras = jsonObject.getString("Key");
                        handler.post(() -> {
                            Toast.makeText(AddActivity.this, "cheieOras : " + cheieOras, Toast.LENGTH_LONG).show();
                            textView.setText("Oras : " + numeOras +
                                    "\nCod oras : " + cheieOras);
                            cautaTemperatura(cheieOras);

                        });

                    } catch (ProtocolException e) {
                        throw new RuntimeException(e);
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }


                }
            });
        }
                private void cautaTemperatura(String cheieOras) {
                    String optiune = spinner.getSelectedItem().toString();

                    String perioada;

                    if (optiune.equals("1 zi")) {
                        perioada = "1day";
                    } else {
                        perioada = "5day";
                    }
                    executor.execute(new Runnable() {

                        @Override
                        public void run() {
                            String link = "https://dataservice.accuweather.com/forecasts/v1/daily/1day/"
                                    +perioada + "/"
                                    + cheieOras + "?apikey=" + APIKEY + "&metric=true";

                            try {
                                URL url = new URL(link);
                                HttpURLConnection connection =
                                        (HttpURLConnection) url.openConnection();

                                connection.setRequestMethod("GET");
                                int codRaspuns = connection.getResponseCode();

                                if (codRaspuns != 200) {
                                    throw new IOException("Cod HTTP: " + codRaspuns);
                                }

                                BufferedReader reader = new BufferedReader(
                                        new InputStreamReader(connection.getInputStream()));

                                StringBuilder builder = new StringBuilder("");
                                String linie;

                                while ((linie = reader.readLine()) != null) {
                                    builder.append(linie);
                                }

                                reader.close();
                                connection.disconnect();

                                JSONObject jsonObject = new JSONObject(builder.toString());

                                JSONArray dailyForecasts =
                                        jsonObject.getJSONArray("DailyForecasts");

                                StringBuilder rezultat = new StringBuilder();

                                for (int i = 0; i < dailyForecasts.length(); i++) {

                                    JSONObject zi = dailyForecasts.getJSONObject(i);

                                    JSONObject temperatura = zi.getJSONObject("Temperature");

                                    JSONObject minimum = temperatura.getJSONObject("Minimum");
                                    JSONObject maximum = temperatura.getJSONObject("Maximum");

                                    double tempMin = minimum.getDouble("Value");
                                    double tempMax = maximum.getDouble("Value");

                                    rezultat.append("\n\nZiua " + (i + 1));
                                    rezultat.append("\nTemperatura minima: " + tempMin + " °C");
                                    rezultat.append("\nTemperatura maxima: " + tempMax + " °C");
                                }

                                handler.post(() -> {
                                    textView.append(rezultat.toString());
                                });

                            } catch (IOException | JSONException e) {
                                handler.post(() -> {
                                    Toast.makeText(
                                            AddActivity.this,
                                            "Eroare: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                });
                            }
                        }
                    });
                }

}