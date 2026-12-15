package co.edu.univalle.poe.mvc.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/** Datos de una partida que se guardan en el archivo. Es una copia: no cambia si el juego continúa. */
public class MEstadoPartida implements Serializable {

    @Serial //Recomendación Editor Código
    private static final long serialVersionUID = 1L;

    private final MNivelDificultad nivel;
    private final MBloque[][] tablero;
    private final int parejasEncontradas;
    private final int intentos;

    public MEstadoPartida(MNivelDificultad nivel, MBloque[][] tablero, int parejasEncontradas, int intentos) {
        this.nivel = nivel;
        this.tablero = copiarTablero(tablero);
        this.parejasEncontradas = parejasEncontradas;
        this.intentos = intentos;
    }

    public MNivelDificultad getNivel() {
        return nivel;
    }

    public MBloque[][] getTableroCopia() {
        return copiarTablero(tablero);
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public int getIntentos() {
        return intentos;
    }

    /** Comprueba que los datos formen una partida posible; si no, lanza IllegalStateException. */
    public void validar() {
        exigir(nivel != null && tablero != null, "Faltan el nivel o el tablero.");
        exigir(tablero.length == nivel.getFilas(), "El tablero no corresponde al nivel.");

        Map<String, Integer> ocultos = new HashMap<>();
        Map<String, Integer> emparejados = new HashMap<>();
        for (int f = 0; f < tablero.length; f++) {
            exigir(tablero[f] != null && tablero[f].length == nivel.getColumnas(), "El tablero no corresponde al nivel.");
            for (int c = 0; c < tablero[f].length; c++) {
                MBloque bloque = tablero[f][c];
                exigir(bloque != null && bloque.getSimbolo() != null, "Hay un bloque incompleto.");
                exigir(bloque.getFila() == f && bloque.getColumna() == c, "Hay un bloque fuera de su posición.");
                exigir(bloque.estaOculto() || bloque.estaEmparejado(), "Hay un bloque con un estado no válido.");
                (bloque.estaOculto() ? ocultos : emparejados).merge(bloque.getSimbolo(), 1, Integer::sum);
            }
        }

        //Las dos apariciones de un símbolo deben tener el mismo estado
        exigir(ocultos.values().stream().allMatch(cantidad -> cantidad == 2)
                && emparejados.values().stream().allMatch(cantidad -> cantidad == 2)
                && ocultos.size() + emparejados.size() == nivel.getTotalParejas(), "Los símbolos no forman parejas.");
        exigir(parejasEncontradas == emparejados.size(), "Las parejas encontradas no coinciden con el tablero.");
        exigir(parejasEncontradas < nivel.getTotalParejas(), "La partida ya estaba terminada.");
        exigir(intentos >= parejasEncontradas, "El número de intentos no es válido.");
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalStateException(mensaje);
        }
    }

    private static MBloque[][] copiarTablero(MBloque[][] original) {
        MBloque[][] copia = new MBloque[original.length][];
        for (int f = 0; f < original.length; f++) {
            copia[f] = new MBloque[original[f].length];
            for (int c = 0; c < original[f].length; c++) {
                copia[f][c] = original[f][c].copiar();
            }
        }
        return copia;
    }
}
