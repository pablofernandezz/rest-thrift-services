package es.udc.ws.app.model.encuesta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class Jdbc3CcSqlEncuestaDao extends AbstractSqlEncuestaDao {

    @Override
    public Encuesta create(Connection connection, Encuesta encuesta) {

        String queryString = "INSERT INTO Encuesta (pregunta, fechaCreacion, fechaFinalizacion, "
                + "cancelado, respPositivas, respNegativas) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                queryString, Statement.RETURN_GENERATED_KEYS)) {

            int i = 1;
            preparedStatement.setString(i++, encuesta.getPregunta());
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(encuesta.getFechaCreacion()));
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(encuesta.getFechaFinalizacion()));
            preparedStatement.setBoolean(i++, encuesta.isCancelado());
            preparedStatement.setInt(i++, encuesta.getRespuestasPositivas());
            preparedStatement.setInt(i++, encuesta.getRespuestasNegativas());

            preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.getGeneratedKeys();

            if (!resultSet.next()) {
                throw new SQLException("JDBC driver did not return generated key.");
            }
            Long encuestaId = resultSet.getLong(1);

            return new Encuesta(encuestaId, encuesta.getPregunta(), encuesta.getFechaCreacion(),
                    encuesta.getFechaFinalizacion(), encuesta.isCancelado(),
                    encuesta.getRespuestasPositivas(), encuesta.getRespuestasNegativas());

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}