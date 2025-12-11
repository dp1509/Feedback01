package com.example.feedback01;

import android.provider.BaseColumns;

/**
 * Esta es nuestra Clase Contrato para la base de datos de las recetas.
 * Aquí definimos las constantes para las URIs, tablas y columnas de la base de datos.
 * Con esta clase nos aseguramos que los nombres de las columnas sean consistentes en toodo el código
 * y así evitar errores.
 */
public final class RecipeContract {

    // Creaamos un constructor privado para evitar que la clase sea instanciada accidentalmente.
    // Recordar que una clase de contrato no debe ser nunca un objeto.
    private RecipeContract() {}

    public static class RecipeEntry implements BaseColumns {
        public static final String TABLE_NAME = "recipe"; // Nombre de la tabla.

        // Nombres de las columnas de la tabla.
        public static final String COLUMN_NAME_NAME = "name";
        public static final String COLUMN_NAME_INGREDIENTS = "ingredients";
        public static final String COLUMN_NAME_STEPS = "steps";
        public static final String COLUMN_NAME_IMAGE_PATH = "image_path";
        public static final String COLUMN_NAME_IS_VEGETARIAN = "is_vegetarian";
    }
}
