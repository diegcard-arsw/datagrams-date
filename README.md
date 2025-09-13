# Datagrams Date (Java 21, Maven)

Servidor y cliente UDP (Datagramas) que reportan/consumen la hora actual del servidor.

- Servidor (`org.arsw.TimeServer`): escucha en UDP puerto 45000 y responde la hora actual en formato ISO-8601 a cualquier datagrama recibido.
- Cliente (`org.arsw.TimeClient`): envía una solicitud cada 5 segundos, muestra la hora cuando la recibe y, si no hay respuesta, mantiene la última hora válida.

## Requisitos

- Java 21
- Maven 3.8+

## Compilar

```powershell
mvn -q -e -DskipTests package
```

## Ejecutar

En una terminal, inicie el servidor:

```powershell
mvn -q exec:java@server
```

En otra terminal, inicie el cliente:

```powershell
mvn -q exec:java@client
```

Prueba sugerida:

- Con el cliente corriendo, apague el servidor (Ctrl+C); el cliente conservará la última hora recibida.
- Vuelva a iniciar el servidor y verá que el cliente vuelve a actualizarse en el siguiente ciclo.

## Detalles técnicos

- Puerto UDP: 45000
- Tamaño de buffer: 256 bytes
- Intervalo de consulta del cliente: 5 segundos (timeout de recepción: 3 segundos)

## Notas

- El formato de hora es ISO-8601 con zona horaria del servidor (ej. `2025-09-12T15:43:21.123-05:00[America/Bogota]`).
- El cliente no se detiene ante caídas del servidor; reintenta periódicamente.

## Pruebas

![Pruebas](./img/time-test.png)

## Autor

Diego Cárdenas