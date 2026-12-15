package co.edu.univalle.poe.mvc.tests;

import co.edu.univalle.poe.mvc.model.MNivelDificultad;

public class PruebaNivelDificultad {
    public void ejecutar() {
        // Obtenemos un arreglo con los 3 estados del enum
        MNivelDificultad[] dificultades = MNivelDificultad.values();

        // Recorremos el arreglo de estados
        for (MNivelDificultad dificultad : dificultades) {

            String informacion = "Dificultas: " + dificultad.getNombre() + ", Filas: " + dificultad.getFilas() + ", Columnas: "  + dificultad.getColumnas();
            System.out.println(informacion);
        }
    }
}