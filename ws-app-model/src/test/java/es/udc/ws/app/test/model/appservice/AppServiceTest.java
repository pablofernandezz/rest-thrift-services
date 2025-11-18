package es.udc.ws.app.test.model.appservice;

import es.udc.ws.app.model.appservice.AppService;
import es.udc.ws.app.model.appservice.AppServiceFactory;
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
                encuestaDao.remove(connection, encuestaId);
                connection.commit();
            } catch (InstanceNotFoundException e) {
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void removeRespuesta(Long respuestaId) {
        DataSource dataSource = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
        try (Connection connection = dataSource.getConnection()) {
            try {
                connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                connection.setAutoCommit(false);
                respuestaDao.remove(connection, respuestaId);
                connection.commit();
            } catch (InstanceNotFoundException e) {
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw new RuntimeException(e);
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
                encuestaDao.update(connection, encuesta);
                connection.commit();
            } catch (InstanceNotFoundException e) {
                connection.commit();
                throw new RuntimeException(e);
            } catch (SQLException e) {
                connection.rollback();
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Test
    public void testCreateEncuesta() {
        Encuesta encuesta = getValidEncuesta("Pregunta de prueba");
        Encuesta createdEncuesta = null;
        try {
            LocalDateTime before = LocalDateTime.now().withNano(0);
            createdEncuesta = appService.createEncuesta(encuesta);
            LocalDateTime after = LocalDateTime.now().withNano(0);

            assertNotNull(createdEncuesta.getEncuestaId());
            assertEquals(encuesta.getPregunta(), createdEncuesta.getPregunta());
            assertEquals(encuesta.getFechaFinalizacion(), createdEncuesta.getFechaFinalizacion());
            assertFalse(createdEncuesta.isCancelado());
            assertEquals(0, createdEncuesta.getRespuestasPositivas());
            assertEquals(0, createdEncuesta.getRespuestasNegativas());
            assertTrue(createdEncuesta.getFechaCreacion().compareTo(before) >= 0);
            assertTrue(createdEncuesta.getFechaCreacion().compareTo(after) <= 0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (createdEncuesta != null) removeEncuesta(createdEncuesta.getEncuestaId());
        }
    }

    @Test
    public void testCreateEncuestaPreguntaNull() {
        Encuesta encuesta = getValidEncuesta(null);
        assertThrows(InputValidationException.class, () -> appService.createEncuesta(encuesta));
    }

    @Test
    public void testCreateEncuestaPreguntaVacia() {
        Encuesta encuesta = getValidEncuesta("");
        assertThrows(InputValidationException.class, () -> appService.createEncuesta(encuesta));
    }

    @Test
    public void testCreateEncuestaFechaNull() {
        Encuesta encuesta = getValidEncuesta("Test");
        encuesta.setFechaFinalizacion(null);
        assertThrows(InputValidationException.class, () -> appService.createEncuesta(encuesta));
    }

    @Test
    public void testCreateEncuestaFechaPasada() {
        Encuesta encuesta = new Encuesta("Test", LocalDateTime.now().minusMinutes(1));
        assertThrows(FechaFinInvalidaException.class, () -> appService.createEncuesta(encuesta));
    }


    @Test
    public void testFindEncuesta() throws InstanceNotFoundException {
        Encuesta encuesta = createEncuesta(getValidEncuesta("Test Find"));
        try {
            Encuesta found = appService.findEncuesta(encuesta.getEncuestaId());
            assertEquals(encuesta, found);
        } finally {
            removeEncuesta(encuesta.getEncuestaId());
        }
    }

    @Test
    public void testFindEncuestaNotFound() {
        assertThrows(InstanceNotFoundException.class, () -> appService.findEncuesta(NON_EXISTENT_ENCUESTA_ID));
    }


    @Test
    public void testFindEncuestas() {
        List<Encuesta> encuestas = new ArrayList<>();
        try {
            encuestas.add(createEncuesta(getValidEncuesta("Java")));
            try { Thread.sleep(1001); } catch (InterruptedException e) {}
            encuestas.add(createEncuesta(getValidEncuesta("Python")));

            List<Encuesta> found = appService.findEncuestas("java", false);
            assertEquals(1, found.size());
            assertEquals(encuestas.get(0), found.get(0));

            found = appService.findEncuestas("", false);
            assertEquals(2, found.size());
            assertEquals(encuestas.get(1), found.get(0));
            assertEquals(encuestas.get(0), found.get(1));

        } finally {
            for (Encuesta e : encuestas) removeEncuesta(e.getEncuestaId());
        }
    }


    @Test
    public void testResponderEncuesta() throws Exception {
        Encuesta e = createEncuesta(getValidEncuesta("Responder"));
        Long idRespuesta = null;
        try {
            LocalDateTime before = LocalDateTime.now().withNano(0);
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true);
            LocalDateTime after = LocalDateTime.now().withNano(0);

            List<Respuesta> respuestas = appService.getRespuestas(e.getEncuestaId(), false);
            assertEquals(1, respuestas.size());
            Respuesta respuesta = respuestas.get(0);
            idRespuesta = respuesta.getIdRespuesta();

            assertEquals(USER_EMAIL_1, respuesta.getEmailEmpleado());
            assertTrue(respuesta.isPositiva());
            assertEquals(e.getEncuestaId(), respuesta.getIdEncuesta());
            assertTrue(respuesta.getFechaRespuesta().compareTo(before) >= 0);
            assertTrue(respuesta.getFechaRespuesta().compareTo(after) <= 0);

            Encuesta eFound = appService.findEncuesta(e.getEncuestaId());
            assertEquals(1, eFound.getRespuestasPositivas());
            assertEquals(0, eFound.getRespuestasNegativas());

        } finally {
            if (idRespuesta != null) removeRespuesta(idRespuesta);
            removeEncuesta(e.getEncuestaId());
        }
    }

    @Test
    public void testResponderEncuestaDosVeces() throws Exception {
        Encuesta e = createEncuesta(getValidEncuesta("Responder Twice"));
        Long idR1 = null;
        try {
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true);

            idR1 = appService.getRespuestas(e.getEncuestaId(), false).get(0).getIdRespuesta();

            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, false);

            List<Respuesta> respuestas = appService.getRespuestas(e.getEncuestaId(), false);
            assertEquals(1, respuestas.size());
            assertFalse(respuestas.get(0).isPositiva());

            Encuesta eFound = appService.findEncuesta(e.getEncuestaId());
            assertEquals(0, eFound.getRespuestasPositivas());
            assertEquals(1, eFound.getRespuestasNegativas());

        } finally {
            if (idR1 != null) removeRespuesta(idR1);
            removeEncuesta(e.getEncuestaId());
        }
    }


    @Test
    public void testResponderEncuestaNotFound() {
        assertThrows(InstanceNotFoundException.class, () ->
                appService.responderEncuesta(NON_EXISTENT_ENCUESTA_ID, USER_EMAIL_1, true));
    }

    @Test
    public void testResponderEncuestaEmailNull() {
        Encuesta e = createEncuesta(getValidEncuesta("Test Email"));
        try {
            assertThrows(InputValidationException.class, () ->
                    appService.responderEncuesta(e.getEncuestaId(), null, true));
        } finally {
            removeEncuesta(e.getEncuestaId());
        }
    }

    @Test
    public void testResponderEncuestaEmailVacio() {
        Encuesta e = createEncuesta(getValidEncuesta("Test Email"));
        try {
            assertThrows(InputValidationException.class, () ->
                    appService.responderEncuesta(e.getEncuestaId(), "", true));
        } finally {
            removeEncuesta(e.getEncuestaId());
        }
    }

    @Test
    public void testResponderEncuestaCancelada() {
        Encuesta e = createEncuesta(getValidEncuesta("Test Cancelada"));
        try {
            appService.cancelarEncuesta(e.getEncuestaId());
            assertThrows(EncuestaCanceladaException.class, () ->
                    appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            removeEncuesta(e.getEncuestaId());
        }
    }

    @Test
    public void testResponderEncuestaExpirada() {
        Encuesta e = createEncuesta(getValidEncuesta("Test Expirada"));
        try {
            e.setFechaFinalizacion(LocalDateTime.now().minusSeconds(1));
            updateEncuesta(e);
            assertThrows(FechaDeRespuestaExpiradaException.class, () ->
                    appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true));
        } finally {
            removeEncuesta(e.getEncuestaId());
        }
    }


    @Test
    public void testCancelarEncuesta() throws Exception {
        Encuesta e = createEncuesta(getValidEncuesta("Cancelar"));
        try {
            appService.cancelarEncuesta(e.getEncuestaId());
            Encuesta found = appService.findEncuesta(e.getEncuestaId());
            assertTrue(found.isCancelado());
        } finally {
            removeEncuesta(e.getEncuestaId());
        }
    }

    @Test
    public void testCancelarEncuestaYaCancelada() {
        Encuesta e = createEncuesta(getValidEncuesta("Cancelar Twice"));
        try {
            appService.cancelarEncuesta(e.getEncuestaId());
            assertThrows(EncuestaYaCanceladaException.class, () ->
                    appService.cancelarEncuesta(e.getEncuestaId()));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        } finally {
            removeEncuesta(e.getEncuestaId());
        }
    }

    @Test
    public void testCancelarEncuestaExpirada() {
        Encuesta e = createEncuesta(getValidEncuesta("Cancelar Expirada"));
        try {
            e.setFechaFinalizacion(LocalDateTime.now().minusSeconds(1));
            updateEncuesta(e);
            assertThrows(EncuestaYaExpiradaException.class, () ->
                    appService.cancelarEncuesta(e.getEncuestaId()));
        } finally {
            removeEncuesta(e.getEncuestaId());
        }
    }


    @Test
    public void testGetRespuestas() throws Exception {
        Encuesta e = createEncuesta(getValidEncuesta("Get Respuestas"));
        List<Long> idsRespuestas = new ArrayList<>();
        try {
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_1, true);
            try { Thread.sleep(1001); } catch (InterruptedException ex) {}
            appService.responderEncuesta(e.getEncuestaId(), USER_EMAIL_2, false);

            List<Respuesta> respuestas = appService.getRespuestas(e.getEncuestaId(), false);
            assertEquals(2, respuestas.size());
            assertEquals(USER_EMAIL_2, respuestas.get(0).getEmailEmpleado());

            for(Respuesta r : respuestas) idsRespuestas.add(r.getIdRespuesta());

            List<Respuesta> positivas = appService.getRespuestas(e.getEncuestaId(), true);
            assertEquals(1, positivas.size());
            assertEquals(USER_EMAIL_1, positivas.get(0).getEmailEmpleado());

        } finally {
            for(Long id : idsRespuestas) removeRespuesta(id);
            removeEncuesta(e.getEncuestaId());
        }
    }
}