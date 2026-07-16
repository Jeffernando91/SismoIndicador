package com.example.sismoindicador;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class SecondActivity extends AppCompatActivity {

    private TextView tvCiudadResultado;
    private TextView tvMagnitudResultado;
    private TextView tvResultadoSismo;
    private TextView tvDescripcion;

    private ProgressBar progressResultado;
    private Button btnNuevoRegistro;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        tvCiudadResultado = findViewById(
                R.id.tvCiudadResultado
        );

        tvMagnitudResultado = findViewById(
                R.id.tvMagnitudResultado
        );

        tvResultadoSismo = findViewById(
                R.id.tvResultadoSismo
        );

        tvDescripcion = findViewById(
                R.id.tvDescripcion
        );

        progressResultado = findViewById(
                R.id.progressResultado
        );

        btnNuevoRegistro = findViewById(
                R.id.btnNuevoRegistro
        );

        db = FirebaseFirestore.getInstance();

        consultarResultadoFirebase();

        btnNuevoRegistro.setOnClickListener(view -> {
            finish();
        });
    }

    private void consultarResultadoFirebase() {

        progressResultado.setVisibility(View.VISIBLE);
        tvResultadoSismo.setText("Consultando...");

        db.collection("sismos")
                .document("ultimoRegistro")
                .get()
                .addOnSuccessListener(documento -> {

                    progressResultado.setVisibility(View.GONE);

                    if (!documento.exists()) {

                        tvCiudadResultado.setText(
                                "No existe una ciudad registrada"
                        );

                        tvMagnitudResultado.setText("");

                        tvResultadoSismo.setText(
                                "Sin resultados"
                        );

                        tvDescripcion.setText(
                                "Todavía no se ha guardado una magnitud"
                        );

                        return;
                    }

                    String ciudad = documento.getString(
                            "02_Ciudad"
                    );

                    Double magnitud = documento.getDouble(
                            "03_Magnitud"
                    );

                    String resultado = documento.getString(
                            "04_Resultado"
                    );

                    if (ciudad == null) {
                        ciudad = "Ciudad no registrada";
                    }

                    if (magnitud == null) {
                        magnitud = 0.0;
                    }

                    if (resultado == null) {
                        resultado = "Sin información";
                    }

                    tvCiudadResultado.setText(
                            "Ciudad: " + ciudad
                    );

                    tvMagnitudResultado.setText(
                            "Magnitud: " + magnitud
                    );

                    tvResultadoSismo.setText(resultado);

                    tvDescripcion.setText(
                            "La magnitud " + magnitud +
                                    " indica un " + resultado
                    );
                })
                .addOnFailureListener(error -> {

                    progressResultado.setVisibility(View.GONE);

                    tvCiudadResultado.setText("");
                    tvMagnitudResultado.setText("");

                    tvResultadoSismo.setText("Error");

                    tvDescripcion.setText(
                            "No se pudo consultar Firebase"
                    );

                    Toast.makeText(
                            SecondActivity.this,
                            "Error: " + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}