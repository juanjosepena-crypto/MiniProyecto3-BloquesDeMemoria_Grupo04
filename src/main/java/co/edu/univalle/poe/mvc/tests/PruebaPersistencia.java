package co.edu.univalle.poe.mvc.tests;

import co.edu.univalle.poe.mvc.model.MBloque;
import co.edu.univalle.poe.mvc.model.MEstadoPartida;
import co.edu.univalle.poe.mvc.model.MGestorPersistencia;
import co.edu.univalle.poe.mvc.model.MJuegoMemoria;
import co.edu.univalle.poe.mvc.model.MNivelDificultad;
import co.edu.univalle.poe.mvc.model.MPersistenciaException;
import co.edu.univalle.poe.mvc.model.MPersistenciaException.TipoError;
import co.edu.univalle.poe.mvc.model.MResultadoJugada;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class PruebaPersistencia {

    private int fallos = 0;
    private Path archivo;
    private MGestorPersistencia gestor;

    /** Usa una carpeta temporal, así que no toca la partida guardada del jugador. */
    public void ejecutar() throws IOException, MPersistenciaException {
        Path carpeta = Files.createTempDirectory("bloques-memoria");
        archivo = carpeta.resolve("partida.dat");
        gestor = new MGestorPersistencia(archivo);
        try {
            probarSinArchivo();
            for (MNivelDificultad nivel : MNivelDificultad.values()) {
                probarRecuperacion(nivel);
            }
            probarReemplazo();
            probarMomentoDeGuardado();
            probarArchivosInvalidos();
            probarErrorDeEscritura(carpeta);
        } finally {
            Files.deleteIfExists(archivo);
            Files.deleteIfExists(carpeta);
        }

        if (fallos > 0) {
            throw new IllegalStateException("Pruebas fallidas: " + fallos);
        }
    }

    private void probarSinArchivo() {
        comprobar("Continuar sin archivo avisa que no hay partida guardada", errorAlCargar() == TipoError.NO_EXISTE);
    }

    private void probarRecuperacion(MNivelDificultad nivel) throws MPersistenciaException {
        MJuegoMemoria original = nuevaPartida(nivel);
        fallarUnIntento(original);
        encontrarPareja(original);
        gestor.guardarPartida(original.exportarEstado());

        MJuegoMemoria recuperado = new MJuegoMemoria();
        recuperado.cargarDesdeEstado(gestor.cargarPartida());

        boolean mismoTablero = recuperado.getNivel() == nivel;
        for (int f = 0; f < nivel.getFilas(); f++) {
            for (int c = 0; c < nivel.getColumnas(); c++) {
                MBloque antes = original.getBloque(f, c);
                MBloque despues = recuperado.getBloque(f, c);
                mismoTablero &= antes.getSimbolo().equals(despues.getSimbolo()) && antes.getEstado() == despues.getEstado();
            }
        }
        comprobar(nivel + ": se conservan nivel, posiciones, parejas visibles e intentos",
                mismoTablero && recuperado.getIntentos() == 2 && recuperado.getParejasEncontradas() == 1);

        MResultadoJugada resultado = null;
        while (!recuperado.estaFinalizada()) {
            resultado = encontrarPareja(recuperado);
        }
        comprobar(nivel + ": se puede completar la partida recuperada",
                resultado == MResultadoJugada.PARTIDA_COMPLETADA
                        && recuperado.getIntentos() == nivel.getTotalParejas() + 1);
    }

    private void probarReemplazo() throws MPersistenciaException {
        gestor.guardarPartida(nuevaPartida(MNivelDificultad.FACIL).exportarEstado());
        gestor.guardarPartida(nuevaPartida(MNivelDificultad.AVANZADO).exportarEstado());
        comprobar("Cada guardado reemplaza al anterior", gestor.cargarPartida().getNivel() == MNivelDificultad.AVANZADO);
    }

    private void probarMomentoDeGuardado() {
        MJuegoMemoria juego = new MJuegoMemoria();
        boolean correcto = !juego.puedeGuardar(); //Sin partida

        juego.iniciarNuevaPartida(MNivelDificultad.FACIL);
        correcto &= juego.puedeGuardar();

        MBloque primero = juego.getBloque(0, 0);
        seleccionar(juego, primero);
        correcto &= !juego.puedeGuardar(); //Selección pendiente

        seleccionar(juego, buscarOculto(juego, primero, false));
        correcto &= !juego.puedeGuardar(); //Pausa

        juego.finalizarPausaDesacierto();
        correcto &= juego.puedeGuardar();

        while (!juego.estaFinalizada()) {
            encontrarPareja(juego);
        }
        correcto &= !juego.puedeGuardar(); //Partida terminada
        comprobar("Sólo se puede guardar entre intentos de una partida en curso", correcto);
    }

    private void probarArchivosInvalidos() throws IOException, MPersistenciaException {
        Files.write(archivo, "esto no es una partida".getBytes());
        comprobar("Un archivo con otro contenido se rechaza", errorAlCargar() == TipoError.ARCHIVO_INVALIDO);

        Files.write(archivo, new byte[0]);
        comprobar("Un archivo vacío se rechaza", errorAlCargar() == TipoError.ARCHIVO_INVALIDO);

        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            salida.writeObject("otro objeto");
        }
        comprobar("Un objeto de otro tipo se rechaza", errorAlCargar() == TipoError.ARCHIVO_INVALIDO);

        MEstadoPartida correcto = nuevaPartida(MNivelDificultad.FACIL).exportarEstado();
        gestor.guardarPartida(new MEstadoPartida(MNivelDificultad.FACIL, correcto.getTableroCopia(), 3, 5));
        comprobar("Un estado con datos contradictorios se rechaza", errorAlCargar() == TipoError.ARCHIVO_INVALIDO);

        gestor.guardarPartida(correcto);
        comprobar("Después de un error se puede guardar y continuar otra partida", errorAlCargar() == null);
    }

    private void probarErrorDeEscritura(Path carpeta) {
        MGestorPersistencia sinCarpeta = new MGestorPersistencia(carpeta.resolve("no-existe").resolve("partida.dat"));
        TipoError error = null;
        try {
            sinCarpeta.guardarPartida(nuevaPartida(MNivelDificultad.FACIL).exportarEstado());
        } catch (MPersistenciaException e) {
            error = e.getTipoError();
        }
        comprobar("Si falla el guardado se informa el error", error == TipoError.ERROR_ESCRITURA);
    }

    private TipoError errorAlCargar() {
        try {
            gestor.cargarPartida();
            return null;
        } catch (MPersistenciaException e) {
            return e.getTipoError();
        }
    }

    private MJuegoMemoria nuevaPartida(MNivelDificultad nivel) {
        MJuegoMemoria juego = new MJuegoMemoria();
        juego.iniciarNuevaPartida(nivel);
        return juego;
    }

    private MResultadoJugada encontrarPareja(MJuegoMemoria juego) {
        MBloque primero = buscarOculto(juego, null, true);
        MBloque pareja = buscarOculto(juego, primero, true);
        seleccionar(juego, primero);
        return seleccionar(juego, pareja);
    }

    private void fallarUnIntento(MJuegoMemoria juego) {
        MBloque primero = buscarOculto(juego, null, true);
        MBloque distinto = buscarOculto(juego, primero, false);
        seleccionar(juego, primero);
        seleccionar(juego, distinto);
        juego.finalizarPausaDesacierto();
    }

    private MResultadoJugada seleccionar(MJuegoMemoria juego, MBloque bloque) {
        return juego.seleccionarBloque(bloque.getFila(), bloque.getColumna());
    }

    /** Busca un bloque oculto con el mismo símbolo que la referencia, o con otro. Sin referencia, da el primero. */
    private MBloque buscarOculto(MJuegoMemoria juego, MBloque referencia, boolean mismoSimbolo) {
        for (int f = 0; f < juego.getNivel().getFilas(); f++) {
            for (int c = 0; c < juego.getNivel().getColumnas(); c++) {
                MBloque bloque = juego.getBloque(f, c);
                if (bloque.estaOculto() && bloque != referencia && (referencia == null
                        || bloque.getSimbolo().equals(referencia.getSimbolo()) == mismoSimbolo)) {
                    return bloque;
                }
            }
        }
        throw new IllegalStateException("No se encontró el bloque buscado");
    }

    private void comprobar(String descripcion, boolean correcto) {
        System.out.println((correcto ? "[OK] " : "[FALLO] ") + descripcion);
        if (!correcto) {
            fallos++;
        }
    }
}
