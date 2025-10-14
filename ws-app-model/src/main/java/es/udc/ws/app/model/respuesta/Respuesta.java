package es.udc.ws.app.model.respuesta;

import java.time.LocalDateTime;

public class Respuesta {
    private int idRespuesta;
    private int idEncuesta;
    private String emailEmpleado;
    private boolean positiva;
    private LocalDateTime fechaRespuesta;

    public Respuesta(int idEncuesta, String emailEmpleado, boolean positiva) {
        this.idEncuesta = idEncuesta;
        this.emailEmpleado = emailEmpleado;
        this.positiva = positiva;
    }

    public Respuesta(int idEncuesta,int idRespuesta, String emailEmpleado, boolean positiva, LocalDateTime fechaRespuesta) {
        this(idEncuesta, emailEmpleado, positiva);
        this.idRespuesta = idRespuesta;
        this.fechaRespuesta = fechaRespuesta;
    }

    public int getIdRespuesta() {return idRespuesta;}
    public int getIdEncuesta() {return idEncuesta;}
    public String getEmailEmpleado() {return emailEmpleado;}
    public boolean isPositiva() {return positiva;}
    public LocalDateTime getFechaRespuesta() {return fechaRespuesta;}

    public void setIdRespuesta(int idRespuesta) {this.idRespuesta = idRespuesta;}
    public void setIdEncuesta(int idEncuesta) {this.idEncuesta = idEncuesta;}
    public void setEmailEmpleado(String emailEmpleado) {this.emailEmpleado = emailEmpleado;}
    public void setPositiva(boolean positiva) {this.positiva = positiva;}
    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {this.fechaRespuesta = fechaRespuesta;}
}
