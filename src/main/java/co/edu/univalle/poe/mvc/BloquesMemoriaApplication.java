package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class BloquesMemoriaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(BloquesMemoriaApplication.class.getResource("view/VJuego.fxml"));
        Parent raiz = fxmlLoader.load();
        Scene scene = new Scene(raiz); //Usa el tamaño definido en el FXML (760 x 640), así cabe el tablero de 4 x 6
        stage.setTitle("Bloques de Memoria");
        stage.setScene(scene);
        stage.setMinWidth(720);
        stage.setMinHeight(600);
        stage.show();
    }
}
