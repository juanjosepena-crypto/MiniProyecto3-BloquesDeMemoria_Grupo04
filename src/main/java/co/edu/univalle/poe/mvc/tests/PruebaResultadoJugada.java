package co.edu.univalle.poe.mvc.tests;

import co.edu.univalle.poe.mvc.model.MResultadoJugada;

public class PruebaResultadoJugada {
    public void ejecutar() {
        MResultadoJugada[] resultados = MResultadoJugada.values();

        // Recorremos el arreglo de estados
        for (MResultadoJugada resultado : resultados) {
            String res = resultado.name();

            String informacion = "Resultado: " + res;
            System.out.println(informacion);
        }
    }
}
