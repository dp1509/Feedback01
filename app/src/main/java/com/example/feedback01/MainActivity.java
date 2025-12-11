package com.example.feedback01;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

/**
 * Actividad Principal: Aquí mostramos la lista de recetas.
 * Esta es la pantalla de inicio de la aplicación después de la pantalla de bienvenida.
 */
public class MainActivity extends AppCompatActivity {

    // Código de solicitud para el permiso de almacenamiento.
    private static final int STORAGE_PERMISSION_CODE = 101;

    // Componentes de la base de datos y la interfaz
    private RecipeDbHelper dbHelper; // Se implementa un ayudante para interactuar con la base de datos.
    private ListView recipeListView; // ListView que muestra las recetas.
    private RecipeAdapter adapter; // El adaptador que conecta los datos con la ListView.
    private ArrayList<Recipe> recipeList; // La lista de objetos Recipe que se mostrará.

    /**
     * Metodo onCreate.
     * Aquí se inicializan la interfaz de usuario y los componentes principales.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Se carga el layout (diseño) de la actividad desde activity_main.xml
        setContentView(R.layout.activity_main);

/*        // Configuramos la Toolbar personalizada como la ActionBar de la actividad.
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);*/

        // Establecemos el título de la ActionBar.
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setTitle("Mi Recetario");
        }

        // Inicializamos el ayudante de la base de datos.
        dbHelper = new RecipeDbHelper(this);

        // Vinculamos los componentes de la interfaz de usuario con las variables.
        recipeListView = findViewById(R.id.recipe_list_view);
        TextView emptyView = findViewById(R.id.empty_view);
        // Aquí asignamos la vista de "estado vacío" a la ListView para que se muestre cuando no hay datos.
        recipeListView.setEmptyView(emptyView);

        // Inicializamos la lista de recetas y el adaptador.
        recipeList = new ArrayList<>();
        adapter = new RecipeAdapter(this, recipeList);
        // Asignamos el adaptador a la ListView.
        recipeListView.setAdapter(adapter);

        // Definimos la acción de hacer clic en un elemento de la lista.
        recipeListView.setOnItemClickListener((parent, view, position, id) -> {
            // Obtenemos la receta seleccionada.
            Recipe selectedRecipe = recipeList.get(position);
            // Creamos un Intent para abrir la pantalla de detalle.
            Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
            // Pasamos el ID de la receta a la siguiente actividad para que sepa qué mostrar.
            intent.putExtra("RECIPE_ID", selectedRecipe.getId());
            startActivity(intent);
        });

        // Configuramos el botón flotante de agregar receta.
        FloatingActionButton fab = findViewById(R.id.fab_add_recipe);
        fab.setOnClickListener(view -> {
            // Al hacer clic, abrimos la pantalla de detalle para crear una nueva receta.
            Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
            startActivity(intent);
        });

        // Comprobamos si la aplicación tiene permisos para acceder al almacenamiento. Si no los tiene, los solicita.
        checkPermissionAndLoadData();
    }

    /**
     * Comprobamos si la aplicación tiene los permisos de almacenamiento y, si se conceden, carga los datos.
     */
    private void checkPermissionAndLoadData() {
        // Determinamos qué permiso solicitar según la versión de Android.
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES; // Permiso para Android 13 y superior.
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE; // Permiso para versiones anteriores.
        }

        // Si el permiso no está concedido, solicitamos el permiso al usuario
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, STORAGE_PERMISSION_CODE);
        } else {
            // Si ya está concedido, carga las recetas de la base de datos.
            loadRecipesFromDb();
        }
    }


    /**
     * Metodo que se ejecutará cuando el usuario responda a la solicitud de permisos.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // Comprobamos si el resultado corresponde a nuestra solicitud de permiso de almacenamiento.
        if (requestCode == STORAGE_PERMISSION_CODE) {
            // Si el permiso fue concedido, cargamos las recetas.
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadRecipesFromDb();
            } else { // Si el permiso fue denegado, mostramos un mensaje y cargamos los datos de todas formas.
                     // El adaptador se encargará de mostrar imágenes por defecto.
                Toast.makeText(this, "Permiso denegado. Las imágenes no se cargarán.", Toast.LENGTH_LONG).show();
                loadRecipesFromDb();
            }
        }
    }

    /**
     * onResume, lo ejecutamos cuando la actividad vuelve a ser visible para el usuario.
     * Refresca la lista de recetas para mostrar los cambios recientes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        // Determinamos qué permiso es necesario según la versión de Android.
        String permission = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ? Manifest.permission.READ_MEDIA_IMAGES : Manifest.permission.READ_EXTERNAL_STORAGE;
        // Solo recargamos los datos si el permiso está concedido para evitar errores.
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            loadRecipesFromDb();
        }
    }

    /**
     * Metodo para cargar todas las recetas desde la base de datos SQLite y actualizar la lista creada.
     */
    private void loadRecipesFromDb() {
        // Obtememos una instancia de la base de datos en modo lectura.
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Ejecutamos una consulta para obtener todas las filas de la tabla de recetas.
        Cursor cursor = db.query(RecipeContract.RecipeEntry.TABLE_NAME, null, null, null, null, null, null);

        // Limpiamos la lista actual para evitar duplicados.
        recipeList.clear();

        // Iteramos sobre cada fila del resultado de la consulta.
        while (cursor.moveToNext()) {
            // Extraemos los datos de cada columna.
            long recipeId = cursor.getLong(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_NAME));
            String ingredients = cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_INGREDIENTS));
            String steps = cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_STEPS));
            String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_IMAGE_PATH));
            boolean isVegetarian = cursor.getInt(cursor.getColumnIndexOrThrow(RecipeContract.RecipeEntry.COLUMN_NAME_IS_VEGETARIAN)) == 1;
            // Y creamos un nuevo objeto Recipe y lo añadimos a la lista.
            recipeList.add(new Recipe(recipeId, name, ingredients, steps, imagePath, isVegetarian));
        }
        // Cerramos el cursor y la base de datos para liberar recursos.
        cursor.close();
        db.close();

        // Ahora notioficamos al adaptador, que los datos han cambiado para que haga un refresh de la lista.
        adapter.notifyDataSetChanged();
    }


    /**
     * Metodo para crear el menú de opciones en la ActionBar.
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflamos el menú desde el archivo de recursos main_menu.xml.
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }


    /**
     * Metodo para gestionar los clics en los elementos del menú de opciones.
     * Gestiona los clics en los elementos del menú de opciones.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Comprobamos qué elemento del menú se ha pulsado.
        if (item.getItemId() == R.id.action_about) {
            // Si es "Acerca de", creamos y mostramos el diálogo con la información.
            new AlertDialog.Builder(this)
                    .setTitle("Acerca de")
                    .setMessage("Aplicación de Recetas de Cocina\n\nDesarrollada por: David Peláez")
                    .setPositiveButton("Cerrar", null)
                    .show();
            return true;
        }
        // Caso contrario, dejamos que el sistema gestione el clic.
        return super.onOptionsItemSelected(item);
    }
}
