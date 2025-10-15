package es.udc.ws.app.model.encuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;
import java.sql.*;
import java.util.List;

public class Jdbc3CcSqlEncuestaDao implements SqlEncuestaDao {

    @Override
    public Encuesta create(Connection connection, Encuesta encuesta) {
        // create "preparedStatement"
        String queryString="INSERT INTO Encuesta"
                + " (pregunta, fechaCreacion, fechaFinalizacion, cancelado)"
                + " VALUES (?,?,?,?)";

        try(PreparedStatement preparedStatement = connection.prepareStatement(
                queryString, Statement.RETURN_GENERATED_KEYS)){
            //fill preparedStatement
            int i=1;
            preparedStatement.setString(i++, encuesta.getPregunta());
            preparedStatement.setString(i++, String.valueOf(Timestamp.valueOf(encuesta.getfechaCreacion())));
            preparedStatement.setString(i++, String.valueOf(Timestamp.valueOf(encuesta.getFechaFinalizacion())));
            preparedStatement.setBoolean(i++, encuesta.isCancelado());

            //execute query
            preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.getGeneratedKeys();

            if(!resultSet.next()){
                throw new SQLException("JDBC driver did not return any generated key");
            }
            long idEncuesta = resultSet.getLong(1);

            //return encuesta
            return new Encuesta(idEncuesta, encuesta.getPregunta(),encuesta.getfechaCreacion(), encuesta.getFechaFinalizacion(),
                    encuesta.isCancelado(), encuesta.getRespuestasPositivas(), encuesta.getRespuestasNegativas());

        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }
    // =================================================================================================
    // MÉTODOS AÑADIDOS PARA CUMPLIR LA INTERFAZ (se implementarán en futuras tareas)
    // =================================================================================================

    @Override
    public Encuesta find(Connection connection, Long idEncuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<Encuesta> findByKeywords(Connection connection, String keywords, boolean soloFuturas) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void update(Connection connection, Encuesta encuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void remove(Connection connection, Long idEncuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
