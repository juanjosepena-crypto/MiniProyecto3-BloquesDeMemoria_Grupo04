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

    private MResultadoJugada seleccionarBloque(int fila, int columna) {
        if (tablero[fila][columna] == null || enPausa || partidaFinalizada) {
            return MResultadoJugada.IGNORADA;
        } //Si no hay objeto tipo bloque en [fila][columna], o si juego está en pausa o finalizada, no hace nada

        if (fila < 0 || fila >= nivel.getFilas() || columna < 0 || columna >= nivel.getColumnas()) {
            return MResultadoJugada.IGNORADA;
        }//Si por alguna razón la fila o columna del objeto no está dentro del grid, lo ignora

        MBloque bloque = tablero[fila][columna];

        // Clic sobre un bloque ya volteado (mismo bloque) o ya emparejado no cuenta como jugada
        if (!bloque.estaOculto()) {
            return MResultadoJugada.IGNORADA;
        }

        // Caso 1: Selección del primer bloque del turno
        if (primerBloqueSeleccionado == null) {
            bloque.voltear();
            primerBloqueSeleccionado = bloque;
            return MResultadoJugada.PRIMER_BLOQUE_VOLTEADO;
        }

        // Caso 2: Selección del segundo bloque del turno
        bloque.voltear();
        segundoBloqueSeleccionado = bloque;
        intentos++;

        if (primerBloqueSeleccionado.getSimbolo().equals(segundoBloqueSeleccionado.getSimbolo())) {
            primerBloqueSeleccionado.emparejar();
            segundoBloqueSeleccionado.emparejar();
            parejasEncontradas++;
            primerBloqueSeleccionado = null;
            segundoBloqueSeleccionado = null;

            if (parejasEncontradas == nivel.getTotalParejas()) {
                partidaFinalizada = true;
                return MResultadoJugada.PARTIDA_COMPLETADA;
            }//Si una vez emparejado 2 bloques la cantidad de parejas encontradas es igual al total de parejas, Finaliza partida

            return MResultadoJugada.PAREJA_ENCONTRADA;
        }

        else {
            // Bloquea nuevas selecciones hasta que el controlador complete la pausa de 1 segundo
            enPausa = true;
            return MResultadoJugada.NO_COINCIDEN;
        }
    }

    public MNivelDificultad getNivel() {
        return nivel;
    }

    public MBloque getBloque(int fila, int columna) {
        return tablero[fila][columna];
    }

    public int getFilas() {
        return (nivel != null) ? nivel.getFilas() : 0;
    }

    public int getColumnas() {
        return (nivel != null) ? nivel.getColumnas() : 0;
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public int getTotalParejas() {
        return (nivel != null) ? nivel.getTotalParejas() : 0;
    }

    public boolean isEnPausa() {
        return enPausa;
    }

    public boolean isPartidaFinalizada() {
        return partidaFinalizada;
    }

}
