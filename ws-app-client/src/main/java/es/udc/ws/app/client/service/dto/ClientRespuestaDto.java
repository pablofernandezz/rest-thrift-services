package es.udc.ws.app.client.service.dto;

public class ClientRespuestaDto {

    private Long idRespuesta;
    private Long idEncuesta;
    private String emailEmpleado;
    private boolean positiva;

    public ClientRespuestaDto() {
    }

    public ClientRespuestaDto(Long idRespuesta, Long idEncuesta, String emailEmpleado, boolean positiva) {
        this.idRespuesta = idRespuesta;
        this.idEncuesta = idEncuesta;
        this.emailEmpleado = emailEmpleado;
        this.positiva = positiva;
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

    @Override
    public String toString() {
        return "ClientRespuestaDto [idRespuesta=" + idRespuesta + ", idEncuesta=" + idEncuesta + ", emailEmpleado="
                + emailEmpleado + ", positiva=" + positiva + "]";
    }
}