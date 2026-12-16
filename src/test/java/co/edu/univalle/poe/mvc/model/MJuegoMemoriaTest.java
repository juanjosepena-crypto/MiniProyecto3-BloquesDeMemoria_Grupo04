package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.HashMap;
import java.util.Map;

import static co.edu.univalle.poe.mvc.model.AyudaPruebas.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas mínimas «Parejas y niveles» del enunciado. */
class MJuegoMemoriaTest {

    @Test
    @DisplayName("Los niveles tienen el tablero, los bloques y las parejas del enunciado")
    void nivelesSegunEnunciado() {
        assertNivel(MNivelDificultad.FACIL, 2, 4, 8, 4);
        assertNivel(MNivelDificultad.INTERMEDIO, 4, 4, 16, 8);
        assertNivel(MNivelDificultad.AVANZADO, 4, 6, 24, 12);
    }

    private void assertNivel(MNivelDificultad nivel, int filas, int columnas, int bloques, int parejas) {
        assertEquals(filas, nivel.getFilas());
        assertEquals(columnas, nivel.getColumnas());
        assertEquals(bloques, nivel.getTotalBloques());
        assertEquals(parejas, nivel.getTotalParejas());
    }

    @ParameterizedTest(name = "{0}: cada símbolo aparece exactamente dos veces y todo inicia oculto")
    @EnumSource(MNivelDificultad.class)
    void cadaSimboloApareceDosVeces(MNivelDificultad nivel) {
        MJuegoMemoria juego = nuevaPartida(nivel);
        Map<String, Integer> conteo = new HashMap<>();
        for (int f = 0; f < nivel.getFilas(); f++) {
            for (int c = 0; c < nivel.getColumnas(); c++) {
                MBloque bloque = juego.getBloque(f, c);
                assertTrue(bloque.estaOculto());
                assertEquals(f, bloque.getFila());
                assertEquals(c, bloque.getColumna());
                conteo.merge(bloque.getSimbolo(), 1, Integer::sum);
            }
        }
        assertEquals(nivel.getTotalParejas(), conteo.size());
        assertTrue(conteo.values().stream().allMatch(n -> n == 2), "Conteo: " + conteo);
        assertEquals(0, juego.getIntentos());
        assertEquals(0, juego.getParejasEncontradas());
    }

    @ParameterizedTest(name = "{0}: el tablero se puede completar")
    @EnumSource(MNivelDificultad.class)
    void sePuedeCompletarCadaTablero(MNivelDificultad nivel) {
        MJuegoMemoria juego = nuevaPartida(nivel);
        MResultadoJugada resultado = null;
        for (int i = 0; i < nivel.getTotalParejas(); i++) {
            assertFalse(juego.estaFinalizada());
            resultado = encontrarPareja(juego);
        }
        assertEquals(MResultadoJugada.PARTIDA_COMPLETADA, resultado);
        assertTrue(juego.estaFinalizada());
        assertEquals(nivel.getTotalParejas(), juego.getParejasEncontradas());
        assertEquals(nivel.getTotalParejas(), juego.getIntentos());
    }

    @Test
    @DisplayName("Dos símbolos iguales: suma un intento y quedan emparejados")
    void dosSimbolosIguales() {
        MJuegoMemoria juego = nuevaPartida(MNivelDificultad.FACIL);
        MBloque primero = buscarOculto(juego, null, true);
        MBloque pareja = buscarOculto(juego, primero, true);

        assertEquals(MResultadoJugada.PRIMER_BLOQUE_VOLTEADO, seleccionar(juego, primero));
        assertTrue(primero.estaVolteado());
        assertEquals(0, juego.getIntentos());

        assertEquals(MResultadoJugada.PAREJA_ENCONTRADA, seleccionar(juego, pareja));
        assertTrue(primero.estaEmparejado());
        assertTrue(pareja.estaEmparejado());
        assertEquals(1, juego.getIntentos());
        assertEquals(1, juego.getParejasEncontradas());
        assertFalse(juego.estaEnPausa());
    }

    @Test
    @DisplayName("Dos símbolos distintos: suma un intento, quedan visibles en pausa y luego se ocultan")
    void dosSimbolosDistintos() {
        MJuegoMemoria juego = nuevaPartida(MNivelDificultad.FACIL);
        MBloque primero = buscarOculto(juego, null, true);
        MBloque distinto = buscarOculto(juego, primero, false);

        seleccionar(juego, primero);
        assertEquals(MResultadoJugada.NO_COINCIDEN, seleccionar(juego, distinto));
        assertEquals(1, juego.getIntentos());
        assertEquals(0, juego.getParejasEncontradas());
        assertTrue(juego.estaEnPausa());
        assertTrue(primero.estaVolteado());
        assertTrue(distinto.estaVolteado());

        juego.finalizarPausaDesacierto();
        assertFalse(juego.estaEnPausa());
        assertTrue(primero.estaOculto());
        assertTrue(distinto.estaOculto());
    }

    @Test
    @DisplayName("Un clic repetido sobre el mismo bloque no cuenta como jugada")
    void clicRepetidoMismoBloque() {
        MJuegoMemoria juego = nuevaPartida(MNivelDificultad.FACIL);
        MBloque primero = buscarOculto(juego, null, true);

        seleccionar(juego, primero);
        assertEquals(MResultadoJugada.IGNORADA, seleccionar(juego, primero));
        assertEquals(0, juego.getIntentos());
        assertTrue(primero.estaVolteado());

        //El turno sigue esperando el segundo bloque
        MBloque pareja = buscarOculto(juego, primero, true);
        assertEquals(MResultadoJugada.PAREJA_ENCONTRADA, seleccionar(juego, pareja));
        assertEquals(1, juego.getIntentos());
    }

    @Test
    @DisplayName("Seleccionar un bloque ya emparejado no cuenta como jugada")
    void clicSobreEmparejado() {
        MJuegoMemoria juego = nuevaPartida(MNivelDificultad.FACIL);
        encontrarPareja(juego);
        MBloque emparejado = null;
        for (int c = 0; c < 4 && emparejado == null; c++) {
            for (int f = 0; f < 2; f++) {
                if (juego.getBloque(f, c).estaEmparejado()) {
                    emparejado = juego.getBloque(f, c);
                    break;
                }
            }
        }
        assertNotNull(emparejado);
        assertEquals(MResultadoJugada.IGNORADA, seleccionar(juego, emparejado));
        assertEquals(1, juego.getIntentos());
        assertTrue(juego.puedeGuardar(), "No debe quedar una selección pendiente");
    }

    @Test
    @DisplayName("Un tercer clic durante la pausa se ignora")
    void tercerClicDurantePausa() {
        MJuegoMemoria juego = nuevaPartida(MNivelDificultad.FACIL);
        MBloque primero = buscarOculto(juego, null, true);
        MBloque distinto = buscarOculto(juego, primero, false);
        seleccionar(juego, primero);
        seleccionar(juego, distinto);

        MBloque tercero = buscarOculto(juego, null, true);
        assertEquals(MResultadoJugada.IGNORADA, seleccionar(juego, tercero));
        assertTrue(tercero.estaOculto());
        assertEquals(1, juego.getIntentos());
        assertTrue(juego.estaEnPausa());
    }

    @Test
    @DisplayName("Guardar sólo se permite entre intentos de una partida en curso")
    void momentoDeGuardado() {
        MJuegoMemoria juego = new MJuegoMemoria();
        assertFalse(juego.puedeGuardar(), "Sin partida");

        juego.iniciarNuevaPartida(MNivelDificultad.FACIL);
        assertTrue(juego.puedeGuardar());

        MBloque primero = buscarOculto(juego, null, true);
        seleccionar(juego, primero);
        assertFalse(juego.puedeGuardar(), "Selección pendiente");
        assertThrows(IllegalStateException.class, juego::exportarEstado);

        seleccionar(juego, buscarOculto(juego, primero, false));
        assertFalse(juego.puedeGuardar(), "Pausa");

        juego.finalizarPausaDesacierto();
        assertTrue(juego.puedeGuardar());

        while (!juego.estaFinalizada()) {
            encontrarPareja(juego);
        }
        assertFalse(juego.puedeGuardar(), "Partida terminada");
    }

    @Test
    @DisplayName("El estado exportado es una copia: seguir jugando no lo modifica")
    void estadoExportadoEsCopia() {
        MJuegoMemoria juego = nuevaPartida(MNivelDificultad.FACIL);
        MEstadoPartida estado = juego.exportarEstado();
        encontrarPareja(juego);

        assertEquals(0, estado.getParejasEncontradas());
        assertEquals(0, estado.getIntentos());
        for (MBloque[] fila : estado.getTableroCopia()) {
            for (MBloque bloque : fila) {
                assertTrue(bloque.estaOculto());
            }
        }
    }
}
