package es.udc.ws.app.client.ui;

import es.udc.ws.app.client.service.ClientAppService;
import es.udc.ws.app.client.service.ClientAppServiceFactory;
import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.app.client.service.exceptions.ClientFechaFinInvalidaException;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class AppServiceClient {

    public static void main(String[] args) {

        if (args.length == 0) {
            printUsageAndExit();
        }

        ClientAppService clientService = ClientAppServiceFactory.getService();

        if ("-addEncuesta".equalsIgnoreCase(args[0])) {
            validateArgs(args, 3, new int[]{});

            // [FUNC-1] crear encuesta
            // args[1] = pregunta
            // args[2] = fechaFin (formato ISO-8601, ej: 2025-12-31T23:59:00)
            try {
                LocalDateTime fechaFin = LocalDateTime.parse(args[2]);
                ClientEncuestaDto encuestaDto = new ClientEncuestaDto(null, args[1], fechaFin, false, 0, 0);

                Long id = clientService.addEncuesta(encuestaDto);

                System.out.println("Encuesta creada con éxito. ID: " + id);

            } catch (DateTimeParseException e) {
                System.err.println("Error: La fecha debe cumplir el formato ISO-8601 (ej: 2025-12-31T23:59:00)");
            } catch (InputValidationException | ClientFechaFinInvalidaException e) {
                System.err.println("Error al crear la encuesta: " + e.getMessage());
            } catch (Exception e) {
                e.printStackTrace(System.err);
            }

        } else {
            printUsageAndExit();
        }
    }

    public static void validateArgs(String[] args, int expectedArgs, int[] numericArguments) {
        if (expectedArgs != args.length) {
            printUsageAndExit();
        }
        for (int i = 0; i < numericArguments.length; i++) {
            int position = numericArguments[i];
            try {
                Double.parseDouble(args[position]);
            } catch (NumberFormatException n) {
                printUsageAndExit();
            }
        }
    }

    public static void printUsageAndExit() {
        printUsage();
        System.exit(-1);
    }

    public static void printUsage() {
        System.err.println("Uso del programa:\n" +
                "    -addEncuesta <pregunta> <fechaFin (YYYY-MM-DDTHH:MM:SS)>\n");
    }
}