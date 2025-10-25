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
import java.util.Arrays;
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
    private final String USER_EMAIL_3 = "user3@test.com";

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

}
