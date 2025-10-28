package es.udc.ws.app.model.encuesta;

import es.udc.ws.util.exceptions.InstanceNotFoundException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Jdbc3CcSqlEncuestaDao implements SqlEncuestaDao {

    @Override
    public Encuesta create(Connection connection, Encuesta encuesta) {
        String queryString = "INSERT INTO Encuesta"
                + " (pregunta, fechaCreacion, fechaFinalizacion, cancelado)"
                + " VALUES (?,?,?,?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                queryString, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            preparedStatement.setString(i++, encuesta.getPregunta());
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(encuesta.getFechaCreacion()));
            preparedStatement.setTimestamp(i++, Timestamp.valueOf(encuesta.getFechaFinalizacion()));
            preparedStatement.setBoolean(i++, encuesta.isCancelado());

            preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.getGeneratedKeys();

            if (!resultSet.next()) {
                throw new SQLException("JDBC driver did not return any generated key");
            }
            long idEncuesta = resultSet.getLong(1);

            return new Encuesta(idEncuesta, encuesta.getPregunta(), encuesta.getFechaCreacion(), encuesta.getFechaFinalizacion(),
                    encuesta.isCancelado(), encuesta.getRespuestasPositivas(), encuesta.getRespuestasNegativas());

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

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
        String[] words = keywords != null ? keywords.trim().split("\\s+") : new String[0];
        boolean hasKeywords = words.length > 0 && !keywords.trim().isEmpty();

        String queryString = "SELECT encuestaId, pregunta, fechaCreacion, fechaFinalizacion, " +
                "cancelado, respPositivas, respNegativas " +
                "FROM Encuesta";

        if (hasKeywords || soloFuturas) {
            queryString += " WHERE ";
        }
        if (hasKeywords) {
            for (int i = 0; i < words.length; i++) {
                queryString += "LOWER(pregunta) LIKE LOWER(?)";
                if (i < words.length - 1) {
                    queryString += " AND ";
                }
            }
        }
        if (soloFuturas) {
            if (hasKeywords) {
                queryString += " AND ";
            }
            queryString += "fechaFinalizacion > ?";
        }
        queryString += " ORDER BY fechaCreacion DESC";

        try (PreparedStatement preparedStatement = connection.prepareStatement(queryString)) {
            int paramIndex = 1;

            if (hasKeywords) {
                for (String word : words) {
                    preparedStatement.setString(paramIndex++, "%" + word + "%");
                }
            }

            if (soloFuturas) {
                preparedStatement.setTimestamp(paramIndex++, Timestamp.valueOf(LocalDateTime.now()));
            }

            ResultSet resultSet = preparedStatement.executeQuery();
            List<Encuesta> encuestas = new ArrayList<>();

            while (resultSet.next()) {
                int i = 1;
                Long encuestaId = resultSet.getLong(i++);
                String pregunta = resultSet.getString(i++);
                Timestamp fechaCreacionTS = resultSet.getTimestamp(i++);
                Timestamp fechaFinalizacionTS = resultSet.getTimestamp(i++);
                boolean cancelado = resultSet.getBoolean(i++);
                int respPositivas = resultSet.getInt(i++);
                int respNegativas = resultSet.getInt(i++);

                LocalDateTime fechaCreacion = fechaCreacionTS.toLocalDateTime();
                LocalDateTime fechaFinalizacion = fechaFinalizacionTS.toLocalDateTime();

                encuestas.add(new Encuesta(encuestaId, pregunta, fechaCreacion, fechaFinalizacion,
                        cancelado, respPositivas, respNegativas));
            }
            return encuestas;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Connection connection, Encuesta encuesta) throws InstanceNotFoundException {
        String queryString = "UPDATE Encuesta " +
                "SET pregunta = ?, fechaFinalizacion = ?, cancelado = ?, " +
                "respPositivas = ?, respNegativas = ? " +
                "WHERE encuestaId = ?";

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
        }    }

    @Override
    public void remove(Connection connection, Long idEncuesta) throws InstanceNotFoundException {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
