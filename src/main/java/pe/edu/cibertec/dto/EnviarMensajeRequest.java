package pe.edu.cibertec.dto;

import lombok.Data;
import pe.edu.cibertec.entity.Mensaje;

@Data
public class EnviarMensajeRequest {
    private Integer idUsuario;          
    private Mensaje.Remitente remitente; // CLIENTE o ADMIN
    private String contenido;
}