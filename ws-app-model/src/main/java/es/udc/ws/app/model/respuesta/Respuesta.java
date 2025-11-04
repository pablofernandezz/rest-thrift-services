package es.udc.ws.app.model.respuesta;

import java.time.LocalDateTime;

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
}
