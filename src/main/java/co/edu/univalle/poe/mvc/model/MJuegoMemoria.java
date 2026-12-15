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

    /** Voltea el bloque indicado y, si es el segundo del turno, lo compara con el primero. */
    public MResultadoJugada seleccionarBloque(int fila, int columna) {
        if (tablero == null || enPausa || partidaFinalizada) {
            return MResultadoJugada.IGNORADA;
        }

        MBloque bloque = tablero[fila][columna];
        if (!bloque.estaOculto()) { //Es el mismo bloque del turno o uno ya emparejado
            return MResultadoJugada.IGNORADA;
        }

        bloque.voltear();
        if (primerBloqueSeleccionado == null) {
            primerBloqueSeleccionado = bloque;
            return MResultadoJugada.PRIMER_BLOQUE_VOLTEADO;
        }

        segundoBloqueSeleccionado = bloque;
        intentos++; //Un intento son dos bloques volteados
        if (!primerBloqueSeleccionado.getSimbolo().equals(segundoBloqueSeleccionado.getSimbolo())) {
            enPausa = true; //Quedan visibles hasta que se llame a finalizarPausaDesacierto()
            return MResultadoJugada.NO_COINCIDEN;
        }

        primerBloqueSeleccionado.emparejar();
        segundoBloqueSeleccionado.emparejar();
        parejasEncontradas++;
        limpiarSeleccion();

        if (parejasEncontradas == nivel.getTotalParejas()) {
            partidaFinalizada = true;
            return MResultadoJugada.PARTIDA_COMPLETADA;
        }
        return MResultadoJugada.PAREJA_ENCONTRADA;
    }

    /** Oculta los dos bloques que no coincidieron y permite iniciar otro intento. */
    public void finalizarPausaDesacierto() {
        if (!enPausa) {
            return;
        }
        primerBloqueSeleccionado.ocultar();
        segundoBloqueSeleccionado.ocultar();
        limpiarSeleccion();
        enPausa = false;
    }

    private void limpiarSeleccion() {
        primerBloqueSeleccionado = null;
        segundoBloqueSeleccionado = null;
    }

    /** Sólo se puede guardar con una partida en curso y sin bloques pendientes por comparar u ocultar. */
    public boolean puedeGuardar() {
        return tablero != null && !partidaFinalizada && !enPausa && primerBloqueSeleccionado == null;
    }

    public MEstadoPartida exportarEstado() {
        if (!puedeGuardar()) {
            throw new IllegalStateException("La partida no se puede guardar en este momento.");
        }
        return new MEstadoPartida(nivel, tablero, parejasEncontradas, intentos);
    }

    /** Reemplaza la partida actual por la guardada, lista para el siguiente intento. */
    public void cargarDesdeEstado(MEstadoPartida estado) {
        estado.validar();
        this.nivel = estado.getNivel();
        this.tablero = estado.getTableroCopia();
        this.parejasEncontradas = estado.getParejasEncontradas();
        this.intentos = estado.getIntentos();
        limpiarSeleccion();
        this.enPausa = false;
        this.partidaFinalizada = false;
    }

    //Métodos de consulta: el controlador los usa para mostrar los datos, sin modificarlos
    public MNivelDificultad getNivel() {
        return nivel;
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public MBloque getBloque(int fila, int columna) {
        return tablero[fila][columna];
    }

    public boolean estaEnPausa() {
        return enPausa;
    }

    public boolean estaFinalizada() {
        return partidaFinalizada;
    }
}
