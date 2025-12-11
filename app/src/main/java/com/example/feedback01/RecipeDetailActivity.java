package com.example.feedback01;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * Esta es la clase que contiene el nucleo de la aplicación.
 * La usaremos para crear una nueva receta como para editar una existente.
 */
public class RecipeDetailActivity extends AppCompatActivity {
    // Aignamos los códigos de solicitud para los resultados de actividades (seleccionar imagen y pedir permisos).
    private static final int OPEN_DOCUMENT_REQUEST_CODE = 2;
    private static final int STORAGE_PERMISSION_CODE = 102; // Utilizamos un código diferente a MainActivity para evitar conflictos.

    // Componentes de la interfaz de usuario.
    private EditText nameEditText, ingredientsEditText, stepsEditText;
    private CheckBox vegetarianCheckBox;
    private Button deleteButton;
    private ImageView recipeImageView;

    // Componentes de la base de datos.
    private RecipeDbHelper dbHelper;

    // Variables para gestionar el estado de la receta actual.
    private long currentRecipeId = -1; // -1 indica que es una receta nueva. Si tiene otro valor, será el ID de una receta existente.
    private String currentImagePath = ""; // Ruta de la imagen actual.

    /**
     * Nuestro metodo onCreate para crear la actividad.
     * savedInstanceState. Estado guardado de la instancia.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        dbHelper = new RecipeDbHelper(this);

        // Vinculamos las variables con los componentes de la interfaz definidos en el XML.
        nameEditText = findViewById(R.id.edit_text_recipe_name);
        ingredientsEditText = findViewById(R.id.edit_text_ingredients);
        stepsEditText = findViewById(R.id.edit_text_steps);
        vegetarianCheckBox = findViewById(R.id.checkbox_vegetarian);
        Button saveButton = findViewById(R.id.save_recipe_button);
        deleteButton = findViewById(R.id.delete_recipe_button);
        Button selectImageButton = findViewById(R.id.select_image_button);
        recipeImageView = findViewById(R.id.recipe_image_detail);

        // Configuramos la ActionBar para mostrar la flecha de "Atrás" (superior).
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            // Mostramos la flecha de "Atrás" para volver a la pantalla anterior.
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        // Comprobamos si se ha pasado un ID de receta a través del Intent.
        if (getIntent().hasExtra("RECIPE_ID")) {
            // --- MODO EDICIÓN ---
            currentRecipeId = getIntent().getLongExtra("RECIPE_ID", -1);
            if (actionBar != null) {
                actionBar.setTitle("Editar Receta");
            }
            loadRecipeData(); // Cargamos los datos de la receta existente.
            deleteButton.setVisibility(View.VISIBLE); // Hacemos visible el botón de eliminar.
        } else {
            // --- MODO CREACIÓN ---
            if (actionBar != null) {
                actionBar.setTitle("Añadir Receta");
            }
        }

        // Asignamos los listeners a los botones.
        saveButton.setOnClickListener(v -> saveRecipe());
        deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog());
        selectImageButton.setOnClickListener(v -> checkPermissionAndOpenGallery());
    }

    /**
     * Gestiona el clic en la flecha de "Atrás" de la ActionBar.
     * @return true siempre, para indicar que el evento ha sido gestionado.
     */
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed(); // Simula el comportamiento del botón "Atrás" del dispositivo.
        return true;
    }

    /**
     * Comprobamos si la aplicación tiene permiso para acceder a la galería y, si no, lo solicita.
     */
    private void checkPermissionAndOpenGallery() {
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, STORAGE_PERMISSION_CODE);
        } else {
            openGallery();
        }
    }

    /**
     * Gestionamos la respuesta del usuario a la solicitud de permisos.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openGallery(); // Si nos dan el permiso, abrimos la galería.
        } else {
            Toast.makeText(this, "Permiso denegado para acceder a la galería", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Lanzamos un Intent para abrir la galería del sistema y permitir al usuario elegir una imagen.
     */
    private void openGallery() {
        // Usamos el Intent ACTION_OPEN_DOCUMENT para obtener un permiso de acceso persistente a la imagen.
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, OPEN_DOCUMENT_REQUEST_CODE);
    }

    /**
     * Metodo que se ejecuta cuando la actividad de selección de imagen devuelve un resultado.
     * Es para mostrar la imagen seleccionada en la interfaz.
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OPEN_DOCUMENT_REQUEST_CODE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                // Obtenemos un permiso persistente para la URI de la imagen.
                final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                getContentResolver().takePersistableUriPermission(imageUri, takeFlags);

                currentImagePath = imageUri.toString(); // Guardamos la URI como un String.
                recipeImageView.setImageURI(imageUri); // Mostramos la imagen seleccionada.
            } catch (SecurityException e) {
                Log.e("RecipeDetailActivity", "No se pudo obtener el permiso persistente para la imagen.", e);
                Toast.makeText(this, "No se pudo guardar la imagen de forma permanente.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Metodo para cargar los datos de una receta existente desde la base de datos.
     */
    private void loadRecipeData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(RecipeContract.RecipeEntry.TABLE_NAME, null, RecipeContract.RecipeEntry._ID + " = ?", new String[]{String.valueOf(currentRecipeId)}, null, null, null)) {
            if (cursor.moveToFirst()) {
                // Rellenamos los campos de la interfaz con los datos de la base de datos.
                nameEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_NAME)));
                ingredientsEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_INGREDIENTS)));
                stepsEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_STEPS)));
                vegetarianCheckBox.setChecked(cursor.getInt(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_IS_VEGETARIAN)) == 1);
                currentImagePath = cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_IMAGE_PATH));

                // Cargamos la imagen, sea por un recurso drawable o una URI de la galería.
                if (currentImagePath != null && !currentImagePath.isEmpty()) {
                    try {
                        if (currentImagePath.startsWith("content://")) {
                            recipeImageView.setImageURI(Uri.parse(currentImagePath));
                        } else {
                            int imageResource = getResources().getIdentifier(currentImagePath, "drawable", getPackageName());
                            if (imageResource != 0) {
                                recipeImageView.setImageResource(imageResource);
                            }
                        }
                    } catch (Exception e) {
                        Log.e("RecipeDetailActivity", "Error al cargar la imagen desde la URI", e);
                        recipeImageView.setImageResource(R.mipmap.ic_launcher);
                    }
                }
            }
        }
        db.close();
    }

    /**
     * Guardamos la receta actual en la base de datos (creacion, edición, update).
     */
    private void saveRecipe() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        // Recoge los datos de los campos de la interfaz.
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_NAME, nameEditText.getText().toString());
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_INGREDIENTS, ingredientsEditText.getText().toString());
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_STEPS, stepsEditText.getText().toString());
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IS_VEGETARIAN, vegetarianCheckBox.isChecked() ? 1 : 0);
        values.put(RecipeContract.RecipeEntry.COLUMN_NAME_IMAGE_PATH, currentImagePath);

        // Seleccionamos el modo de operación: crear o actualizar.
        // Si currentRecipeId es -1, estamos creando una nueva receta.
        // Si no, estamos actualizando una receta existente.
        if (currentRecipeId == -1) {
            db.insert(RecipeContract.RecipeEntry.TABLE_NAME, null, values);
        } else {
            db.update(RecipeContract.RecipeEntry.TABLE_NAME, values, RecipeContract.RecipeEntry._ID + " = ?", new String[]{String.valueOf(currentRecipeId)});
        }

        db.close();
        finish(); // Cerranmos la actividad y volvemos a la lista principal.
    }

    /**
     * Mostramos un diálogo de confirmación antes de eliminar una receta.
     */
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Receta")
                .setMessage("¿Estás seguro de que quieres eliminar esta receta?")
                .setPositiveButton("Eliminar", (dialog, which) -> deleteRecipe())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Eliminamos la receta actual de la base de datos.
     */
    private void deleteRecipe() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(RecipeContract.RecipeEntry.TABLE_NAME, RecipeContract.RecipeEntry._ID + " = ?", new String[]{String.valueOf(currentRecipeId)});
        db.close();
        finish(); // Cerranmos la actividad y volvemos a la lista principal.
    }
}
