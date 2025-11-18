package es.udc.ws.app.model.encuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractSqlEncuestaDao implements SqlEncuestaDao {

    protected AbstractSqlEncuestaDao() {
    }

    @Override
    public Encuesta find(Connection connection, Long encuestaId)
            throws InstanceNotFoundException {

        String queryString = "SELECT pregunta, fechaCreacion, fechaFinalizacion, "
                + "cancelado, respPositivas, respNegativas FROM Encuesta WHERE encuestaId = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {

            int i = 1;
            preparedStatement.setLong(i++, encuestaId);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (!resultSet.next()) {
                throw new InstanceNotFoundException(encuestaId, Encuesta.class.getName());
            }

            i = 1;
            String pregunta = resultSet.getString(i++);
            LocalDateTime fechaCreacion = resultSet.getTimestamp(i++).toLocalDateTime();
            LocalDateTime fechaFinalizacion = resultSet.getTimestamp(i++).toLocalDateTime();
            boolean cancelado = resultSet.getBoolean(i++);
            int respPositivas = resultSet.getInt(i++);
            int respNegativas = resultSet.getInt(i++);

            return new Encuesta(encuestaId, pregunta, fechaCreacion, fechaFinalizacion,
                    cancelado, respPositivas, respNegativas);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Encuesta> findByKeywords(Connection connection, String keywords, boolean futureOnly) {

        String[] keywordsArray;
        if (keywords == null || keywords.trim().isEmpty()) {
            keywordsArray = new String[0];
        } else {
            keywordsArray = keywords.toLowerCase().split("\\s+");
        }

        StringBuilder queryString = new StringBuilder(
                "SELECT encuestaId, pregunta, fechaCreacion, fechaFinalizacion, " +
                        "cancelado, respPositivas, respNegativas FROM Encuesta"
        );

        if (keywordsArray.length > 0) {
            queryString.append(" WHERE ");
            for (int i = 0; i < keywordsArray.length; i++) {
                if (i > 0) {
                    queryString.append(" AND ");
                }
                queryString.append("LOWER(pregunta) LIKE ?");
            }
        }

        if (futureOnly) {
            if (keywordsArray.length == 0) {
                queryString.append(" WHERE ");
            } else {
                queryString.append(" AND ");
            }
            queryString.append("fechaFinalizacion > ?");
        }

        queryString.append(" ORDER BY fechaCreacion DESC");

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString.toString())) {

            int paramIndex = 1;

            for (String keyword : keywordsArray) {
                preparedStatement.setString(paramIndex++, "%" + keyword + "%");
            }

            if (futureOnly) {
                preparedStatement.setTimestamp(paramIndex++, Timestamp.valueOf(LocalDateTime.now()));
            }

            ResultSet resultSet = preparedStatement.executeQuery();

            List<Encuesta> encuestas = new ArrayList<>();
            while (resultSet.next()) {
                int i = 1;
                Long encuestaId = resultSet.getLong(i++);
                String pregunta = resultSet.getString(i++);
                LocalDateTime fechaCreacion = resultSet.getTimestamp(i++).toLocalDateTime();
                LocalDateTime fechaFinalizacion = resultSet.getTimestamp(i++).toLocalDateTime();
                boolean cancelado = resultSet.getBoolean(i++);
                int respPositivas = resultSet.getInt(i++);
                int respNegativas = resultSet.getInt(i++);

                encuestas.add(new Encuesta(
                        encuestaId, pregunta, fechaCreacion, fechaFinalizacion,
                        cancelado, respPositivas, respNegativas
                ));
            }

            return encuestas;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Connection connection, Encuesta encuesta)
            throws InstanceNotFoundException {

        String queryString = "UPDATE Encuesta SET pregunta = ?, fechaFinalizacion = ?, "
                + "cancelado = ?, respPositivas = ?, respNegativas = ? WHERE encuestaId = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {

            int i = 1;
            preparedStatement.setString(i++, encuesta.getPregunta());
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(encuesta.getFechaFinalizacion()));
            preparedStatement.setBoolean(i++, encuesta.isCancelado());
            preparedStatement.setInt(i++, encuesta.getRespuestasPositivas());
            preparedStatement.setInt(i++, encuesta.getRespuestasNegativas());
            preparedStatement.setLong(i++, encuesta.getEncuestaId());

            int updatedRows = preparedStatement.executeUpdate();

            if (updatedRows == 0) {
                throw new InstanceNotFoundException(encuesta.getEncuestaId(),
                        Encuesta.class.getName());
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void remove(Connection connection, Long encuestaId)
            throws InstanceNotFoundException {

        String queryString = "DELETE FROM Encuesta WHERE encuestaId = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {

            int i = 1;
            preparedStatement.setLong(i++, encuestaId);

            int removedRows = preparedStatement.executeUpdate();

            if (removedRows == 0) {
                throw new InstanceNotFoundException(encuestaId,
                        Encuesta.class.getName());
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}