package es.udc.ws.app.model.respuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractSqlRespuestaDao implements SqlRespuestaDao {

    protected AbstractSqlRespuestaDao() {
    }

    @Override
    public Respuesta find(Connection connection, long idRespuesta) throws InstanceNotFoundException {
        String queryString = "SELECT idEncuesta, emailEmpleado, positiva, fechaRespuesta " +
                "FROM Respuesta WHERE idRespuesta = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {
            int i = 1;
            preparedStatement.setLong(i++, idRespuesta);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (!resultSet.next()) {
                throw new InstanceNotFoundException(idRespuesta, Respuesta.class.getName());
            }

            i = 1;
            long idEncuesta = resultSet.getLong(i++);
            String emailEmpleado = resultSet.getString(i++);
            boolean positiva = resultSet.getBoolean(i++);
            LocalDateTime fechaRespuesta = resultSet.getTimestamp(i++).toLocalDateTime();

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
    public Respuesta haRespondido(Connection connection, long idEncuesta, String emailEmpleado) {
        String queryString = "SELECT idRespuesta, positiva, fechaRespuesta FROM Respuesta WHERE idEncuesta = ? AND emailEmpleado = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {
            int i = 1;
            preparedStatement.setLong(i++, idEncuesta);
            preparedStatement.setString(i++, emailEmpleado);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                long idRespuesta = resultSet.getLong(1);
                boolean positiva = resultSet.getBoolean(2);
                java.time.LocalDateTime fechaRespuesta = resultSet.getTimestamp(3).toLocalDateTime();

                return new Respuesta(idEncuesta, (int) idRespuesta, emailEmpleado, positiva, fechaRespuesta);
            }
            return null;
        } catch (java.sql.SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Connection connection, Respuesta respuesta) throws InstanceNotFoundException {
        String queryString = "UPDATE Respuesta SET positiva = ?, fechaRespuesta = ? WHERE idRespuesta = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {
            int i = 1;
            preparedStatement.setBoolean(i++, respuesta.isPositiva());
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(respuesta.getFechaRespuesta()));
            preparedStatement.setLong(i++, respuesta.getIdRespuesta());

            int updatedRows = preparedStatement.executeUpdate();

            if (updatedRows == 0) {
                throw new InstanceNotFoundException(respuesta.getIdRespuesta(), Respuesta.class.getName());
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void remove(Connection connection, long idRespuesta) throws InstanceNotFoundException {
        String queryString = "DELETE FROM Respuesta WHERE idRespuesta = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {
            int i = 1;
            preparedStatement.setLong(i++, idRespuesta);

            int removedRows = preparedStatement.executeUpdate();

            if (removedRows == 0) {
                throw new InstanceNotFoundException(idRespuesta, Respuesta.class.getName());
            }
        } catch (java.sql.SQLException e) {
            throw new RuntimeException(e);
        }
    }
}