package com.example.feedback01;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;

/**
 * Implementamos un adaptador personalizado para la lista de recetas (ListView).
 * que se encargará de tomar los datos de la lista de recetas y convertirlos en vistas (layouts)
 * para poder mostrarlos en la pantalla.
 */
public class RecipeAdapter extends ArrayAdapter<Recipe> {

    /**
     * Constructor del adaptador.
     * Recibimo como parámetro un contexto y una lista de recetas.
     */
    public RecipeAdapter(Context context, ArrayList<Recipe> recipes) {
        // Llamamos al constructor de la clase padre (ArrayAdapter).
        // Con el 0 indica que no estamos usando un layout de Android por defecto, sino uno personalizado.
        super(context, 0, recipes);
    }

    /**
     * Creamos el metodo getView.
     * Llamamos a este metodo para crear su vista de cada elemento de la lista.
     * position, La posición del elemento en la lista de datos.
     * convertView, Reutilizamos la vista antigua, si es posible. Si no, creamos una nueva.
     * parent, Es el ViewGroup padre al que esta vista será añadida (la ListView).
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Obtenemos el objeto Recipe correspondiente a esta posición.
        Recipe recipe = getItem(position);

        // Comprobamos si se está reutilizando una vista. Si no, inflamos una nueva.
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_recipe, parent, false);
        }

        // Buscamos y vinculamos los componentes de la interfaz de usuario dentro del layout de la vista.
        TextView tvName = convertView.findViewById(R.id.recipe_name);
        ImageView ivImage = convertView.findViewById(R.id.recipe_image);
        TextView tvVegetarian = convertView.findViewById(R.id.vegetarian_tag);

        // Asignamos los datos de la receta a los componentes de la interfaz.
        tvName.setText(recipe.getName());

        // Visibilidad de la etiqueta "Vegetariana".
        if (recipe.isVegetarian()) {
            tvVegetarian.setVisibility(View.VISIBLE); // Si es vegetariana, mostramos la etiqueta.
        } else {
            tvVegetarian.setVisibility(View.GONE); // Si no, la ocultamos.
        }

        // Obtenemos la ruta de la imagen.
        String imagePath = recipe.getImagePath();

        // Intentamos cargar la imagen, con un try-catch por si hay un error.
        try {
            if (imagePath != null && !imagePath.isEmpty()) {
                // Comprobamos si la ruta es una URI de la galería de Android.
                if (imagePath.startsWith("content://")) {
                    // Si es una URI, la cargamos directamente.
                    ivImage.setImageURI(Uri.parse(imagePath));
                } else {
                    // Si no, asumimos que es un nombre de recurso drawable y lo buscamos en los recursos del proyecto.
                    // Con getContext().getPackageName() obtenemos el nombre del paquete del proyecto.
                    int imageResource = getContext().getResources().getIdentifier(imagePath, "drawable", getContext().getPackageName());
                    if (imageResource != 0) {
                        // Si el recurso existe, lo mostramos.
                        ivImage.setImageResource(imageResource);
                    } else {
                        // Caso contrario, mostramos una imagen por defecto.
                        ivImage.setImageResource(R.mipmap.ic_launcher);
                    }
                }
            } else {
                // Y si la ruta de la imagen está vacía, también mostramos una imagen por defecto.
                ivImage.setImageResource(R.mipmap.ic_launcher);
            }
        } catch (Exception e) {
            ivImage.setImageResource(R.mipmap.ic_launcher);
            Log.e("RecipeAdapter", "Error al cargar la imagen para la ruta: " + imagePath, e);
        }

        // Devolvemos la vista completa para ser mostrada.
        return convertView;
    }
}
