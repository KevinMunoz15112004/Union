package cliente;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CalcController {
    @FXML private TextField txtA;
    @FXML private TextField txtB;
    @FXML private ComboBox<String> combo;
    @FXML private Label lblResultado;

    private ClienteUDP cliente;

    public void initialize() {
        try {
            cliente = new ClienteUDP();
            combo.getItems().addAll("+", "-", "*", "/");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void calcular() {

        if (txtA.getText().isEmpty() || txtB.getText().isEmpty() || combo.getValue() == null) {
            lblResultado.setText("Complete todo");
            return;
        }

        new Thread(() -> {
            try {
                String resp = cliente.enviar("CALC;" + txtA.getText() + ";" + combo.getValue() + ";" + txtB.getText());

                javafx.application.Platform.runLater(() -> {
                    if (resp.equals("DIV0")) {
                        lblResultado.setText("No dividir por 0");
                    } else {
                        lblResultado.setText("Resultado: " + resp);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}