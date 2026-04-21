package cliente;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class ClienteUDP {

    private DatagramSocket socket;
    private InetAddress servidor;
    private int puerto = 5000;

    public ClienteUDP() throws Exception {
        socket = new DatagramSocket();
        socket.setSoTimeout(3000);
        servidor = InetAddress.getByName("localhost");
    }

    public String enviar(String msg) {

        try {
            byte[] datos = msg.getBytes(StandardCharsets.UTF_8);
            DatagramPacket envio = new DatagramPacket(datos, datos.length, servidor, puerto);
            socket.send(envio);

            byte[] buffer = new byte[1024];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);

            return new String(respuesta.getData(), 0, respuesta.getLength(), StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "ERROR";
        }
    }
}