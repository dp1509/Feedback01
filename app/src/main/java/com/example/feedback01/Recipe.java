package com.example.feedback01;

/**
 * Implementamos esta clase con el Modelo (POJO - Plain Old Java Object) que representa una única receta.
 * Contiene todos los atributos de una receta y los métodos para acceder a ellos (getters y setters).
 */
public class Recipe {
    // Creamos algunos atributos que definen una receta.
    private long id; // Identificador único para la base de datos.
    private String name; // Nombre de la receta.
    private String ingredients; // Ingredientes de la receta.
    private String steps; // Pasos para preparar la receta.
    private String imagePath; // Ruta de la imagen asociada a la receta.
    private boolean isVegetarian; // Indica si la receta es vegetariana.

   // Contructor de la clase
    public Recipe(long id, String name, String ingredients, String steps, String imagePath, boolean isVegetarian) {
        this.id = id;
        this.name = name;
        this.ingredients = ingredients;
        this.steps = steps;
        this.imagePath = imagePath;
        this.isVegetarian = isVegetarian;
    }


    // Getters y setters públicos para obtener y establecer los valores de los atributos privados.

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getSteps() {
        return steps;
    }

    public void setSteps(String steps) {
        this.steps = steps;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isVegetarian() {
        return isVegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        isVegetarian = vegetarian;
    }
}
