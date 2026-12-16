package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.*;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.util.Optional;

public class CJuego {

    /** Opciones que se ofrecen al jugador cuando falla el guardado, la lectura o la validación de la partida. */
    public enum OpcionTrasError {
        VOLVER_AL_MENU,
        NUEVA_PARTIDA
    }

    @FXML
    private ComboBox<MNivelDificultad> cmbNivel;

    @FXML
    private Button btnNuevaPartida;

    @FXML
    private Button btnGuardarPartida;

    @FXML
    private Button btnContinuarPartida;

    @FXML
    private Label lblNivelActual;

    @FXML
    private Label lblIntentos;

    @FXML
    private Label lblParejas;

    @FXML
    private Label lblMensaje;

    @FXML
    private GridPane gridTablero;

    private final MJuegoMemoria modelo = new MJuegoMemoria();
    private final MGestorPersistencia persistencia;

    private Button[][] botonesTablero; //Un botón por cada bloque del modelo, en la misma posición

    //Tiempo que permanecen visibles dos bloques que no coinciden
    private final PauseTransition pausaDesacierto = new PauseTransition(Duration.seconds(1));

    /** Constructor que usa el FXMLLoader: la partida se guarda en la carpeta personal del usuario. */
    public CJuego() {
        this(new MGestorPersistencia());
    }

    /** Permite indicar dónde se guarda la partida (las pruebas usan una carpeta temporal). */
    public CJuego(MGestorPersistencia persistencia) {
        this.persistencia = persistencia;
    }

    @FXML
    public void initialize() {
        cmbNivel.getItems().setAll(MNivelDificultad.values()); //Asignandole al ComboBox las dificultades
        cmbNivel.setValue(MNivelDificultad.FACIL);
        btnGuardarPartida.setDisable(true); //No hay partida en curso al abrir la aplicación

        pausaDesacierto.setOnFinished(evento -> {
            modelo.finalizarPausaDesacierto();
            refrescarTablero();
            actualizarBotones();
            lblMensaje.setText("Selecciona el primer bloque.");
        });
    }

    @FXML
    private void onNuevaPartida() {
        MNivelDificultad nivelElegido = cmbNivel.getValue();
        /*nivelElegido de tipo MNivelDificultad que va a tener los valores de cmbNivel
         ...(sólo Valores de MNivelDificultad), asignando los valores que tenga el nivel seleccionado */
        if (nivelElegido == null) {
            nivelElegido = MNivelDificultad.FACIL;
            cmbNivel.setValue(nivelElegido);
        }
        pausaDesacierto.stop(); //Por si se inicia otra partida durante la pausa
        modelo.iniciarNuevaPartida(nivelElegido);
        construirTableroGrafico();
        actualizarIndicadores();
        actualizarBotones();
        lblMensaje.setText("Partida nueva. Selecciona el primer bloque.");
    }

    /** Crea un botón por cada bloque del nivel actual y los ubica en el GridPane. */
    private void construirTableroGrafico() {
        MNivelDificultad nivel = modelo.getNivel();
        gridTablero.getChildren().clear(); //Quita los botones de la partida anterior
        botonesTablero = new Button[nivel.getFilas()][nivel.getColumnas()];

        for (int f = 0; f < nivel.getFilas(); f++) {
            for (int c = 0; c < nivel.getColumnas(); c++) {
                Button boton = new Button();
                boton.getStyleClass().add("bloque");

                int fila = f; //Copias: la expresión lambda sólo acepta variables que no cambian
                int columna = c;
                boton.setOnAction(evento -> manejarSeleccionBloque(fila, columna));

                botonesTablero[f][c] = boton;
                gridTablero.add(boton, c, f); //GridPane recibe primero la columna y luego la fila
            }
        }
        refrescarTablero();
    }

    /** Envía la selección al modelo y muestra el resultado de la jugada. */
    private void manejarSeleccionBloque(int fila, int columna) {
        MResultadoJugada resultado = modelo.seleccionarBloque(fila, columna);
        if (resultado == MResultadoJugada.IGNORADA) {
            return; //Mismo bloque, bloque emparejado o clic durante la pausa: no cuenta como jugada
        }
        refrescarTablero();
        actualizarIndicadores();
        actualizarBotones();

        switch (resultado) {
            case PRIMER_BLOQUE_VOLTEADO:
                lblMensaje.setText("Selecciona el segundo bloque.");
                break;
            case PAREJA_ENCONTRADA:
                lblMensaje.setText("¡Pareja encontrada! Selecciona el primer bloque.");
                break;
            case NO_COINCIDEN:
                lblMensaje.setText("No coinciden. Intenta recordarlos.");
                pausaDesacierto.playFromStart();
                break;
            case PARTIDA_COMPLETADA:
                String logro = "¡Felicitaciones! Encontraste todas las parejas en " + modelo.getIntentos() + " intentos.";
                lblMensaje.setText(logro);
                mostrarLogro(logro);
                break;
            default:
                break;
        }
    }

    /** Muestra cada botón según el estado de su bloque en el modelo. */
    private void refrescarTablero() {
        for (int f = 0; f < botonesTablero.length; f++) {
            for (int c = 0; c < botonesTablero[f].length; c++) {
                MBloque bloque = modelo.getBloque(f, c);
                Button boton = botonesTablero[f][c];

                boton.setText(bloque.estaOculto() ? "?" : bloque.getSimbolo());
                boton.getStyleClass().removeAll("volteado", "emparejado");
                boton.setGraphic(null);
                if (bloque.estaVolteado()) {
                    boton.getStyleClass().add("volteado");
                } else if (bloque.estaEmparejado()) {
                    boton.getStyleClass().add("emparejado");
                    Label marca = new Label("✓");
                    marca.getStyleClass().add("marca");
                    boton.setGraphic(marca);
                }
            }
        }
    }

    /** Actualiza las etiquetas de nivel, intentos y parejas. */
    private void actualizarIndicadores() {
        MNivelDificultad nivel = modelo.getNivel();
        lblNivelActual.setText(nivel.getNombre());
        lblIntentos.setText(String.valueOf(modelo.getIntentos()));
        lblParejas.setText(modelo.getParejasEncontradas() + " de " + nivel.getTotalParejas());
    }

    /** Guardar sólo se habilita entre intentos; Continuar, en cualquier momento menos durante la pausa. */
    private void actualizarBotones() {
        btnGuardarPartida.setDisable(!modelo.puedeGuardar());
        btnContinuarPartida.setDisable(modelo.estaEnPausa());
    }

    @FXML
    private void onGuardarPartida() {
        if (!modelo.puedeGuardar()) {
            return; //El botón ya está deshabilitado; se comprueba otra vez por seguridad
        }
        try {
            persistencia.guardarPartida(modelo.exportarEstado());
        } catch (MPersistenciaException e) {
            manejarError(e); //No se confirma el guardado: la partida sigue en curso
            return;
        }
        //Sólo se confirma cuando el archivo se escribió por completo
        lblMensaje.setText("Partida guardada. Selecciona el primer bloque.");
    }

    @FXML
    private void onContinuarPartida() {
        MEstadoPartida estado;
        try {
            estado = persistencia.cargarPartida();
        } catch (MPersistenciaException e) {
            manejarError(e); //La partida actual, si la hay, no cambia
            return;
        }
        pausaDesacierto.stop();
        modelo.cargarDesdeEstado(estado);
        cmbNivel.setValue(modelo.getNivel());
        construirTableroGrafico();
        actualizarIndicadores();
        actualizarBotones();
        lblMensaje.setText("Partida recuperada. Selecciona el primer bloque.");
    }

    /** Informa el problema y deja elegir entre volver al menú o iniciar una partida nueva. */
    private void manejarError(MPersistenciaException e) {
        lblMensaje.setText(e.getMessage());
        if (preguntarTrasError(e) == OpcionTrasError.NUEVA_PARTIDA) {
            onNuevaPartida();
        }
    }

    /** Ventana con el mensaje de logro al terminar la partida. Las pruebas la reemplazan para no bloquear. */
    protected void mostrarLogro(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alerta.setTitle("Bloques de Memoria");
        alerta.setHeaderText("¡Partida completada!");
        alerta.showAndWait();
    }

    /** Ventana de error con las opciones «Volver al menú» y «Nueva partida». */
    protected OpcionTrasError preguntarTrasError(MPersistenciaException e) {
        boolean noExiste = e.getTipoError() == MPersistenciaException.TipoError.NO_EXISTE;
        ButtonType volver = new ButtonType("Volver al menú", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType nueva = new ButtonType("Nueva partida", ButtonBar.ButtonData.OK_DONE);

        Alert alerta = new Alert(noExiste ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR,
                e.getMessage(), volver, nueva);
        alerta.setTitle("Bloques de Memoria");
        alerta.setHeaderText(noExiste ? "No hay una partida guardada" : "Hubo un problema con la partida guardada");

        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == nueva
                ? OpcionTrasError.NUEVA_PARTIDA : OpcionTrasError.VOLVER_AL_MENU;
    }

    //Acceso para las pruebas del controlador (mismo paquete)
    MJuegoMemoria getModelo() {
        return modelo;
    }

    Button getBoton(int fila, int columna) {
        return botonesTablero[fila][columna];
    }
}
