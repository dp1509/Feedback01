package com.example.feedback01;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Esta es la clase Actividad de Bienvenida (Splash Screen).
 * Esta es la pantalla que se muestra al iniciar la aplicación.
 * y luego redirige automáticamente a la actividad principal (MainActivity).
 */
public class SplashActivity extends AppCompatActivity {

    // Asignamos la duración de la pantalla de bienvenida (2000 ms = 2 segundos).
    private static final int SPLASH_DISPLAY_LENGTH = 2000;

    /**
     * Nuestro metodo onCreate al crear la actividad.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Cargamos el layout de la actividad (activity_splash.xml) de la pantalla de bienvenida.
        setContentView(R.layout.activity_splash);

        // Usamos un Handler para ejecutar un bloque de código después de un retraso.
        // Esto permite que la pantalla de bienvenida sea visible durante el tiempo especificado.
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Creamos un Intent para iniciar la MainActivity.
                Intent mainIntent = new Intent(SplashActivity.this, MainActivity.class);
                // Iniciamos la actividad principal.
                startActivity(mainIntent);
                // Cerramos la SplashActivity para que el usuario no pueda volver a ella
                finish();
            }
        }, SPLASH_DISPLAY_LENGTH);
    }
}
