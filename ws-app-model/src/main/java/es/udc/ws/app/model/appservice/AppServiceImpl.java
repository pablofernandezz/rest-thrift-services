package es.udc.ws.app.model.appservice;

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

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static es.udc.ws.app.model.util.ModelConstants.APP_DATA_SOURCE;

public class AppServiceImpl implements AppService {
    private final DataSource dataSource;
    private final SqlEncuestaDao encuestaDao;
    private final SqlRespuestaDao respuestaDao;

    public AppServiceImpl() {
        dataSource = DataSourceLocator.getDataSource(APP_DATA_SOURCE);
        encuestaDao = SqlEncuestaDaoFactory.getDao();
        respuestaDao = SqlRespuestaDaoFactory.getDao();
    }

    //metodo de validacion privado (F1)
    private void validateEncuesta(Encuesta encuesta) throws InputValidationException {
        if (encuesta.getPregunta()== null||encuesta.getPregunta().isBlank()){
            throw new InputValidationException("La pregunta no puede ser nula o estar vacía");
        }
        if (encuesta.getFechaFinalizacion() == null){
            throw new InputValidationException("La fecha de finalización no puede ser nula");
        }
    }

    @Override
    public Encuesta createEncuesta(Encuesta encuesta) throws InputValidationException, FechaFinInvalidaException {

        validateEncuesta(encuesta);     //llamamos al metodo de validacion

        if (encuesta.getFechaFinalizacion().isBefore(LocalDateTime.now())) {
            throw new FechaFinInvalidaException(encuesta.getFechaFinalizacion());
        }

        encuesta.setFechaCreacion(LocalDateTime.now().withNano(0));

        try (Connection connection = dataSource.getConnection()) {
            try {
                connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                connection.setAutoCommit(false);

                Encuesta createdEncuesta = encuestaDao.create(connection, encuesta);

                connection.commit();

                return createdEncuesta;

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

    @Override
    public java.util.List<Encuesta> findEncuestas(String palabraClave, boolean soloFuturas) {
        
        try (Connection connection = dataSource.getConnection()) {
            return encuestaDao.findByKeywords(connection, palabraClave, soloFuturas);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Encuesta findEncuesta(Long encuestaId) throws InstanceNotFoundException{
        try(Connection connection= dataSource.getConnection()){
            return encuestaDao.find(connection, encuestaId);
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void responderEncuesta(Long encuestaId, String emailEmpleado, boolean esPositiva) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void cancelarEncuesta(Long encuestaId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.List<es.udc.ws.app.model.respuesta.Respuesta> getRespuestas(Long encuestaId, boolean soloPositivas) {
        throw new UnsupportedOperationException();
    }
}