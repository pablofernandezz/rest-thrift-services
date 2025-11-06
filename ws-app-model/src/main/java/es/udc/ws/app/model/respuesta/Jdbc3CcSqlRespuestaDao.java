package es.udc.ws.app.model.respuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.time.LocalDateTime;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.ArrayList;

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

        String queryString = "SELECT idEncuesta, emailEmpleado, positiva, fechaRespuesta "
                           + "FROM Respuesta WHERE idRespuesta = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {

            preparedStatement.setLong(1, idRespuesta);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (!resultSet.next()) {
                throw new InstanceNotFoundException(idRespuesta, Respuesta.class.getName());
            }

            int i = 1;
            long idEncuesta = resultSet.getLong(i++);
            String emailEmpleado = resultSet.getString(i++);
            boolean positiva = resultSet.getBoolean(i++);
            Timestamp fechaRespuestaTS = resultSet.getTimestamp(i++);
            LocalDateTime fechaRespuesta = fechaRespuestaTS.toLocalDateTime();

            return new Respuesta(idEncuesta, (int) idRespuesta, emailEmpleado, positiva, fechaRespuesta);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Respuesta> findByEncuesta(Connection connection, long idEncuesta, boolean soloPositivas) {
        
        StringBuilder queryString = new StringBuilder(
                "SELECT idRespuesta, idEncuesta, emailEmpleado, positiva, fechaRespuesta " +
                "FROM Respuesta WHERE idEncuesta = ?"
        );

        if (soloPositivas) {
            queryString.append(" AND positiva = true");
        }
        
        queryString.append(" ORDER BY fechaRespuesta DESC");

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString.toString())) {

            preparedStatement.setLong(1, idEncuesta);

            ResultSet resultSet = preparedStatement.executeQuery();

            List<Respuesta> respuestas = new ArrayList<>();
            while (resultSet.next()) {
                int i = 1;
                long idRespuesta = resultSet.getLong(i++);
                long idEncuestaResult = resultSet.getLong(i++);
                String emailEmpleado = resultSet.getString(i++);
                boolean positiva = resultSet.getBoolean(i++);
                LocalDateTime fechaRespuesta = resultSet.getTimestamp(i++).toLocalDateTime();

                respuestas.add(new Respuesta(idEncuestaResult, (int) idRespuesta, emailEmpleado, positiva, fechaRespuesta));
            }

            return respuestas;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long haRespondido(Connection connection, long idEncuesta, String emailEmpleado) {

        String queryString = "SELECT idRespuesta FROM Respuesta "
                           + "WHERE idEncuesta = ? AND emailEmpleado = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {

            int i = 1;
            preparedStatement.setLong(i++, idEncuesta);
            preparedStatement.setString(i++, emailEmpleado);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getLong(1);
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Connection connection, Respuesta respuesta) throws InstanceNotFoundException {

        String queryString = "UPDATE Respuesta "
                           + "SET idEncuesta = ?, emailEmpleado = ?, positiva = ?, fechaRespuesta = ? "
                           + "WHERE idRespuesta = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {

            int i = 1;
            preparedStatement.setLong(i++, respuesta.getIdEncuesta());
            preparedStatement.setString(i++, respuesta.getEmailEmpleado());
            preparedStatement.setBoolean(i++, respuesta.isPositiva());
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(respuesta.getFechaRespuesta()));
            preparedStatement.setLong(i++, respuesta.getIdRespuesta());

            int updatedRows = preparedStatement.executeUpdate();

            if (updatedRows == 0) {
                throw new InstanceNotFoundException(respuesta.getIdRespuesta(),
                        Respuesta.class.getName());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void remove(Connection connection, long idRespuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Método no implementado todavía");
    }
}
