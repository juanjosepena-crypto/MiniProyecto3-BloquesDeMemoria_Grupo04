package co.edu.univalle.poe.mvc.tests;

import co.edu.univalle.poe.mvc.model.MBloque;
import co.edu.univalle.poe.mvc.model.MJuegoMemoria;
import co.edu.univalle.poe.mvc.model.MNivelDificultad;

public class PruebaJuegoMemoria {

    public void ejecutar(){
        // Creamos una partida de cada nivel y mostramos el tablero destapado
        for (MNivelDificultad nivel : MNivelDificultad.values()) {
            MJuegoMemoria mjuego = new MJuegoMemoria();
            mjuego.iniciarNuevaPartida(nivel);
            System.out.println(nivel + " (" + nivel.getFilas() + " x " + nivel.getColumnas() + "):");
            for (int f = 0; f < nivel.getFilas(); f++) {
                StringBuilder fila = new StringBuilder("  ");
                for (int c = 0; c < nivel.getColumnas(); c++) {
                    MBloque bloque = mjuego.getBloque(f, c);
                    fila.append(bloque.getSimbolo()).append(' ');
                }
                System.out.println(fila);
            }
        }
    }
}
