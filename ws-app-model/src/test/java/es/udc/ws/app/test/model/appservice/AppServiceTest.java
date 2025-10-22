/*
package es.udc.ws.app.test.model.appservice;


import es.udc.ws.app.model.appservice.AppService;
import es.udc.ws.app.model.appservice.AppServiceImpl;
import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.model.encuesta.SqlEncuestaDao;
import es.udc.ws.app.model.encuesta.SqlEncuestaDaoFactory;
import es.udc.ws.app.model.respuesta.SqlRespuestaDao;
import es.udc.ws.app.model.respuesta.SqlRespuestaDaoFactory;
import static es.udc.ws.app.model.util.ModelConstants.APP_DATA_SOURCE;

import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;
import es.udc.ws.util.sql.DataSourceLocator;
import es.udc.ws.util.sql.SimpleDataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class AppServiceTest {

    private final static String DUMMY_PREGUNTA = "¿Deberíamos cambiar el horario de verano?";
    private final static LocalDateTime FUTURE_DATE = LocalDateTime.now().plusDays(5).withNano(0);
    private final static LocalDateTime PAST_DATE = LocalDateTime.now().minusDays(1).withNano(0);
    private final static Long NON_EXISTENT_ENCUESTA_ID = -1L;

    private static SqlEncuestaDao encuestaDao = null;
    private static SqlRespuestaDao respuestaDao = null;
    private static AppService appService = null;

    private static AppService getAppService() {
        if (appService == null) {
            appService = new AppServiceImpl();
        }
        return appService;
    }

    private final static String APP_DATA_SOURCE = "appDataSource";

    @BeforeAll
    public static void init() {
        DataSource dataSource = new SimpleDataSource();
        DataSourceLocator.addDataSource(APP_DATA_SOURCE, dataSource);

        appService = getAppService();
        encuestaDao = SqlEncuestaDaoFactory.getDao();
        respuestaDao = SqlRespuestaDaoFactory.getDao();
    }

    @AfterEach
    public void tearDown() throws SQLException {
        Connection connection = DataSourceLocator.getDataSource(APP_DATA_SOURCE).getConnection();
        Statement statement = connection.createStatement();

        try {
            statement.executeUpdate("TRUNCATE TABLE Respuesta");
            statement.executeUpdate("TRUNCATE TABLE Encuesta");
        } finally {
            statement.close();
            connection.close();
        }
    }

    private Encuesta getValidEncuesta() {
        return new Encuesta(DUMMY_PREGUNTA, LocalDateTime.now().plusDays(10).withNano(0));
    }

    private Encuesta createEncuesta(Encuesta encuesta) {
        Encuesta addedEncuesta = null;
        try {
            addedEncuesta = appService.createEncuesta(encuesta);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return addedEncuesta;
    }

    private void checkEncuesta(Encuesta expected, Encuesta actual) {
        assertEquals(expected.getEncuestaId(), actual.getEncuestaId());
        assertEquals(expected.getPregunta(), actual.getPregunta());
        assertEquals(expected.getFechaFinalizacion(), actual.getFechaFinalizacion());
        assertEquals(expected.isCancelado(), actual.isCancelado());

        assertEquals(0, actual.getRespuestasPositivas());
        assertEquals(0, actual.getRespuestasNegativas());

        assertTrue(actual.getFechaCreacion().isAfter(LocalDateTime.now().minusSeconds(2)));
        assertTrue(actual.getFechaCreacion().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    public void testCrearYEncontrarEncuesta() throws InputValidationException, InstanceNotFoundException {
        Encuesta originalEncuesta = getValidEncuesta();

        Encuesta createdEncuesta = null;
        try {
            createdEncuesta = appService.createEncuesta(originalEncuesta);

            assertNotNull(createdEncuesta.getEncuestaId());

            Encuesta foundEncuesta = appService.findEncuesta(createdEncuesta.getEncuestaId());

            checkEncuesta(createdEncuesta, foundEncuesta);

        } catch (Exception e) {
            fail("Excepción no esperada al crear/encontrar: " + e.getMessage());
        }
    }
}

 */

package es.udc.ws.app.test.model.appservice;

import es.udc.ws.app.model.appservice.AppService;
import es.udc.ws.app.model.appservice.AppServiceFactory;
import es.udc.ws.app.model.appservice.exceptions.FechaFinInvalidaException;
import es.udc.ws.app.model.encuesta.Encuesta;
import es.udc.ws.app.model.encuesta.SqlEncuestaDao;
import es.udc.ws.app.model.encuesta.SqlEncuestaDaoFactory;
import es.udc.ws.app.model.respuesta.SqlRespuestaDao;
import es.udc.ws.app.model.respuesta.SqlRespuestaDaoFactory;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.sql.DataSourceLocator;
import es.udc.ws.util.sql.SimpleDataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.LocalDateTime;

import static es.udc.ws.app.model.util.ModelConstants.APP_DATA_SOURCE;
import static org.junit.jupiter.api.Assertions.*;

public class AppServiceTest {

    private static AppService appService = null;
    private static SqlEncuestaDao encuestaDao = null;
    private static SqlRespuestaDao respuestaDao = null;

    @BeforeAll
    public static void init() {

        /*
         * Create a simple data source and add it to the JNDI context.
         */
        try {
            DataSource dataSource = new SimpleDataSource();

            /* Add "initial" context factory to system properties. */
            System.setProperty("java.naming.factory.initial", "es.udc.ws.util.sql.SimpleContextFactory");

            /* Add data source to JNDI context. */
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

    @Test
    public void testCreateEncuesta() throws InputValidationException, FechaFinInvalidaException, SQLException {

        Encuesta encuesta = getValidEncuesta("Pregunta de prueba");
        Encuesta createdEncuesta = null;

        try {
            // Create encuesta
            LocalDateTime beforeCreation = LocalDateTime.now().withNano(0);
            createdEncuesta = appService.createEncuesta(encuesta);
            LocalDateTime afterCreation = LocalDateTime.now().withNano(0);

            // Check data
            assertNotNull(createdEncuesta.getEncuestaId());
            assertEquals(encuesta.getPregunta(), createdEncuesta.getPregunta());
            assertEquals(encuesta.getFechaFinalizacion(), createdEncuesta.getFechaFinalizacion());
            assertFalse(createdEncuesta.isCancelado());
            assertEquals(0, createdEncuesta.getRespuestasPositivas());
            assertEquals(0, createdEncuesta.getRespuestasNegativas());

            assertTrue(createdEncuesta.getFechaCreacion().isAfter(beforeCreation) || createdEncuesta.getFechaCreacion().isEqual(beforeCreation));
            assertTrue(createdEncuesta.getFechaCreacion().isBefore(afterCreation) || createdEncuesta.getFechaCreacion().isEqual(afterCreation));

        } finally {
            // Clean up database
            if (createdEncuesta != null) {
                // Assuming you have a remove method in your DAO. If not, you'll need to add it or clean the DB manually.
                // For now, this part might need adjustment depending on your DAO implementation.
            }
        }
    }

    // Aquí irían los demás tests para las otras funcionalidades...

}
