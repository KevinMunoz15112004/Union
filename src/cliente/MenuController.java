package cliente;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class MenuController {
    @FXML
    private void abrirCalc(ActionEvent event) {
        cambiar(event, "/cliente/vistas/calc.fxml");
    }

    @FXML
    private void abrirQuiz(ActionEvent event) {
        cambiar(event, "/cliente/vistas/quiz.fxml");
    }

    private void cambiar(ActionEvent event, String fxml) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(FXMLLoader.load(getClass().getResource(fxml))));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}