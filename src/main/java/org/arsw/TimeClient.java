package org.arsw;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Cliente UDP que solicita la hora al servidor cada 5 segundos.
 * Si no recibe respuesta, mantiene y muestra la última hora válida.
 */
public class TimeClient {

    public static final String SERVER_HOST = "127.0.0.1";
    public static final int SERVER_PORT = 45000;
    public static final int BUFFER_SIZE = 256;
    public static final int SOCKET_TIMEOUT_MS = 3000; // 3s para no bloquear indefinidamente
    public static final long PERIOD_SECONDS = 5; // 5s entre consultas

    public static void main(String[] args) {
        System.out.printf("[TimeClient] Consultando a %s:%d cada %d s...%n", SERVER_HOST, SERVER_PORT, PERIOD_SECONDS);

        final AtomicReference<String> lastTime = new AtomicReference<>(null);
        final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "time-client-scheduler");
            t.setDaemon(false);
            return t;
        });

        try {
            DatagramSocket socket = new DatagramSocket();
            socket.setSoTimeout(SOCKET_TIMEOUT_MS);
            InetAddress address = InetAddress.getByName(SERVER_HOST);

            // Cierre ordenado en Ctrl+C
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("[TimeClient] Apagando...");
                scheduler.shutdownNow();
                socket.close();
            }));

            scheduler.scheduleWithFixedDelay(() -> {
                try {
                    // Enviar solicitud
                    byte[] msg = "TIME?".getBytes(StandardCharsets.UTF_8);
                    DatagramPacket request = new DatagramPacket(msg, msg.length, address, SERVER_PORT);
                    socket.send(request);

                    // Esperar respuesta
                    byte[] buf = new byte[BUFFER_SIZE];
                    DatagramPacket response = new DatagramPacket(buf, buf.length);
                    socket.receive(response);

                    String serverTime = new String(response.getData(), 0, response.getLength(), StandardCharsets.UTF_8);
                    lastTime.set(serverTime);
                    System.out.println("[TimeClient] Hora del servidor: " + serverTime);
                } catch (SocketTimeoutException ste) {
                    String prev = lastTime.get();
                    if (prev == null) {
                        String local = ZonedDateTime.now().format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
                        System.out.println("[TimeClient] Sin respuesta. Manteniendo sin hora remota. Local: " + local);
                    } else {
                        System.out.println("[TimeClient] Sin respuesta. Manteniendo última hora recibida: " + prev);
                    }
                } catch (IOException e) {
                    System.err.println("[TimeClient] Error de E/S: " + e.getMessage());
                }
            }, 0, PERIOD_SECONDS, TimeUnit.SECONDS);

        } catch (IOException e) {
            System.err.println("[TimeClient] Error creando socket: " + e.getMessage());
            scheduler.shutdownNow();
        }
    }
}
