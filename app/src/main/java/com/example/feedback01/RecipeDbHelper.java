package com.example.feedback01;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Con esta clase implementamos un ayudante para la gestión de la base de datos SQLite.
 * La clase se encargará de la creación de la base de datos, su actualización (cuando cambiemos la versión)
 * y de proporcionar una instancia de la base de datos a otras partes de la aplicación.
 */
public class RecipeDbHelper extends SQLiteOpenHelper {
    // Variable para almacenar la versión actual de la base de datos.
    // Si cambiamos la versión, se llamaremos al metodo onUpgrade().
    public static final int DATABASE_VERSION = 3;

    // Nombre del archivo de la base de datos en el dispositivo.
    public static final String DATABASE_NAME = "Recipes.db";

    // Sentencia SQL para crear la tabla de recetas.
    private static final String SQL_CREATE_ENTRIES = "CREATE TABLE " + RecipeContract.RecipeEntry.TABLE_NAME + " (" +
            RecipeContract.RecipeEntry._ID + " INTEGER PRIMARY KEY," +
            RecipeContract.RecipeEntry.COLUMN_NAME_NAME + " TEXT," +
            RecipeContract.RecipeEntry.COLUMN_NAME_INGREDIENTS + " TEXT," +
            RecipeContract.RecipeEntry.COLUMN_NAME_STEPS + " TEXT," +
            RecipeContract.RecipeEntry.COLUMN_NAME_IMAGE_PATH + " TEXT," +
            RecipeContract.RecipeEntry.COLUMN_NAME_IS_VEGETARIAN + " INTEGER)";

    // Sentencia SQL para borrar la tabla (la utilizamos en onUpgrade para empezar de cero).
    private static final String SQL_DELETE_ENTRIES = "DROP TABLE IF EXISTS " + RecipeContract.RecipeEntry.TABLE_NAME;


    /**
     * Constructor de la clase.
     */
    public RecipeDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Llamamos al metodo onCreate, una sola vez al crear la base de datos.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Ejecutamos la sentencia SQL para crear la tabla.
        db.execSQL(SQL_CREATE_ENTRIES);
        // Llamamos al metodo para insertar los datos iniciales.
        addInitialData(db);
    }

    /**
     * Creamos este metodo para actualizar el esquema de la base de datos.
     * cuando este cambia de versión (borrar toodo y empezar de nuevo)
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Borramos la tabla existente.
        db.execSQL(SQL_DELETE_ENTRIES);
        // Volvemos a llamar a onCreate para crear nuevamente la tabla (esquema y datos nuevos).
        onCreate(db);
    }

    /**
     * Este metodo nos ayudará a realizar un downgrade de la versión si fuese necesario.
     * Lo gestionamos igual que un upgrade.
     */
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }

    /**
     * Este es un metodo iniciador de datos, nos ayuda a insertar datos iniciales en la bd
     * para que no esté vacía al principio.
     */
    private void addInitialData(SQLiteDatabase db) {
        // La clase ContentValues nos permite crear un mapa de valores (columna -> valor).
        ContentValues values = new ContentValues();

        // Primera receta: Tortilla de Patatas
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_NAME, "Tortilla de Patatas");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_INGREDIENTS, "Patatas, Huevos, Sal, Aceite");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_STEPS, "Freir patatas, batir huevos, mezclar y cuajar.");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IMAGE_PATH, "img_tortilla"); // Referencia a nuestro recurso drawable
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IS_VEGETARIAN, 1); // 1 para true (vegetariana)
        db.insert(RecipeContract.RecipeEntry.TABLE_NAME, null, values);

        // Limpia el objeto para reutilizarlo.
        values.clear();

        // Segunda receta: Gazpacho
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_NAME, "Gazpacho");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_INGREDIENTS, "Tomates, Pepino, Pimiento, Ajo");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_STEPS, "Triturar todo y enfriar.");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IMAGE_PATH, "img_gazpacho");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IS_VEGETARIAN, 1);
        db.insert(RecipeContract.RecipeEntry.TABLE_NAME, null, values);

        values.clear();

        // Tercera receta: Pollo Asado
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_NAME, "Pollo Asado");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_INGREDIENTS, "Pollo, Ajo, Romero, Oregano, Sal, Pimienta, Comino y Vinagre.");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_STEPS, "Marinar el pollo, meter al horno y asar hasta que esté dorado.");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IMAGE_PATH, "img_pollo_asado");
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IS_VEGETARIAN, 0); // 0 para false (no vegetariana)
        db.insert(RecipeContract.RecipeEntry.TABLE_NAME, null, values);
    }
}
