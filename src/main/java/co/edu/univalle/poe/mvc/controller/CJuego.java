package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.util.Optional;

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

    private Button[][] botonesTablero;

    private final MJuegoMemoria modelo = new MJuegoMemoria();

    @FXML
    public void initialize() {
        cmbNivel.getItems().setAll(MNivelDificultad.values()); //Asignandole al ComboBox las dificultades
        cmbNivel.setValue(MNivelDificultad.FACIL);

        modelo.iniciarNuevaPartida(MNivelDificultad.FACIL);
    }

    @FXML
    public void construirTablero() {
        gridTablero.getChildren().clear(); //Inicializando tablero

        int filas = modelo.getFilas();
        int columnas = modelo.getColumnas();

        botonesTablero = new Button[filas][columnas];

        //double tamanoBoton = calcularTamanoBoton(modelo.getNivel());
        for  (int fila = 0; fila < filas; fila++) { //Clásico recorrido de filas y columnas
            for  (int columna = 0; columna < columnas; columna++) {//Creando botones en cada posición
                Button boton = new Button();
                boton.setPrefSize(50, 50);
                boton.setMinSize(30, 30);
                boton.setMaxSize(70, 70);

                //Marca su fila y columna, características inmutables hasta que muera el objeto
                final int filaActual = fila;
                final int columnaActual = columna;

                //debo Manejar la selección del bloque antes de agregar setOnAction, y antes de eso manejar las propias selecciones, parte del modelo
                boton.setOnAction(event -> manejarSeleccionBloque(filaActual, columnaActual));

            }
        }
    }


    private void manejarSeleccionBloque(int filaActual, int columnaActual) {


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