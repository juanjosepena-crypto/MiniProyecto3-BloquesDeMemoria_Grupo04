package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class CJuego {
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

    @FXML
    public void initialize() {
        cmbNivel.getItems().setAll(MNivelDificultad.values()); //Asignandole al ComboBox las dificultades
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
    modelo.iniciarNuevaPartida(nivelElegido);
    }

    @FXML
    private void onGuardarPartida() {

    }

    @FXML
    private void onContinuarPartida() {

    }
}