package duoc.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        URL urlCss = App.class.getResource("view/hotel.css");
        if (urlCss != null) {
            scene.getStylesheets().add(urlCss.toExternalForm());
        }
        stage.setTitle("Hotel Buen Descanso — Registro de Habitaciones");
        stage.setScene(scene);
        stage.show();
    }
}
