package es.udc.ws.app.test.model.appservice;

import es.udc.ws.app.model.appservice.AppService;
import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.appservice.exceptions.EncuestaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.FechaDeRespuestaExpiradaException;
import es.udc.ws.app.model.appservice.exceptions.*;
import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.model.encuesta.SqlEncuestaDao;
import es.udc.ws.app.model.encuesta.SqlEncuestaDaoFactory;
import es.udc.ws.app.model.respuesta.Respuesta;
import es.udc.ws.app.model.respuesta.SqlRespuestaDao;
import es.udc.ws.app.model.respuesta.SqlRespuestaDaoFactory;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.sql.DataSourceLocator;
import es.udc.ws.util.sql.SimpleDataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static es.udc.ws.app.model.util.ModelConstants.APP_DATA_SOURCE;
import static org.junit.jupiter.api.Assertions.*;

public class AppServiceTest {

    private static AppService appService = null;
    private static SqlEncuestaDao encuestaDao = null;
    private static SqlRespuestaDao respuestaDao = null;

    private final long NON_EXISTENT_ENCUESTA_ID = -1;
    private final String USER_EMAIL_1 = "user1@test.com";
    private final String USER_EMAIL_2 = "user2@test.com";

    @BeforeAll
    public static void init() {

        try {
            DataSource dataSource = new SimpleDataSource();

            System.setProperty("java.naming.factory.initial", "es.udc.ws.util.sql.SimpleContextFactory");

            DataSourceLocator.addDataSource(APP_DATA_SOURCE, dataSource);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        appService = AppServiceFactory.getService();
        encuestaDao = SqlEncuestaDaoFactory.getDao();
        respuestaDao = SqlRespuestaDaoFactory.getDao();
    }

    //AUX

    private Encuesta getValidEncuesta(String pregunta) {
        return new Encuesta(pregunta, LocalDateTime.now().plusDays(2));
    }

    private Encuesta createEncuesta(Encuesta encuesta) {
        try {
            return appService.createEncuesta(encuesta);
        } catch (InputValidationException | FechaFinInvalidaException e) {
            throw new RuntimeException(e);
        }
    }

    private void removeEncuesta(Long encuestaId) {
        DataSource dataSource = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
        try (Connection connection = dataSource.getConnection()) {
            try {
                connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                connection.setAutoCommit(false);
                encuestaDao.remove(connection, encuestaId); // Asume que este método existe
                connection.commit();
            } catch (InstanceNotFoundException e) {
                connection.commit();
                // No lanzamos excepción si no se encuentra, ya que el objetivo es limpiar
            } catch (SQLException e) {
                connection.rollback();
                throw new RuntimeException(e);
            } catch (RuntimeException | Error e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateEncuesta(Encuesta encuesta) {
        DataSource dataSource = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
        try (Connection connection = dataSource.getConnection()) {
            try {
                connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                connection.setAutoCommit(false);
                encuestaDao.update(connection, encuesta); // Asume que este método existe
                connection.commit();
            } catch (InstanceNotFoundException e) {
                connection.commit();
                throw new RuntimeException(e);
            } catch (SQLException e) {
                connection.rollback();
                throw new RuntimeException(e);
            } catch (RuntimeException | Error e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    //FUNC-1

    @Test
    public void testCreateEncuesta() throws InputValidationException, FechaFinInvalidaException, SQLException {

        Encuesta encuesta = getValidEncuesta("Pregunta de prueba");
        Encuesta createdEncuesta = null;

        try {
            LocalDateTime beforeCreation = LocalDateTime.now().withNano(0);
            createdEncuesta = appService.createEncuesta(encuesta);
            LocalDateTime afterCreation = LocalDateTime.now().withNano(0);

            assertNotNull(createdEncuesta.getEncuestaId());
            assertEquals(encuesta.getPregunta(), createdEncuesta.getPregunta());
            assertEquals(encuesta.getFechaFinalizacion(), createdEncuesta.getFechaFinalizacion());
            assertFalse(createdEncuesta.isCancelado());
            assertEquals(0, createdEncuesta.getRespuestasPositivas());
            assertEquals(0, createdEncuesta.getRespuestasNegativas());

            assertTrue(createdEncuesta.getFechaCreacion().isAfter(beforeCreation) || createdEncuesta.getFechaCreacion().isEqual(beforeCreation));
            assertTrue(createdEncuesta.getFechaCreacion().isBefore(afterCreation) || createdEncuesta.getFechaCreacion().isEqual(afterCreation));

        } finally {
            if (createdEncuesta != null) {
                removeEncuesta(createdEncuesta.getEncuestaId());
            }
        }
    }

    @Test
    public void testCreateEncuestaInvalidDatos() {

        assertThrows(InputValidationException.class, () -> {
            Encuesta encuesta = getValidEncuesta("Pregunta de prueba");
            encuesta.setPregunta(null);
            appService.createEncuesta(encuesta);
        });

        assertThrows(InputValidationException.class, () -> {
            Encuesta encuesta = getValidEncuesta("Pregunta de prueba");
            encuesta.setPregunta("");
            appService.createEncuesta(encuesta);
        });

        assertThrows(InputValidationException.class, () -> {
            Encuesta encuesta = getValidEncuesta("Pregunta de prueba");
            encuesta.setFechaFinalizacion(null);
            appService.createEncuesta(encuesta);
        });
    }

    @Test
    public void testCreateEncuestaFechaPasada() {

        assertThrows(FechaFinInvalidaException.class, () -> {
            LocalDateTime fechaPasada = LocalDateTime.now().minusMinutes(1);
            Encuesta encuesta = new Encuesta("Pregunta con fecha pasada", fechaPasada);
            appService.createEncuesta(encuesta);
        });

        assertThrows(FechaFinInvalidaException.class, () -> {
            LocalDateTime fechaActual = LocalDateTime.now();
            Encuesta encuesta = new Encuesta("Pregunta con fecha actual", fechaActual);
            appService.createEncuesta(encuesta);
        });
    }

    //FUNC-3

    @Test
    public void testFindEncuestaPorId_Encontrada() throws InstanceNotFoundException {
        Encuesta encuesta = getValidEncuesta("Pregunta find ID");
        Encuesta createdEncuesta = null;
        try {
            createdEncuesta = createEncuesta(encuesta);
            Encuesta foundEncuesta = appService.findEncuesta(createdEncuesta.getEncuestaId());
            assertEquals(createdEncuesta, foundEncuesta);
            assertEquals(encuesta.getPregunta(), foundEncuesta.getPregunta());
        } finally {
            if (createdEncuesta != null) {
                removeEncuesta(createdEncuesta.getEncuestaId());
            }
        }
    }

    @Test
    public void testFindEncuestaPorId_NoEncontrada() {
        assertThrows(InstanceNotFoundException.class, () -> {
            appService.findEncuesta(NON_EXISTENT_ENCUESTA_ID);
        });
    }

    @Test
    public void testFindEncuestasKeywordsVacia() throws InputValidationException {
        List<Encuesta> encuestas = new ArrayList<>();
        Encuesta e1 = null;
        Encuesta e2 = null;

        try {
            e1 = createEncuesta(getValidEncuesta("Pregunta A"));
            encuestas.add(e1);
            try { Thread.sleep(1001); } catch (InterruptedException ex) {}
            e2 = createEncuesta(getValidEncuesta("Pregunta B"));
            encuestas.add(e2);

            // Al buscar con cadena vacía, deben salir todas
            List<Encuesta> found = appService.findEncuestas("", false);
            assertEquals(2, found.size());
            assertEquals(e2, found.get(0));
            assertEquals(e1, found.get(1));

        } finally {
            for (Encuesta e : encuestas) {
                if (e != null) removeEncuesta(e.getEncuestaId());
            }
        }
    }

    @Test
    public void testFindEncuestasSoloFuturas() throws InputValidationException, InstanceNotFoundException {
        Encuesta eFutura = null;
        Encuesta ePasada = null;

        try {
            //  encuesta que finaliza en 2 días (FUTURA)
            eFutura = createEncuesta(getValidEncuesta("Encuesta Futura"));

            //  encuesta y forzamos su fecha a ser PASADA
            // (No podemos crearla directamente con fecha pasada por la validación de createEncuesta)
            ePasada = createEncuesta(getValidEncuesta("Encuesta Pasada"));
            ePasada.setFechaFinalizacion(LocalDateTime.now().minusDays(1));
            updateEncuesta(ePasada); // Usamos el helper de update

            // buscamos solo futuras
            List<Encuesta> foundFuturas = appService.findEncuestas("", true);
            assertEquals(1, foundFuturas.size());
            assertTrue(foundFuturas.contains(eFutura));
            assertFalse(foundFuturas.contains(ePasada));

            // Buscamos todas (sin filtro de fecha)
            List<Encuesta> foundTodas = appService.findEncuestas("", false);
            assertEquals(2, foundTodas.size());
            assertTrue(foundTodas.contains(eFutura));
            assertTrue(foundTodas.contains(ePasada));

        } finally {
            if (eFutura != null) removeEncuesta(eFutura.getEncuestaId());
            if (ePasada != null) removeEncuesta(ePasada.getEncuestaId());
        }
    }

    @Test
    public void testResponderEncuesta()
            throws InputValidationException, InstanceNotFoundException,
            EncuestaCanceladaException, FechaDeRespuestaExpiradaException {
        Encuesta e = null;
        try {
            e = createEncuesta(getValidEncuesta("Pregunta para responder"));

            // usuario 1 responde Positivo
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true);

            Encuesta eActualizada = appService.findEncuesta(e.getEncuestaId());
            assertEquals(1, eActualizada.getRespuestasPositivas());
            assertEquals(0, eActualizada.getRespuestasNegativas());

            // usuario 2 responde Negativo
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_2, false);
            eActualizada = appService.findEncuesta(e.getEncuestaId());
            assertEquals(1, eActualizada.getRespuestasPositivas());
            assertEquals(1, eActualizada.getRespuestasNegativas());

        } finally {
            if (e != null) {
                // El remove de Encuesta debe borrar en cascada las Respuestas (ON DELETE CASCADE en el SQL)
                removeEncuesta(e.getEncuestaId());
            }
        }
    }

    @Test
    public void testResponderEncuestaDosVeces()
            throws InputValidationException, InstanceNotFoundException,
            EncuestaCanceladaException, FechaDeRespuestaExpiradaException {
        Encuesta e = null;
        try {
            e = createEncuesta(getValidEncuesta("Pregunta para responder dos veces"));

            // usuario 1 responde Positivo
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true);
            Encuesta eActualizada = appService.findEncuesta(e.getEncuestaId());
            assertEquals(1, eActualizada.getRespuestasPositivas());
            assertEquals(0, eActualizada.getRespuestasNegativas());

            // mismo usuario cambia el voto
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, false);
            eActualizada = appService.findEncuesta(e.getEncuestaId());
            assertEquals(0, eActualizada.getRespuestasPositivas());
            assertEquals(1, eActualizada.getRespuestasNegativas());

            // mismo usuario responde otra vez lo mismo (no debe cambiar contador)
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, false);
            eActualizada = appService.findEncuesta(e.getEncuestaId());
            assertEquals(0, eActualizada.getRespuestasPositivas());
            assertEquals(1, eActualizada.getRespuestasNegativas());

        } finally {
            if (e != null) {
                removeEncuesta(e.getEncuestaId());
            }
        }
    }

    @Test
    public void testResponderEncuestaValidaciones() throws InstanceNotFoundException {
        Encuesta eTest = null;

        try {
            // Test Encuesta Inexistente
            assertThrows(InstanceNotFoundException.class, () -> {
                appService.responderEncuesta(NON_EXISTENT_ENCUESTA_ID, USER_EMAIL_1, true);
            });

            eTest = createEncuesta(getValidEncuesta("Test validaciones"));

            // Test Email Inválido (null)
            Encuesta finalETest1 = eTest;
            assertThrows(InputValidationException.class, () -> {
                appService.responderEncuesta(finalETest1.getEncuestaId(), null, true);
            });
            // Test Email Inválido (vacío)
            assertThrows(InputValidationException.class, () -> {
                appService.responderEncuesta(finalETest1.getEncuestaId(), " ", true);
            });

            // Test Encuesta Cancelada
            eTest.setCancelado(true);
            updateEncuesta(eTest);

            Encuesta finalETest2 = eTest;
            assertThrows(EncuestaCanceladaException.class, () -> {
                appService.responderEncuesta(finalETest2.getEncuestaId(), USER_EMAIL_1, true);
            });

            // Des-cancelamos para el siguiente test
            eTest.setCancelado(false);
            updateEncuesta(eTest);

            // Test Encuesta Expirada
            eTest.setFechaFinalizacion(LocalDateTime.now().minusSeconds(1)); // Expirada por poco
            updateEncuesta(eTest);

            Encuesta finalETest3 = eTest;
            assertThrows(FechaDeRespuestaExpiradaException.class, () -> {
                appService.responderEncuesta(finalETest3.getEncuestaId(), USER_EMAIL_1, true);
            });

        } finally {
            if (eTest != null) removeEncuesta(eTest.getEncuestaId());
        }
    }

    //FUNC-5
    @Test
    public void testCancelarEncuesta()
            throws InstanceNotFoundException, EncuestaYaCanceladaException, EncuestaYaExpiradaException {
        Encuesta e = null;
        try {
            e = createEncuesta(getValidEncuesta("Pregunta para cancelar"));
            assertFalse(e.isCancelado());

            appService.cancelarEncuesta(e.getEncuestaId());

            Encuesta eCancelada = appService.findEncuesta(e.getEncuestaId());
            assertTrue(eCancelada.isCancelado());

        } finally {
            if (e != null) {
                removeEncuesta(e.getEncuestaId());
            }
        }
    }

    @Test
    public void testCancelarEncuestaNoEncontrada() {
        assertThrows(InstanceNotFoundException.class, () -> {
            appService.cancelarEncuesta(NON_EXISTENT_ENCUESTA_ID);
        });
    }

    @Test
    public void testCancelarEncuestaYaCancelada()
            throws InstanceNotFoundException, EncuestaYaCanceladaException, EncuestaYaExpiradaException {
        Encuesta e = null;
        try {
            e = createEncuesta(getValidEncuesta("Pregunta doble cancel"));
            appService.cancelarEncuesta(e.getEncuestaId());

            Encuesta finalE = e;
            assertThrows(EncuestaYaCanceladaException.class, () -> {
                appService.cancelarEncuesta(finalE.getEncuestaId());
            });

        } finally {
            if (e != null) {
                removeEncuesta(e.getEncuestaId());
            }
        }
    }

    @Test
    public void testCancelarEncuestaExpirada() throws InstanceNotFoundException {
        Encuesta e = null;
        try {
            e = createEncuesta(getValidEncuesta("Pregunta expira"));

            e.setFechaFinalizacion(LocalDateTime.now().minusSeconds(1));
            updateEncuesta(e);

            Encuesta finalE = e;
            assertThrows(EncuestaYaExpiradaException.class, () -> {
                appService.cancelarEncuesta(finalE.getEncuestaId());
            });

        } finally {
            if (e != null) {
                removeEncuesta(e.getEncuestaId());
            }
        }
    }

    //FUNC-6
    @Test
    public void testGetRespuestas()
            throws InstanceNotFoundException, InputValidationException,
            EncuestaCanceladaException, FechaDeRespuestaExpiradaException {
        Encuesta e = null;
        try{
            e = createEncuesta(getValidEncuesta("Pregunta para F6"));

            //añadir respuesta
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true);
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_2, false);

            //probamos getRespuestas (todas)
            List<Respuesta> todasRespuestas = appService.getRespuestas(e.getEncuestaId(), false);
            assertEquals(2, todasRespuestas.size());

            //ahora con solo positivas
            List<Respuesta> respuestasPositivas = appService.getRespuestas(e.getEncuestaId(), true);
            assertEquals(1, respuestasPositivas.size());
            assertTrue(respuestasPositivas.get(0).isPositiva());
            assertEquals(USER_EMAIL_1, respuestasPositivas.get(0).getEmailEmpleado());
        }finally {
            if (e != null) {
                removeEncuesta(e.getEncuestaId());  //borramos en cascada las respuestas
            }
        }
    }

    @Test
    public void testGetRespuestasEncuestaVacia() throws InstanceNotFoundException {
        Encuesta e = null;
        try {
            e = createEncuesta(getValidEncuesta("Pregunta F6 vacía"));

            // probamos getRespuestas (todas)
            List<Respuesta> todasRespuestas = appService.getRespuestas(e.getEncuestaId(), false);
            assertTrue(todasRespuestas.isEmpty());

            // probar ahora solo positivas
            List<Respuesta> respuestasPositivas = appService.getRespuestas(e.getEncuestaId(), true);
            assertTrue(respuestasPositivas.isEmpty());

        } finally {
            if (e != null) {
                removeEncuesta(e.getEncuestaId());
            }
        }
    }

    @Test
    public void testGetRespuestasEncuestaNoEncontrada() {
        assertThrows(InstanceNotFoundException.class, () -> {
            appService.getRespuestas(NON_EXISTENT_ENCUESTA_ID, false);
        });
        assertThrows(InstanceNotFoundException.class, () -> {
            appService.getRespuestas(NON_EXISTENT_ENCUESTA_ID, true);
        });
    }

}
