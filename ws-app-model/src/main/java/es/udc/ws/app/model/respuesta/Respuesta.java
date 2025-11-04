package es.udc.ws.app.model.respuesta;

import java.time.LocalDateTime;
import java.util.Objects;

public class Respuesta {
    private long idRespuesta;
    private long idEncuesta;
    private String emailEmpleado;
    private boolean positiva;
    private LocalDateTime fechaRespuesta;

    public Respuesta(long idEncuesta, String emailEmpleado, boolean positiva) {
        this.idEncuesta = idEncuesta;
        this.emailEmpleado = emailEmpleado;
        this.positiva = positiva;
    }

    public Respuesta(long idEncuesta,int idRespuesta, String emailEmpleado, boolean positiva, LocalDateTime fechaRespuesta) {
        this(idEncuesta, emailEmpleado, positiva);
        this.idRespuesta = idRespuesta;
        this.fechaRespuesta = (fechaRespuesta != null) ? fechaRespuesta.withNano(0) : null;
    }

    public long getIdRespuesta() {return idRespuesta;}
    public long getIdEncuesta() {return idEncuesta;}
    public String getEmailEmpleado() {return emailEmpleado;}
    public boolean isPositiva() {return positiva;}
    public LocalDateTime getFechaRespuesta() {return fechaRespuesta;}

    public void setIdRespuesta(long idRespuesta) {this.idRespuesta = idRespuesta;}
    public void setIdEncuesta(long idEncuesta) {this.idEncuesta = idEncuesta;}
    public void setEmailEmpleado(String emailEmpleado) {this.emailEmpleado = emailEmpleado;}
    public void setPositiva(boolean positiva) {this.positiva = positiva;}
    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = (fechaRespuesta != null) ? fechaRespuesta.withNano(0) : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Respuesta respuesta = (Respuesta) o;
        return idRespuesta == respuesta.idRespuesta &&
                idEncuesta == respuesta.idEncuesta &&
                positiva == respuesta.positiva &&
                Objects.equals(emailEmpleado, respuesta.emailEmpleado) &&
                Objects.equals(fechaRespuesta, respuesta.fechaRespuesta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRespuesta, idEncuesta, emailEmpleado, positiva, fechaRespuesta);
    }
}
