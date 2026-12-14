package cl.duoc.gamefix;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Punto de entrada de la interfaz gráfica JavaFX de GameFix. */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/gamefix/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("GameFix — Gestión de Dispositivos Gamer");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}