package es.udc.ws.app.model.respuesta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class Jdbc3CcSqlRespuestaDao extends AbstractSqlRespuestaDao {

    @Override
    public Respuesta create(Connection connection, Respuesta respuesta) {
        String queryString = "INSERT INTO Respuesta (idEncuesta, emailEmpleado, positiva, fechaRespuesta) VALUES (?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            preparedStatement.setLong(i++, respuesta.getIdEncuesta());
            preparedStatement.setString(i++, respuesta.getEmailEmpleado());
            preparedStatement.setBoolean(i++, respuesta.isPositiva());
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(respuesta.getFechaRespuesta()));

            preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.getGeneratedKeys();

            if (!resultSet.next()) {
                throw new SQLException("JDBC driver did not return generated key.");
            }
            long idRespuesta = resultSet.getLong(1);

            return new Respuesta(respuesta.getIdEncuesta(), (int) idRespuesta, respuesta.getEmailEmpleado(),
                    respuesta.isPositiva(), respuesta.getFechaRespuesta());

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}