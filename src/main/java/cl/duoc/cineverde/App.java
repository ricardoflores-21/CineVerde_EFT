package cl.duoc.cineverde;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {
    private static final String VISTA_PRINCIPAL = "/cl/duoc/cineverde/view/main-view.fxml";
    private static final String HOJA_ESTILOS = "/cl/duoc/cineverde/view/styles.css";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        Parent root = FXMLLoader.load(vista);
        Scene scene = new Scene(root);
        URL css = App.class.getResource(HOJA_ESTILOS);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setTitle("Video Club CineVerde - EFT DSY1102");
        stage.setScene(scene);
        stage.show();
    }
}
