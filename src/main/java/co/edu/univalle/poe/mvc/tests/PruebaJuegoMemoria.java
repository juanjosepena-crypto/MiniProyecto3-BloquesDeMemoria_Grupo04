package co.edu.univalle.poe.mvc.tests;

import co.edu.univalle.poe.mvc.model.MJuegoMemoria;
import co.edu.univalle.poe.mvc.model.MNivelDificultad;

public class PruebaJuegoMemoria {

    public void ejecutar(){
        // Probamos a crear una partida con ciertos valores predeterminados
        MJuegoMemoria mjuego = new MJuegoMemoria();
        mjuego.iniciarNuevaPartida(MNivelDificultad.AVANZADO);

    }
}
