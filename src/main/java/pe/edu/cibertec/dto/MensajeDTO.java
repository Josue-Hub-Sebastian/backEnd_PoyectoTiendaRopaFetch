package pe.edu.cibertec.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import pe.edu.cibertec.entity.Mensaje;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MensajeDTO {
    private Integer idMensaje;
    private Integer idUsuario;
    private String nombreCliente;
    private Mensaje.Remitente remitente;
    private String contenido;
    private Boolean leido;
    private LocalDateTime fechaEnvio;

    public static MensajeDTO fromEntity(Mensaje m) {
        MensajeDTO dto = new MensajeDTO();
        dto.setIdMensaje(m.getIdMensaje());
        dto.setIdUsuario(m.getUsuario().getIdUsuario());
        dto.setNombreCliente(m.getUsuario().getNombre() + " " + m.getUsuario().getApellido());
        dto.setRemitente(m.getRemitente());
        dto.setContenido(m.getContenido());
        dto.setLeido(m.getLeido());
        dto.setFechaEnvio(m.getFechaEnvio());
        return dto;
    }
}