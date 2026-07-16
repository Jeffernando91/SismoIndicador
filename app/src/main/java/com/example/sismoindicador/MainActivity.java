package com.example.sismoindicador;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText etCiudad;
    private EditText etMagnitud;
    private TextView tvIndicador;
    private Button btnGrabarMagnitud;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCiudad = findViewById(R.id.etCiudad);
        etMagnitud = findViewById(R.id.etMagnitud);
        tvIndicador = findViewById(R.id.tvIndicador);

        btnGrabarMagnitud = findViewById(
                R.id.btnGrabarMagnitud
        );

        db = FirebaseFirestore.getInstance();

        btnGrabarMagnitud.setOnClickListener(view -> {
            evaluarYGuardarSismo();
        });
    }

    private void evaluarYGuardarSismo() {

        String ciudad = etCiudad.getText()
                .toString()
                .trim();

        String magnitudTexto = etMagnitud.getText()
                .toString()
                .trim()
                .replace(",", ".");

        if (ciudad.isEmpty()) {
            etCiudad.setError("Ingresa el nombre de la ciudad");
            etCiudad.requestFocus();
            return;
        }

        if (magnitudTexto.isEmpty()) {
            etMagnitud.setError("Ingresa la magnitud");
            etMagnitud.requestFocus();
            return;
        }

        double magnitud;

        try {
            magnitud = Double.parseDouble(magnitudTexto);
        } catch (NumberFormatException error) {
            etMagnitud.setError("Ingresa una magnitud válida");
            etMagnitud.requestFocus();
            return;
        }

        if (magnitud < 3.5) {
            etMagnitud.setError(
                    "La magnitud debe ser igual o mayor a 3.5"
            );
            etMagnitud.requestFocus();
            return;
        }

        String resultado;

        if (magnitud < 7.0) {
            resultado = "TEMBLOR";
        } else {
            resultado = "TERREMOTO";
        }

        tvIndicador.setText(
                "La magnitud " + magnitud +
                        " indica un " + resultado
        );

        Map<String, Object> datosSismo = new HashMap<>();

        datosSismo.put(
                "01_Fecha",
                FieldValue.serverTimestamp()
        );

        datosSismo.put(
                "02_Ciudad",
                ciudad
        );

        datosSismo.put(
                "03_Magnitud",
                magnitud
        );

        datosSismo.put(
                "04_Resultado",
                resultado
        );

        btnGrabarMagnitud.setEnabled(false);
        btnGrabarMagnitud.setText("Guardando...");

        db.collection("sismos")
                .document("ultimoRegistro")
                .set(datosSismo)
                .addOnSuccessListener(unused -> {

                    btnGrabarMagnitud.setEnabled(true);
                    btnGrabarMagnitud.setText(
                            "Grabar la magnitud"
                    );

                    Toast.makeText(
                            MainActivity.this,
                            "Magnitud guardada correctamente",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(
                            MainActivity.this,
                            SecondActivity.class
                    );

                    startActivity(intent);
                })
                .addOnFailureListener(error -> {

                    btnGrabarMagnitud.setEnabled(true);
                    btnGrabarMagnitud.setText(
                            "Grabar la magnitud"
                    );

                    Toast.makeText(
                            MainActivity.this,
                            "No se pudo guardar: "
                                    + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}