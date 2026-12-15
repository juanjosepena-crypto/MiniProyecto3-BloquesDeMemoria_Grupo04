package co.edu.univalle.poe.mvc;

import co.edu.univalle.poe.mvc.tests.*;
import javafx.application.Application;

public class Tests {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Prueba Nivel Dificultad ===");
        PruebaNivelDificultad pruebaNivelDificultad = new PruebaNivelDificultad();
        pruebaNivelDificultad.ejecutar();

        System.out.println("\n=== Prueba Estado Bloque ===");
        PruebaEstadoBloque pruebaEstadoBloque = new PruebaEstadoBloque();
        pruebaEstadoBloque.ejecutar();

        System.out.println("\n=== Prueba Bloque ===");
        PruebaBloque pruebaBloque = new PruebaBloque();
        pruebaBloque.ejecutar();

        System.out.println("\n=== Prueba Resultado Jugada ===");
        PruebaResultadoJugada pruebaResultadoJugada = new PruebaResultadoJugada();
        pruebaResultadoJugada.ejecutar();

        System.out.println("\n=== Prueba Juego Memoria ==="); //Primero debe abrirse la ventana para evidenciar el cambio
        Application.launch(BloquesMemoriaApplication.class, args);
        Thread.sleep(5000);
        PruebaJuegoMemoria pruebaJuegoMemoria = new PruebaJuegoMemoria();
        pruebaJuegoMemoria.ejecutar();
        Thread.sleep(5000);

        System.out.println("\n=== Prueba Persistencia ===");
        PruebaPersistencia pruebaPersistencia = new PruebaPersistencia();
        pruebaResultadoJugada.ejecutar();
    }
}
