package es.udc.ws.app.client.ui;

import es.udc.ws.app.client.service.ClientAppService;
import es.udc.ws.app.client.service.ClientAppServiceFactory;
import es.udc.ws.app.client.service.dto.ClientEncuestaDto;
import es.udc.ws.app.client.service.dto.ClientRespuestaDto;
import es.udc.ws.app.client.service.exceptions.ClientFechaFinInvalidaException;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AppServiceClient {

    public static void main(String[] args) {

        if (args.length == 0) {
            printUsageAndExit();
        }

        ClientAppService clientService = ClientAppServiceFactory.getService();

        if ("-addEncuesta".equalsIgnoreCase(args[0])) {
            validateArgs(args, 3, new int[]{});

            // [FUNC-1] Crear Encuesta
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

        } else if ("-findEncuesta".equalsIgnoreCase(args[0])) {
            validateArgs(args, 2, new int[]{1});

            // [FUNC-3] Buscar Encuesta por ID
            try {
                Long id = Long.parseLong(args[1]);
                ClientEncuestaDto encuesta = clientService.findEncuesta(id);

                System.out.println("Datos de la encuesta ID " + id + ":");
                System.out.println("  Pregunta: " + encuesta.getPregunta());
                System.out.println("  Fecha Fin: " + encuesta.getFechaFinalizacion());
                System.out.println("  Cancelada: " + encuesta.isCancelado());
                System.out.println("  Total Respuestas: " + (encuesta.getRespuestasPositivas() + encuesta.getRespuestasNegativas()));
                System.out.println("  Respuestas Positivas: " + encuesta.getRespuestasPositivas());

            } catch (InstanceNotFoundException e) {
                System.err.println("Error: No se ha encontrado ninguna encuesta con el ID " + args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Error: El ID de la encuesta debe ser un número entero.");
            } catch (Exception e) {
                e.printStackTrace(System.err);
            }

        } else if ("-getRespuestas".equalsIgnoreCase(args[0])) {
            validateArgs(args, 3, new int[]{1});

            // [FUNC-6] Obtener Respuestas
            try {
                Long idEncuesta = Long.parseLong(args[1]);
                boolean soloPositivas = Boolean.parseBoolean(args[2]);

                List<ClientRespuestaDto> respuestas = clientService.getRespuestas(idEncuesta, soloPositivas);

                System.out.println("Encontradas " + respuestas.size() + " respuestas para la encuesta " + idEncuesta + ":");
                for (ClientRespuestaDto r : respuestas) {
                    System.out.println("  - [" + r.getFechaRespuesta() + "] " +
                            r.getEmailEmpleado() + ": " +
                            (r.isPositiva() ? "POSITIVA" : "NEGATIVA"));
                }

            } catch (InstanceNotFoundException e) {
                System.err.println("Error: " + e.getMessage());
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
                "    -addEncuesta <pregunta> <fechaFin (YYYY-MM-DDTHH:MM:SS)>\n" +
                "    -findEncuesta <idEncuesta>\n" +
                "    -findEncuestas [palabraClave]\n" +
                "    -responderEncuesta <idEncuesta> <email> <esPositiva>\n" +
                "    -cancelarEncuesta <idEncuesta>\n" +
                "    -getRespuestas <idEncuesta> <soloPositivas>\n");
    }
}