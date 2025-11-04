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
    public void responderEncuesta(Long encuestaId, String emailEmpleado, boolean esPositiva)
            throws InputValidationException, InstanceNotFoundException, EncuestaCanceladaException, FechaDeRespuestaExpiradaException{
        if(emailEmpleado== null || emailEmpleado.isBlank()){
            throw new InputValidationException("El email del empleado no puede ser nulo o vacío");
        }

        try(Connection connection = dataSource.getConnection()){
            try{
                //inicio de la transaccion
                connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                connection.setAutoCommit(false);

                //biscamos y validamos encuesta
                Encuesta encuesta = encuestaDao.find(connection, encuestaId);

                if(encuesta.isCancelado()){
                    throw new EncuestaCanceladaException(encuestaId);
                }
                if(encuesta.getFechaFinalizacion().isBefore(LocalDateTime.now())){
                    throw new FechaDeRespuestaExpiradaException(encuestaId, encuesta.getFechaFinalizacion());
                }

                //comprobar si ya se respondio a esa encuesta
                Long oldRespuestaId = respuestaDao.haRespondido(connection, encuestaId, emailEmpleado);
                LocalDateTime fechaRespuesta = LocalDateTime.now().withNano(0);

                if(oldRespuestaId == null){     //este es el caso de que no se haya respondido -> creamos la respuesta
                    Respuesta nuevaRespuesta = new Respuesta(encuestaId, emailEmpleado, esPositiva);
                    nuevaRespuesta.setFechaRespuesta(fechaRespuesta);

                    respuestaDao.create(connection, nuevaRespuesta);

                    if(esPositiva){     //actualización de contadores
                        encuesta.setRespuestasPositivas(encuesta.getRespuestasPositivas()+1);
                    }else{
                        encuesta.setRespuestasNegativas(encuesta.getRespuestasNegativas()+1);
                    }
                }else{      //si ya se contestó se actualiza la rspuesta
                    Respuesta oldRespuesta = respuestaDao.find(connection, oldRespuestaId); // Implementado por P2

                    if (oldRespuesta.isPositiva() != esPositiva) {
                        if (esPositiva) {
                            encuesta.setRespuestasPositivas(encuesta.getRespuestasPositivas() + 1);
                            encuesta.setRespuestasNegativas(encuesta.getRespuestasNegativas() - 1);
                        } else {
                            encuesta.setRespuestasPositivas(encuesta.getRespuestasPositivas() - 1);
                            encuesta.setRespuestasNegativas(encuesta.getRespuestasNegativas() + 1);
                        }
                    }

                    oldRespuesta.setPositiva(esPositiva);
                    oldRespuesta.setFechaRespuesta(fechaRespuesta);
                    respuestaDao.update(connection, oldRespuesta);
                }
                //actualizar bd
                encuestaDao.update(connection, encuesta);

                // commit
                connection.commit();

            } catch (InstanceNotFoundException | EncuestaCanceladaException | FechaDeRespuestaExpiradaException e) {
                connection.commit();
                throw e;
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
    public void cancelarEncuesta(Long encuestaId)
            throws InstanceNotFoundException, EncuestaYaCanceladaException, EncuestaYaExpiradaException {

        try (Connection connection = dataSource.getConnection()) {
            try {
                connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
                connection.setAutoCommit(false);

                Encuesta encuesta = encuestaDao.find(connection, encuestaId);

                if (encuesta.isCancelado()) {
                    connection.commit();
                    throw new EncuestaYaCanceladaException(encuestaId);
                }
                if (encuesta.getFechaFinalizacion().isBefore(LocalDateTime.now())) {
                    connection.commit();
                    throw new EncuestaYaExpiradaException(encuestaId);
                }

                encuesta.setCancelado(true);
                encuestaDao.update(connection, encuesta);

                connection.commit();

            } catch (InstanceNotFoundException | EncuestaYaCanceladaException | EncuestaYaExpiradaException e) {
                connection.commit();
                throw e;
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
    public java.util.List<Respuesta> getRespuestas(Long encuestaId, boolean soloPositivas)
            throws InstanceNotFoundException {
        try (Connection connection = dataSource.getConnection()){
            //validamos que la encuesta existe, sino lanzamos excepcion
            encuestaDao.find(connection, encuestaId);
            //si existe llamamos al dao de respuestas
            return respuestaDao.findByEncuesta(connection, encuestaId, soloPositivas);
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }
}