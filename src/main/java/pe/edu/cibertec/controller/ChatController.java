package pe.edu.cibertec.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.dto.MensajeDTO;
import pe.edu.cibertec.service.MensajeService;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final MensajeService mensajeService;

    @MessageMapping("/chat.cliente.envia")
    public void clienteEnvia(@Payload Map<String, Object> payload) {
        Integer idUsuario = (Integer) payload.get("idUsuario");
        String contenido = (String) payload.get("contenido");
        mensajeService.clienteEnviaAlAdmin(idUsuario, contenido);
    }

    @MessageMapping("/chat.admin.responde")
    public void adminResponde(@Payload Map<String, Object> payload) {
        Integer idUsuario = (Integer) payload.get("idUsuario");
        String contenido = (String) payload.get("contenido");
        mensajeService.adminEnviaACliente(idUsuario, contenido);
    }

    @RestController
    @RequestMapping("/api/chat")
    @RequiredArgsConstructor
    public static class ChatRestController {

        private final MensajeService mensajeService;

        @GetMapping("/conversacion/{idUsuario}")
        public ResponseEntity<List<MensajeDTO>> obtenerConversacion(
                @PathVariable Integer idUsuario) {
            return ResponseEntity.ok(mensajeService.obtenerConversacion(idUsuario));
        }

        @GetMapping("/admin/conversaciones")
        public ResponseEntity<?> obtenerConversacionesAdmin() {
            return ResponseEntity.ok(mensajeService.obtenerConversacionesAdmin());
        }

        @PostMapping("/leer/cliente/{idUsuario}")
        public ResponseEntity<Void> marcarLeidosCliente(@PathVariable Integer idUsuario) {
            mensajeService.marcarLeidosDeCliente(idUsuario);
            return ResponseEntity.ok().build();
        }

        @PostMapping("/leer/admin/{idUsuario}")
        public ResponseEntity<Void> marcarLeidosAdmin(@PathVariable Integer idUsuario) {
            mensajeService.marcarLeidosDeAdmin(idUsuario);
            return ResponseEntity.ok().build();
        }
    }
}