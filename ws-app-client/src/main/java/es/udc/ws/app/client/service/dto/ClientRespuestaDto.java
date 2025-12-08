package es.udc.ws.app.client.service.dto;

import java.time.LocalDateTime;

public class ClientRespuestaDto {

    private Long idRespuesta;
    private Long idEncuesta;
    private String emailEmpleado;
    private boolean positiva;
    private LocalDateTime fechaRespuesta;

    public ClientRespuestaDto() {
    }

    public ClientRespuestaDto(Long idRespuesta, Long idEncuesta, String emailEmpleado, boolean positiva, LocalDateTime fechaRespuesta) {
        this.idRespuesta = idRespuesta;
        this.idEncuesta = idEncuesta;
        this.emailEmpleado = emailEmpleado;
        this.positiva = positiva;
        this.fechaRespuesta = fechaRespuesta;
    }

    public Long getIdRespuesta() {
        return idRespuesta;
    }

    public void setIdRespuesta(Long idRespuesta) {
        this.idRespuesta = idRespuesta;
    }

    public Long getIdEncuesta() {
        return idEncuesta;
    }

    public void setIdEncuesta(Long idEncuesta) {
        this.idEncuesta = idEncuesta;
    }

    public String getEmailEmpleado() {
        return emailEmpleado;
    }

    public void setEmailEmpleado(String emailEmpleado) {
        this.emailEmpleado = emailEmpleado;
    }

    public boolean isPositiva() {
        return positiva;
    }

    public void setPositiva(boolean positiva) {
        this.positiva = positiva;
    }

    public LocalDateTime getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(LocalDateTime fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }

    @Override
    public String toString() {
        return "ClientRespuestaDto [idRespuesta=" + idRespuesta + ", idEncuesta=" + idEncuesta + ", emailEmpleado="
                + emailEmpleado + ", positiva=" + positiva + ", fechaRespuesta=" + fechaRespuesta + "]";
    }
}