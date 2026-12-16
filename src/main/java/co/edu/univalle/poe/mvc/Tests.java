package co.edu.univalle.poe.mvc;

import co.edu.univalle.poe.mvc.tests.*;

/**
 * Pruebas rápidas por consola (sin interfaz gráfica).
 * Las pruebas completas, incluidas las de la interfaz, se ejecutan con: ./mvnw test
 */
public class Tests {
    public static void main(String[] args) throws Exception {
        System.out.println("=== Prueba Nivel Dificultad ===");
        new PruebaNivelDificultad().ejecutar();

        System.out.println("\n=== Prueba Estado Bloque ===");
        new PruebaEstadoBloque().ejecutar();

        System.out.println("\n=== Prueba Bloque ===");
        new PruebaBloque().ejecutar();

        System.out.println("\n=== Prueba Resultado Jugada ===");
        new PruebaResultadoJugada().ejecutar();

        System.out.println("\n=== Prueba Juego Memoria ===");
        new PruebaJuegoMemoria().ejecutar();

        System.out.println("\n=== Prueba Persistencia ===");
        new PruebaPersistencia().ejecutar();
    }
}
