package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.MNivelDificultad;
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
}
