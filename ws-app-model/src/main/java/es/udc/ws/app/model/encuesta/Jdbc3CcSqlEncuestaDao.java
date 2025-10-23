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
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(encuesta.getFechaCreacion()));
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(encuesta.getFechaFinalizacion()));
            preparedStatement.setBoolean(i++, encuesta.isCancelado());

            //execute query
            preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.getGeneratedKeys();

            if(!resultSet.next()){
                throw new SQLException("JDBC driver did not return any generated key");
            }
            long idEncuesta = resultSet.getLong(1);

            //return encuesta
            return new Encuesta(idEncuesta, encuesta.getPregunta(),encuesta.getFechaCreacion(), encuesta.getFechaFinalizacion(),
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

        String queryString = "SELECT pregunta, fechaCreacion, fechaFinalizacion, " +
                             "cancelado, respPositivas, respNegativas " +
                             "FROM Encuesta WHERE encuestaId = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {

            preparedStatement.setLong(1, idEncuesta);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (!resultSet.next()) {
                throw new InstanceNotFoundException(idEncuesta, Encuesta.class.getName());
            }

            int i = 1;
            String pregunta = resultSet.getString(i++);
            Timestamp fechaCreacionTS = resultSet.getTimestamp(i++);
            Timestamp fechaFinalizacionTS = resultSet.getTimestamp(i++);
            boolean cancelado = resultSet.getBoolean(i++);
            int respPositivas = resultSet.getInt(i++);
            int respNegativas = resultSet.getInt(i++);

            LocalDateTime fechaCreacion = fechaCreacionTS.toLocalDateTime();
            LocalDateTime fechaFinalizacion = fechaFinalizacionTS.toLocalDateTime();

            return new Encuesta(idEncuesta, pregunta, fechaCreacion, fechaFinalizacion,
                    cancelado, respPositivas, respNegativas);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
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
