package cliente;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class QuizController {

    @FXML private Label lblPregunta;
    @FXML private RadioButton opA;
    @FXML private RadioButton opB;
    @FXML private RadioButton opC;
    @FXML private RadioButton opD;
    @FXML private ToggleGroup grupo;
    @FXML private Label lblEstado;

    private int correctas = 0;
    private int total = 0;
    private ClienteUDP cliente;
    private int index = 0;
    private boolean finalizado = false;

    public void initialize() {
        try {
            cliente = new ClienteUDP();
            cargar();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cargar() {
        if (finalizado) return;
        new Thread(() -> {
            try {
                String resp = cliente.enviar("PREGUNTA;" + index);
                if (resp == null || resp.equals("ERROR")) {
                    javafx.application.Platform.runLater(() ->
                            lblEstado.setText("Error del servidor")
                    );
                    return;
                }
                if (resp.equals("FIN")) {
                    finalizado = true;
                    javafx.application.Platform.runLater(() -> {
                        lblEstado.setText("Finalizado");
                        desactivarOpciones();
                        mostrarResultado();
                    });
                    return;
                }
                String[] partes = resp.split(";");
                if (partes.length < 5) {
                    javafx.application.Platform.runLater(() ->
                            lblEstado.setText("Datos incompletos")
                    );
                    return;
                }

                javafx.application.Platform.runLater(() -> {
                    lblPregunta.setText(partes[0]);
                    opA.setText("A) " + partes[1]);
                    opB.setText("B) " + partes[2]);
                    opC.setText("C) " + partes[3]);
                    opD.setText("D) " + partes[4]);
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void siguiente() {
        if (finalizado) return;
        if (grupo.getSelectedToggle() == null) {
            lblEstado.setText("Seleccione una opción");
            return;
        }
        RadioButton sel = (RadioButton) grupo.getSelectedToggle();
        int seleccion = grupo.getToggles().indexOf(sel);

        char respuesta = 'A';
        switch (seleccion) {
            case 0: respuesta = 'A'; break;
            case 1: respuesta = 'B'; break;
            case 2: respuesta = 'C'; break;
            case 3: respuesta = 'D'; break;
        }
        final int indexActual = index;
        final char respuestaFinal = respuesta;

        total++;

        new Thread(() -> {
            try {
                String resp = cliente.enviar("RESPUESTA;" + indexActual + ";" + respuestaFinal);
                javafx.application.Platform.runLater(() -> {
                    if (resp.equals("CORRECTA")) {
                        correctas++;
                        lblEstado.setText("Correcta");
                    } else if (resp.equals("INCORRECTA")) {
                        lblEstado.setText("Incorrecta");
                    } else {
                        lblEstado.setText("Error");
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        grupo.selectToggle(null);
        index++;
        cargar();
    }

    private void desactivarOpciones() {
        opA.setDisable(true);
        opB.setDisable(true);
        opC.setDisable(true);
        opD.setDisable(true);
    }

    private void mostrarResultado() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Resultado");
        alert.setHeaderText("Cuestionario terminado");
        alert.setContentText("Puntaje: " + correctas + "/" + total);
        alert.showAndWait();
    }
}