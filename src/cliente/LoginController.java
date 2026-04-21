package cliente;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Label lblEstado;

    private ClienteUDP cliente;

    public void initialize() {
        try {
            cliente = new ClienteUDP();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void login() {

        String user = txtUser.getText();
        String pass = txtPass.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblEstado.setText("Complete los campos");
            return;
        }

        new Thread(() -> {
            try {
                String resp = cliente.enviar("LOGIN;" + user + ";" + pass);
                Platform.runLater(() -> {
                    if (resp.equals("OK")) {
                        abrirMenu();
                    } else {
                        lblEstado.setText("Usuario o contraseña incorrectos");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() ->
                        lblEstado.setText("Error de conexión")
                );
            }
        }).start();
    }

    private void abrirMenu() {
        try {
            Stage stage = (Stage) txtUser.getScene().getWindow();
            stage.setScene(new Scene(
                    FXMLLoader.load(getClass().getResource("vistas/menu.fxml"))
            ));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}