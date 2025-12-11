# Proyecto: Aplicación de Recetario de Cocina
**Autor:** David Peláez
**Asignatura:** Programación Dirigida por Eventos.

Este es un proyecto de desarrollo para dispositivos móviles Android que cumple con los requisitos indicados en el primer feedback de la asignatura.

## Descripción
La aplicación es un recetario de cocina personal. Permite a los usuarios gestionar sus propias recetas, almacenando el nombre, ingredientes, pasos de elaboración, categorización (vegetariana o no) y una fotografía del plato.
La persistencia de datos se realiza mediante una base de datos SQLite local.

## Requisitos Técnicos
* **API Mínima:** Android 7.0 (API 24) o superior.
* **Entorno de desarrollo:** Android Studio.

## Funcionalidades Implementadas
* **Gestión de Datos (CRUD):**
    * **Crear:** Formulario para añadir recetas con validación de permisos para la galería.
    * **Leer:** Lista principal (`ListView`) que muestra las recetas guardadas.
    * **Actualizar:** Edición completa de datos e imágenes de recetas existentes.
    * **Eliminar:** Borrado físico de la base de datos con confirmación mediante diálogo.

* **Interfaz de Usuario (UI):**
    * **Estructura:** La navegación se basa en 3 Activities: `SplashActivity` (Pantalla de carga), `MainActivity` (Listado) y `RecipeDetailActivity` (Detalle/Edición).
    * **Componentes:** Uso de `ImageView`, `TextView`, `EditText`, `Button`, `CheckBox` y `FloatingActionButton`.
    * **Diálogos:** Uso de `AlertDialog` para la información "Acerca de" y confirmaciones de seguridad (eliminación).

* **Persistencia y Multimedia:**
    * Base de datos **SQLite** personalizada (`RecipeDbHelper`).
    * Gestión de permisos en tiempo de ejecución para acceder a la galería de imágenes del dispositivo.

## Modo de Uso
1.  **Inicio:** Al abrir la aplicación, tras la pantalla de bienvenida, verás la lista de recetas. Si es la primera vez, se cargarán datos de ejemplo automáticamente.
2.  **Añadir:** Pulsa el botón flotante `+` . Rellena los datos y pulsa "Seleccionar Foto" para elegir una imagen de tu galería.
3.  **Editar:** Pulsa sobre cualquier receta de la lista para ver sus detalles y modificar cualquier campo.
4.  **Eliminar:** Dentro del detalle de una receta, usa el botón "Eliminar" (confirmando la acción) para borrarla definitivamente.

## Posibles Mejoras Futuras
* **Buscador y Filtros:** Implementar barra de búsqueda (SearchView) para filtrar por ingredientes o título.
* **Categorías Dinámicas:** Permitir crear categorías personalizadas (Postres, Carnes, etc.) más allá del check "Vegetariana".
* **Compartir:** Funcionalidad para compartir la receta (texto e imagen) a través de WhatsApp o Email.
* **Exportación:** Copia de seguridad de la base de datos a un archivo externo.