package co.edu.univalle.poe.mvc.model;

import co.edu.univalle.poe.mvc.model.MPersistenciaException.TipoError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static co.edu.univalle.poe.mvc.model.AyudaPruebas.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas mínimas «Recuperación tras reiniciar» y «Archivos problemáticos» del enunciado. */
class MGestorPersistenciaTest {

    @TempDir
    Path carpeta;

    private Path archivo;
    private MGestorPersistencia gestor;

    @BeforeEach
    void preparar() {
        archivo = carpeta.resolve("partida.dat");
        gestor = new MGestorPersistencia(archivo);
    }

    @Test
    @DisplayName("Continuar sin archivo: «No hay una partida guardada»")
    void continuarSinArchivo() {
        assertFalse(gestor.existePartidaGuardada());
        MPersistenciaException e = assertThrows(MPersistenciaException.class, gestor::cargarPartida);
        assertEquals(TipoError.NO_EXISTE, e.getTipoError());
        assertTrue(e.getMessage().startsWith("No hay una partida guardada"));
    }

    @ParameterizedTest(name = "{0}: se conserva la partida tras reiniciar y se puede completar")
    @EnumSource(MNivelDificultad.class)
    void recuperacionTrasReiniciar(MNivelDificultad nivel) throws Exception {
        MJuegoMemoria original = nuevaPartida(nivel);
        fallarUnIntento(original);
        encontrarPareja(original);
        gestor.guardarPartida(original.exportarEstado());

        //«Reiniciar»: objetos nuevos que sólo conocen la ruta del archivo
        MGestorPersistencia gestorTrasReiniciar = new MGestorPersistencia(archivo);
        MJuegoMemoria recuperado = new MJuegoMemoria();
        recuperado.cargarDesdeEstado(gestorTrasReiniciar.cargarPartida());

        assertEquals(nivel, recuperado.getNivel());
        assertEquals(2, recuperado.getIntentos());
        assertEquals(1, recuperado.getParejasEncontradas());
        for (int f = 0; f < nivel.getFilas(); f++) {
            for (int c = 0; c < nivel.getColumnas(); c++) {
                MBloque antes = original.getBloque(f, c);
                MBloque despues = recuperado.getBloque(f, c);
                assertEquals(antes.getSimbolo(), despues.getSimbolo(), "Símbolo en " + f + "," + c);
                assertEquals(antes.getEstado(), despues.getEstado(), "Estado en " + f + "," + c);
                assertTrue(despues.estaOculto() || despues.estaEmparejado());
            }
        }
        assertTrue(recuperado.puedeGuardar(), "El jugador puede iniciar el siguiente intento");

        MResultadoJugada resultado = null;
        while (!recuperado.estaFinalizada()) {
            resultado = encontrarPareja(recuperado);
        }
        assertEquals(MResultadoJugada.PARTIDA_COMPLETADA, resultado);
        assertEquals(nivel.getTotalParejas() + 1, recuperado.getIntentos());
    }

    @Test
    @DisplayName("Cada guardado exitoso reemplaza al anterior")
    void cadaGuardadoReemplazaAlAnterior() throws Exception {
        gestor.guardarPartida(nuevaPartida(MNivelDificultad.FACIL).exportarEstado());
        gestor.guardarPartida(nuevaPartida(MNivelDificultad.AVANZADO).exportarEstado());
        assertEquals(MNivelDificultad.AVANZADO, gestor.cargarPartida().getNivel());
        assertFalse(Files.exists(carpeta.resolve("partida.dat.tmp")), "No queda el archivo temporal");
    }

    @Test
    @DisplayName("Archivo con texto: se rechaza como inválido")
    void archivoDeTexto() throws Exception {
        Files.writeString(archivo, "esto no es una partida");
        assertError(TipoError.ARCHIVO_INVALIDO);
    }

    @Test
    @DisplayName("Archivo vacío: se rechaza como inválido")
    void archivoVacio() throws Exception {
        Files.write(archivo, new byte[0]);
        assertError(TipoError.ARCHIVO_INVALIDO);
    }

    @Test
    @DisplayName("Archivo con un objeto de otro tipo: se comprueba el tipo y se rechaza")
    void objetoDeOtroTipo() throws Exception {
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            salida.writeObject("otro objeto");
        }
        assertError(TipoError.ARCHIVO_INVALIDO);
    }

    @Test
    @DisplayName("Estado con datos contradictorios: falla la validación")
    void estadoContradictorio() throws Exception {
        MEstadoPartida correcto = nuevaPartida(MNivelDificultad.FACIL).exportarEstado();
        gestor.guardarPartida(new MEstadoPartida(MNivelDificultad.FACIL, correcto.getTableroCopia(), 3, 5));
        assertError(TipoError.ARCHIVO_INVALIDO);

        //Tablero de un nivel con otro nivel declarado
        MEstadoPartida avanzado = nuevaPartida(MNivelDificultad.AVANZADO).exportarEstado();
        gestor.guardarPartida(new MEstadoPartida(MNivelDificultad.FACIL, avanzado.getTableroCopia(), 0, 0));
        assertError(TipoError.ARCHIVO_INVALIDO);
    }

    @Test
    @DisplayName("Tras un archivo inválido se puede guardar y continuar otra partida")
    void recuperarseDeArchivoInvalido() throws Exception {
        Files.writeString(archivo, "basura");
        assertError(TipoError.ARCHIVO_INVALIDO);

        gestor.guardarPartida(nuevaPartida(MNivelDificultad.INTERMEDIO).exportarEstado());
        assertEquals(MNivelDificultad.INTERMEDIO, gestor.cargarPartida().getNivel());
    }

    @Test
    @DisplayName("Si falla el guardado se informa el error y se conserva la partida anterior")
    void errorDeEscritura() throws Exception {
        MGestorPersistencia sinCarpeta = new MGestorPersistencia(carpeta.resolve("no-existe").resolve("partida.dat"));
        MPersistenciaException e = assertThrows(MPersistenciaException.class,
                () -> sinCarpeta.guardarPartida(nuevaPartida(MNivelDificultad.FACIL).exportarEstado()));
        assertEquals(TipoError.ERROR_ESCRITURA, e.getTipoError());
    }

    private void assertError(TipoError esperado) {
        MPersistenciaException e = assertThrows(MPersistenciaException.class, gestor::cargarPartida);
        assertEquals(esperado, e.getTipoError());
        assertNotNull(e.getMessage());
    }
}
