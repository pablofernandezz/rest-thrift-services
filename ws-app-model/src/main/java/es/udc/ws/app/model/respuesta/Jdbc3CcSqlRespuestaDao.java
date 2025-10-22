package es.udc.ws.app.model.respuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class Jdbc3CcSqlRespuestaDao implements SqlRespuestaDao {

    @Override
    public Respuesta create(Connection connection, Respuesta respuesta) {
        String queryString = "INSERT INTO Respuesta"
                + " (idEncuesta, emailEmpleado, positiva, fechaRespuesta)"
                + " VALUES (?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {
            int i = 1;
            preparedStatement.setLong(i++, respuesta.getIdEncuesta());
            preparedStatement.setString(i++, respuesta.getEmailEmpleado());
            preparedStatement.setBoolean(i++, respuesta.isPositiva());
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(respuesta.getFechaRespuesta()));

            preparedStatement.executeUpdate();
            return respuesta;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Respuesta find(Connection connection, long idRespuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Método no implementado todavía");
    }

    @Override
    public List<Respuesta> findByEncuesta(Connection connection, long idEncuesta, boolean soloPositivas) {
        throw new UnsupportedOperationException("Método no implementado todavía");
    }

    @Override
    public Long haRespondido(Connection connection, long idEncuesta, String emailEmpleado) {
        throw new UnsupportedOperationException("Método no implementado todavía");
    }

    @Override
    public void update(Connection connection, Respuesta respuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Método no implementado todavía");
    }

    @Override
    public void remove(Connection connection, long idRespuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Método no implementado todavía");
    }
}