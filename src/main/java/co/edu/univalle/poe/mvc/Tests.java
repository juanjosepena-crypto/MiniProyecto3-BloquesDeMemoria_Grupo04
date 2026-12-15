package co.edu.univalle.poe.mvc;

import co.edu.univalle.poe.mvc.tests.*;

public class Tests {
    public static void main(String[] args) {
        System.out.println("=== Prueba Nivel Dificultad ===");
        PruebaNivelDificultad pruebaNivelDificultad = new PruebaNivelDificultad();
        pruebaNivelDificultad.ejecutar();

        System.out.println("\n=== Prueba Estado Bloque ===");
        PruebaEstadoBloque pruebaEstadoBloque = new PruebaEstadoBloque();
        pruebaEstadoBloque.ejecutar();

        System.out.println("\n=== Prueba Bloque ===");
        PruebaBloque pruebaBloque = new PruebaBloque();
        pruebaBloque.ejecutar();
    }
}
