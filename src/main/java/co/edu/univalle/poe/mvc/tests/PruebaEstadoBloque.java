package co.edu.univalle.poe.mvc.tests;

import co.edu.univalle.poe.mvc.model.MEstadoBloque;

public class PruebaEstadoBloque {
    public void ejecutar() {
        // Obtenemos un arreglo con los 3 estados del enum
        MEstadoBloque[] estados = MEstadoBloque.values();

        // Recorremos el arreglo de estados
        for (MEstadoBloque estado : estados) {
            String nombre = estado.name();

            String informacion = "Estado: " + nombre;
            System.out.println(informacion);
        }
    }
}