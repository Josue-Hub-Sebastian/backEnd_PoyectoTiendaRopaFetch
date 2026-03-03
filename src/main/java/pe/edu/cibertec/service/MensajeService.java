package pe.edu.cibertec.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.cibertec.dto.ConversacionResumenDTO;
import pe.edu.cibertec.dto.MensajeDTO;
import pe.edu.cibertec.entity.Mensaje;
import pe.edu.cibertec.entity.Usuario;
import pe.edu.cibertec.repository.MensajeRepository;
import pe.edu.cibertec.repository.UsuarioRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final UsuarioRepository usuarioRepository;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Cliente envía mensaje al admin.
     * Se guarda en BD y se notifica al admin en tiempo real.
     */
    public MensajeDTO clienteEnviaAlAdmin(Integer idUsuario, String contenido) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + idUsuario));

        Mensaje mensaje = new Mensaje();
        mensaje.setUsuario(usuario);
        mensaje.setRemitente(Mensaje.Remitente.CLIENTE);
        mensaje.setContenido(contenido);
        mensaje.setLeido(false);

        Mensaje guardado = mensajeRepository.save(mensaje);
        MensajeDTO dto = MensajeDTO.fromEntity(guardado);

        //Notificar al admin en tiempo real → canal /topic/admin/mensajes
        messagingTemplate.convertAndSend("/topic/admin/mensajes", dto);

        //Notificar también al propio cliente para actualizar su chat
        messagingTemplate.convertAndSend("/topic/cliente/" + idUsuario, dto);

        return dto;
    }

    /**
     * Admin envía mensaje a un cliente específico.
     * Se guarda en BD y se notifica al cliente en tiempo real.
     */
    public MensajeDTO adminEnviaACliente(Integer idUsuario, String contenido) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + idUsuario));

        Mensaje mensaje = new Mensaje();
        mensaje.setUsuario(usuario);
        mensaje.setRemitente(Mensaje.Remitente.ADMIN);
        mensaje.setContenido(contenido);
        mensaje.setLeido(false);

        Mensaje guardado = mensajeRepository.save(mensaje);
        MensajeDTO dto = MensajeDTO.fromEntity(guardado);

        //Notificar al cliente específico → canal /topic/cliente/{idUsuario}
        messagingTemplate.convertAndSend("/topic/cliente/" + idUsuario, dto);

        //Notificar al admin (para que se actualice su vista también)
        messagingTemplate.convertAndSend("/topic/admin/mensajes", dto);

        return dto;
    }

    /**
     * Obtener historial de conversación con un cliente.
     */
    @Transactional(readOnly = true)
    public List<MensajeDTO> obtenerConversacion(Integer idUsuario) {
        return mensajeRepository.findConversacionByUsuario(idUsuario)
                .stream()
                .map(MensajeDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Admin abre la conversación → marcar mensajes del cliente como leídos.
     */
    public void marcarLeidosDeCliente(Integer idUsuario) {
        mensajeRepository.marcarLeidosDeCliente(idUsuario);
    }

    /**
     * Cliente abre su chat → marcar mensajes del admin como leídos.
     */
    public void marcarLeidosDeAdmin(Integer idUsuario) {
        mensajeRepository.marcarLeidosDeAdmin(idUsuario);
    }

    /**
     * Obtener lista de clientes con conversaciones (para el panel admin).
     */
    @Transactional(readOnly = true)
    public List<ConversacionResumenDTO> obtenerConversacionesAdmin() {
        List<Usuario> clientes = mensajeRepository.findClientesConMensajes();
        return clientes.stream().map(u -> {
            List<Mensaje> mensajes = mensajeRepository.findConversacionByUsuario(u.getIdUsuario());
            String ultimo = mensajes.isEmpty() ? "" : mensajes.get(mensajes.size() - 1).getContenido();
            java.time.LocalDateTime fecha = mensajes.isEmpty() ? null : mensajes.get(mensajes.size() - 1).getFechaEnvio();
            long sinLeer = mensajeRepository.countSinLeerDeCliente(u.getIdUsuario());

            return new ConversacionResumenDTO(
                    u.getIdUsuario(),
                    u.getNombre() + " " + u.getApellido(),
                    u.getEmail(),
                    ultimo,
                    fecha,
                    sinLeer
            );
        }).collect(Collectors.toList());
    }
}