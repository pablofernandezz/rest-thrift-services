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
