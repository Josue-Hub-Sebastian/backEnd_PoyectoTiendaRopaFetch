package pe.edu.cibertec.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor // instalar lombok :v
@AllArgsConstructor
public class ConversacionResumenDTO {
    private Integer idUsuario;
    private String nombreCliente;
    private String email;
    private String ultimoMensaje;
    private LocalDateTime ultimaFecha;
    private long sinLeer;
}