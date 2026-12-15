package co.edu.univalle.poe.mvc.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class MJuegoMemoria {
    private MNivelDificultad nivel;
    private MBloque[][] tablero;
    private int intentos;
    private int parejasEncontradas;

    private MBloque primerBloqueSeleccionado;
    private MBloque segundoBloqueSeleccionado;
    private boolean enPausa;
    private boolean partidaFinalizada;

    private static final List<String> SIMBOLOS_DISPONIBLES = List.of(
            "★", "♥", "♦", "♣", "♠", "☀",
            "☾", "♫", "✿", "☂", "⚓", "♞"
    );

    public void iniciarNuevaPartida (MNivelDificultad nivelSeleccionado){
        this.nivel = Objects.requireNonNull(nivelSeleccionado, "Debe seleccionar un nivel válido.");
        int totalParejas = nivel.getTotalParejas();

        List<String> simbolosMezclados = new ArrayList<>(nivel.getTotalBloques());
        for (int i = 0; i < totalParejas; i++) {
            String simbolo = SIMBOLOS_DISPONIBLES.get(i);
            simbolosMezclados.add(simbolo);
            simbolosMezclados.add(simbolo);
        }
        Collections.shuffle(simbolosMezclados);

        this.tablero = new MBloque[nivel.getFilas()] [nivel.getColumnas()];
        int indice = 0;
        for (int f = 0; f < nivel.getFilas(); f++) {
            for (int c = 0; c < nivel.getColumnas(); c++) {
                this.tablero[f][c] = new MBloque(f, c, simbolosMezclados.get(indice++));
            }
        }
        this.intentos = 0;
        this.parejasEncontradas = 0;
        this.primerBloqueSeleccionado = null;
        this.segundoBloqueSeleccionado = null;
        this.enPausa = false;
        this.partidaFinalizada = false;
    }
}
