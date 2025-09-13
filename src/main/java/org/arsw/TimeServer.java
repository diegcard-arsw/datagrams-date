package org.arsw;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Servidor UDP que responde la hora actual del servidor en formato ISO-8601.
 *
 * Protocolo simple:
 * - El cliente envía un datagrama (contenido irrelevante, puede ser "TIME?").
 * - El servidor responde con la hora actual (ej. 2025-09-12T15:43:21.123-05:00[America/Bogota]).
 */
public class TimeServer {

    public static final int PORT = 45000;
    public static final int BUFFER_SIZE = 256;

    public static void main(String[] args) {
        System.out.println("[TimeServer] Iniciando en puerto " + PORT + " (UDP)...");
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] buf = new byte[BUFFER_SIZE];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                // Espera bloqueante por un datagrama
                socket.receive(packet);

                InetAddress clientAddress = packet.getAddress();
                int clientPort = packet.getPort();

                String now = ZonedDateTime.now().format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
                byte[] response = now.getBytes(StandardCharsets.UTF_8);

                DatagramPacket responsePacket = new DatagramPacket(
                        response, response.length, clientAddress, clientPort);
                socket.send(responsePacket);

                System.out.printf("[TimeServer] Respondido %s a %s:%d%n", now, clientAddress.getHostAddress(), clientPort);
            }
        } catch (IOException e) {
            System.err.println("[TimeServer] Error: " + e.getMessage());
        }
    }
}
