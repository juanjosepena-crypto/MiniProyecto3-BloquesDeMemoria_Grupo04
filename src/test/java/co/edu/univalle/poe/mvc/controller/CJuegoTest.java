package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.BloquesMemoriaApplication;
import co.edu.univalle.poe.mvc.model.MBloque;
import co.edu.univalle.poe.mvc.model.MGestorPersistencia;
import co.edu.univalle.poe.mvc.model.MJuegoMemoria;
import co.edu.univalle.poe.mvc.model.MNivelDificultad;
import co.edu.univalle.poe.mvc.model.MPersistenciaException;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba la interfaz real (VJuego.fxml + CJuego) pulsando sus botones en el hilo de JavaFX.
 * Los diálogos se reemplazan por respuestas automáticas para que la prueba no se detenga.
 */
class CJuegoTest {

    @TempDir
    Path carpeta;

    /** Controlador de prueba: registra los diálogos en vez de mostrarlos. */
    static class CJuegoPrueba extends CJuego {
        final List<String> logros = new ArrayList<>();
        final List<MPersistenciaException.TipoError> errores = new ArrayList<>();
        OpcionTrasError respuesta = OpcionTrasError.VOLVER_AL_MENU;

        CJuegoPrueba(MGestorPersistencia persistencia) {
            super(persistencia);
        }

        @Override
        protected void mostrarLogro(String mensaje) {
            logros.add(mensaje);
        }

        @Override
        protected OpcionTrasError preguntarTrasError(MPersistenciaException e) {
            errores.add(e.getTipoError());
            return respuesta;
        }
    }

    /** Una ventana cargada: el controlador y la raíz para buscar los controles por fx:id. */
    private record Ventana(CJuegoPrueba controlador, Parent raiz) {
        Button boton(String id) {
            return (Button) raiz.lookup("#" + id);
        }

        String texto(String id) {
            return ((Label) raiz.lookup("#" + id)).getText();
        }

        @SuppressWarnings("unchecked")
        ComboBox<MNivelDificultad> nivel() {
            return (ComboBox<MNivelDificultad>) raiz.lookup("#cmbNivel");
        }

        MJuegoMemoria modelo() {
            return controlador.getModelo();
        }

        void clic(MBloque bloque) {
            controlador.getBoton(bloque.getFila(), bloque.getColumna()).fire();
        }
    }

    @BeforeAll
    static void iniciarJavaFX() throws Exception {
        CompletableFuture<Void> listo = new CompletableFuture<>();
        try {
            Platform.startup(() -> listo.complete(null));
        } catch (IllegalStateException yaIniciado) {
            listo.complete(null);
        }
        listo.get(10, TimeUnit.SECONDS);
        Platform.setImplicitExit(false);
    }

    /** Ejecuta código en el hilo de JavaFX y espera su resultado. */
    private static <T> T enFX(Callable<T> accion) throws Exception {
        CompletableFuture<T> resultado = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                resultado.complete(accion.call());
            } catch (Throwable t) {
                resultado.completeExceptionally(t);
            }
        });
        return resultado.get(10, TimeUnit.SECONDS);
    }

    private static void enFX(Runnable accion) throws Exception {
        enFX(() -> {
            accion.run();
            return null;
        });
    }

    /** Abre la ventana como lo hace la aplicación, con el archivo de partida indicado. */
    private Ventana abrir(Path archivo) throws Exception {
        return enFX(() -> {
            CJuegoPrueba controlador = new CJuegoPrueba(new MGestorPersistencia(archivo));
            FXMLLoader loader = new FXMLLoader(BloquesMemoriaApplication.class.getResource("view/VJuego.fxml"));
            loader.setControllerFactory(tipo -> controlador);
            Parent raiz = loader.load();
            return new Ventana(controlador, raiz);
        });
    }

    private static MBloque buscarOculto(MJuegoMemoria juego, MBloque referencia, boolean mismoSimbolo) {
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

    private static void encontrarPareja(Ventana v) {
        MBloque primero = buscarOculto(v.modelo(), null, true);
        MBloque pareja = buscarOculto(v.modelo(), primero, true);
        v.clic(primero);
        v.clic(pareja);
    }

    @Test
    @DisplayName("Al abrir: nivel Fácil elegido, Guardar deshabilitado y sin tablero")
    void estadoInicial() throws Exception {
        Ventana v = abrir(carpeta.resolve("partida.dat"));
        enFX(() -> {
            assertEquals(MNivelDificultad.FACIL, v.nivel().getValue());
            assertEquals(3, v.nivel().getItems().size());
            assertTrue(v.boton("btnGuardarPartida").isDisable());
            assertFalse(v.boton("btnContinuarPartida").isDisable());
            assertEquals(0, ((javafx.scene.layout.GridPane) v.raiz().lookup("#gridTablero")).getChildren().size());
        });
    }

    @Test
    @DisplayName("Nueva partida en cada nivel crea un botón oculto por bloque y muestra los indicadores")
    void nuevaPartidaCadaNivel() throws Exception {
        Ventana v = abrir(carpeta.resolve("partida.dat"));
        for (MNivelDificultad nivel : MNivelDificultad.values()) {
            enFX(() -> {
                v.nivel().setValue(nivel);
                v.boton("btnNuevaPartida").fire();

                javafx.scene.layout.GridPane grid = (javafx.scene.layout.GridPane) v.raiz().lookup("#gridTablero");
                assertEquals(nivel.getTotalBloques(), grid.getChildren().size());
                for (var nodo : grid.getChildren()) {
                    assertEquals("?", ((Button) nodo).getText());
                }
                assertEquals(nivel.getNombre(), v.texto("lblNivelActual"));
                assertEquals("0", v.texto("lblIntentos"));
                assertEquals("0 de " + nivel.getTotalParejas(), v.texto("lblParejas"));
                assertFalse(v.boton("btnGuardarPartida").isDisable());
            });
        }
    }

    @Test
    @DisplayName("Jugar en la interfaz: pareja, desacierto con pausa de 1 s, clic repetido y tercer clic ignorados, logro")
    void jugarEnLaInterfaz() throws Exception {
        Ventana v = abrir(carpeta.resolve("partida.dat"));
        enFX(() -> v.boton("btnNuevaPartida").fire());

        //Pareja encontrada
        enFX(() -> {
            MBloque primero = buscarOculto(v.modelo(), null, true);
            MBloque pareja = buscarOculto(v.modelo(), primero, true);

            v.clic(primero);
            assertEquals(primero.getSimbolo(), v.controlador().getBoton(primero.getFila(), primero.getColumna()).getText());
            assertTrue(v.boton("btnGuardarPartida").isDisable(), "Selección pendiente: no se puede guardar");
            assertEquals("Selecciona el segundo bloque.", v.texto("lblMensaje"));

            v.clic(primero); //Clic repetido: no cuenta
            assertEquals("0", v.texto("lblIntentos"));

            v.clic(pareja);
            assertEquals("1", v.texto("lblIntentos"));
            assertEquals("1 de 4", v.texto("lblParejas"));
            assertTrue(v.controlador().getBoton(pareja.getFila(), pareja.getColumna()).getStyleClass().contains("emparejado"));
            assertFalse(v.boton("btnGuardarPartida").isDisable());
        });

        //Desacierto: quedan visibles, se ignora un tercer clic y no se puede guardar
        MBloque[] fallidos = enFX(() -> {
            MBloque primero = buscarOculto(v.modelo(), null, true);
            MBloque distinto = buscarOculto(v.modelo(), primero, false);
            v.clic(primero);
            v.clic(distinto);
            assertEquals("2", v.texto("lblIntentos"));
            assertTrue(v.modelo().estaEnPausa());
            assertTrue(v.boton("btnGuardarPartida").isDisable());
            assertTrue(v.boton("btnContinuarPartida").isDisable());
            assertEquals(primero.getSimbolo(), v.controlador().getBoton(primero.getFila(), primero.getColumna()).getText());

            MBloque tercero = buscarOculto(v.modelo(), null, true);
            v.clic(tercero);
            assertTrue(tercero.estaOculto(), "El tercer clic durante la pausa se ignora");
            assertEquals("2", v.texto("lblIntentos"));
            return new MBloque[]{primero, distinto};
        });

        //Tras ~1 segundo se ocultan y se vuelve a poder guardar
        Thread.sleep(1500);
        enFX(() -> {
            assertFalse(v.modelo().estaEnPausa());
            for (MBloque b : fallidos) {
                assertEquals("?", v.controlador().getBoton(b.getFila(), b.getColumna()).getText());
            }
            assertFalse(v.boton("btnGuardarPartida").isDisable());
            assertEquals("Selecciona el primer bloque.", v.texto("lblMensaje"));
        });

        //Terminar la partida: mensaje de logro con el total de intentos
        enFX(() -> {
            while (!v.modelo().estaFinalizada()) {
                encontrarPareja(v);
            }
            assertEquals("4 de 4", v.texto("lblParejas"));
            assertEquals(1, v.controlador().logros.size());
            assertTrue(v.controlador().logros.get(0).contains("5 intentos"), v.controlador().logros.get(0));
            assertTrue(v.boton("btnGuardarPartida").isDisable(), "Partida terminada: no se guarda");
        });
    }

    @Test
    @DisplayName("Recuperación tras reiniciar: guardar, abrir otra ventana, continuar y completar")
    void recuperacionTrasReiniciar() throws Exception {
        Path archivo = carpeta.resolve("partida.dat");
        Ventana primera = abrir(archivo);

        enFX(() -> {
            primera.nivel().setValue(MNivelDificultad.INTERMEDIO);
            primera.boton("btnNuevaPartida").fire();
            encontrarPareja(primera);
            MBloque a = buscarOculto(primera.modelo(), null, true);
            primera.clic(a);
            primera.clic(buscarOculto(primera.modelo(), a, false));
        });
        Thread.sleep(1500); //Termina la pausa del desacierto

        String[][] simbolos = enFX(() -> {
            primera.boton("btnGuardarPartida").fire();
            assertTrue(primera.texto("lblMensaje").startsWith("Partida guardada"));
            String[][] s = new String[4][4];
            for (int f = 0; f < 4; f++) {
                for (int c = 0; c < 4; c++) {
                    MBloque b = primera.modelo().getBloque(f, c);
                    s[f][c] = b.getSimbolo() + ":" + b.getEstado();
                }
            }
            return s;
        });
        assertTrue(Files.exists(archivo));

        //«Reabrir la aplicación»: ventana y controlador nuevos
        Ventana segunda = abrir(archivo);
        String[][] esperados = simbolos;
        enFX(() -> {
            segunda.boton("btnContinuarPartida").fire();
            assertTrue(segunda.controlador().errores.isEmpty());
            assertEquals(MNivelDificultad.INTERMEDIO, segunda.nivel().getValue());
            assertEquals("Intermedio", segunda.texto("lblNivelActual"));
            assertEquals("2", segunda.texto("lblIntentos"));
            assertEquals("1 de 8", segunda.texto("lblParejas"));
            assertEquals("Partida recuperada. Selecciona el primer bloque.", segunda.texto("lblMensaje"));

            for (int f = 0; f < 4; f++) {
                for (int c = 0; c < 4; c++) {
                    MBloque b = segunda.modelo().getBloque(f, c);
                    assertEquals(esperados[f][c], b.getSimbolo() + ":" + b.getEstado());
                    String texto = segunda.controlador().getBoton(f, c).getText();
                    assertEquals(b.estaEmparejado() ? b.getSimbolo() : "?", texto, "Sólo las parejas se ven");
                }
            }
            assertFalse(segunda.boton("btnGuardarPartida").isDisable(), "Listo para el siguiente intento");

            while (!segunda.modelo().estaFinalizada()) {
                encontrarPareja(segunda);
            }
            assertEquals("8 de 8", segunda.texto("lblParejas"));
            assertEquals("9", segunda.texto("lblIntentos"));
            assertEquals(1, segunda.controlador().logros.size());
        });
    }

    @Test
    @DisplayName("Continuar sin archivo: «No hay una partida guardada» y luego se puede iniciar una partida nueva")
    void continuarSinArchivo() throws Exception {
        Ventana v = abrir(carpeta.resolve("no-existe.dat"));
        enFX(() -> {
            v.boton("btnContinuarPartida").fire();
            assertEquals(List.of(MPersistenciaException.TipoError.NO_EXISTE), v.controlador().errores);
            assertTrue(v.texto("lblMensaje").startsWith("No hay una partida guardada"));
            assertNull(v.modelo().getNivel(), "Volver al menú: no se inició ninguna partida");

            v.boton("btnNuevaPartida").fire();
            assertEquals("0 de 4", v.texto("lblParejas"));
        });
    }

    @Test
    @DisplayName("Continuar con archivo inválido: se informa y la opción «Nueva partida» inicia una")
    void continuarConArchivoInvalido() throws Exception {
        Path archivo = carpeta.resolve("partida.dat");
        Files.writeString(archivo, "esto no es una partida");
        Ventana v = abrir(archivo);
        enFX(() -> {
            v.controlador().respuesta = CJuego.OpcionTrasError.NUEVA_PARTIDA;
            v.boton("btnContinuarPartida").fire();
            assertEquals(List.of(MPersistenciaException.TipoError.ARCHIVO_INVALIDO), v.controlador().errores);
            assertNotNull(v.modelo().getNivel(), "Se inició una partida nueva");
            assertEquals("Partida nueva. Selecciona el primer bloque.", v.texto("lblMensaje"));

            v.boton("btnGuardarPartida").fire(); //Guardar reemplaza el archivo dañado
            assertTrue(v.texto("lblMensaje").startsWith("Partida guardada"));
        });

        Ventana otra = abrir(archivo);
        enFX(() -> {
            otra.boton("btnContinuarPartida").fire();
            assertTrue(otra.controlador().errores.isEmpty());
            assertEquals("0 de 4", otra.texto("lblParejas"));
        });
    }

    @Test
    @DisplayName("Si falla el guardado se informa y no se confirma")
    void errorAlGuardar() throws Exception {
        Ventana v = abrir(carpeta.resolve("no-existe").resolve("partida.dat"));
        enFX(() -> {
            v.boton("btnNuevaPartida").fire();
            v.boton("btnGuardarPartida").fire();
            assertEquals(List.of(MPersistenciaException.TipoError.ERROR_ESCRITURA), v.controlador().errores);
            assertFalse(v.texto("lblMensaje").startsWith("Partida guardada"));
        });
    }
}
