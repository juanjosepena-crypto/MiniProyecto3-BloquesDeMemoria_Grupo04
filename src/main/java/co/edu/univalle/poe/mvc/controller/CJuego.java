package co.edu.univalle.poe.mvc.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class CJuego {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
