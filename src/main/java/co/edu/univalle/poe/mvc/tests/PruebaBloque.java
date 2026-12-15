package co.edu.univalle.poe.mvc.tests;

import co.edu.univalle.poe.mvc.model.MBloque;
import co.edu.univalle.poe.mvc.model.MEstadoBloque;

public class PruebaBloque {
    public void ejecutar(){
        // Obtenemos un arreglo con las 3 dificultades del enum
        MBloque bloques = new MBloque(1,1,"?", MEstadoBloque.OCULTO);

        String informacion = "Símbolo: " + bloques.getSimbolo() + ", Fila: " + bloques.getFila() + ", Columna: " + bloques.getColumna() + ", Estado: " + bloques.getEstado();
        System.out.println(informacion);
    }
}