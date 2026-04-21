package servidor;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class Servidor {
    private static final List<Cuestionario> banco = BancoPreguntas.obtenerPreguntas();
    private static Map<String, String> usuarios = new HashMap<>();

    public static void main(String[] args) {
        usuarios.put("admin", "1234");
        usuarios.put("user", "1234");
        try (DatagramSocket socket = new DatagramSocket(5000)) {
            System.out.println("Servidor iniciado...");
            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);
                String mensaje = new String(
                        paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8
                );
                InetAddress direccion = paquete.getAddress();
                int puertoCliente = paquete.getPort();

                String respuesta = procesar(mensaje);

                byte[] resp = respuesta.getBytes(StandardCharsets.UTF_8);
                DatagramPacket envio = new DatagramPacket(resp, resp.length, direccion, puertoCliente);
                socket.send(envio);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String procesar(String msg) {
        String[] partes = msg.split(";");
        switch (partes[0]) {
            case "LOGIN":
                String user = partes[1];
                String pass = partes[2];
                if (usuarios.containsKey(user) && usuarios.get(user).equals(pass)) {
                    return "OK";
                }
                return "ERROR";

            case "CALC":
                double a = Double.parseDouble(partes[1]);
                String op = partes[2];
                double b = Double.parseDouble(partes[3]);

                double resultado = 0;

                switch (op) {
                    case "+":
                        resultado = Calculadora.sumar(a, b);
                        break;
                    case "-":
                        resultado = Calculadora.restar(a, b);
                        break;
                    case "*":
                        resultado = Calculadora.multiplicar(a, b);
                        break;
                    case "/":
                        String div = Calculadora.dividir(a, b);
                        if (div.equals("DIV0")) return "DIV0";
                        resultado = Double.parseDouble(div);
                        break;
                }

                Guardador.guardarCalc(a, op, b, resultado);
                return String.valueOf(resultado);

            case "PREGUNTA":
                int i = Integer.parseInt(partes[1]);
                if (i >= banco.size()) {
                    return "FIN";
                }
                Cuestionario q = banco.get(i);

                return q.getPregunta() + ";" +
                        q.getOpA() + ";" +
                        q.getOpB() + ";" +
                        q.getOpC() + ";" +
                        q.getOpD();

            case "RESPUESTA":
                int index = Integer.parseInt(partes[1]);
                if (index < 0 || index >= banco.size()) {
                    return "ERROR";
                }
                char seleccion = partes[2].toUpperCase().charAt(0);

                Cuestionario pregunta = banco.get(index);

                boolean correcta = (seleccion == pregunta.getCorrecta());
                Guardador.guardarQuiz(
                        pregunta.getPregunta() + " -> " +
                                seleccion + " (" + (correcta ? "CORRECTA" : "INCORRECTA") + ")"
                );
                return correcta ? "CORRECTA" : "INCORRECTA";
        }
        return "ERROR";
    }
}