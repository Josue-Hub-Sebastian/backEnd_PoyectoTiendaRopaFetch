package pe.edu.cibertec.controller.admin;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import pe.edu.cibertec.dto.admin.AdminPedidoResponseDTO;
import pe.edu.cibertec.entity.Pedido;
import pe.edu.cibertec.repository.PedidoRepository;
import pe.edu.cibertec.service.PedidoExcelService;
import pe.edu.cibertec.service.admin.AdminPedidoService;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/pedidos")
@PreAuthorize("hasRole('administrador')")
public class AdminPedidoController {

    private final AdminPedidoService pedidoService;

    // NUEVO
    private final PedidoRepository pedidoRepository;
    private final PedidoExcelService pedidoExcelService;

    public AdminPedidoController(
            AdminPedidoService pedidoService,
            PedidoRepository pedidoRepository,
            PedidoExcelService pedidoExcelService) {

        this.pedidoService = pedidoService;
        this.pedidoRepository = pedidoRepository;
        this.pedidoExcelService = pedidoExcelService;
    }

    @GetMapping
    public ResponseEntity<List<AdminPedidoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminPedidoResponseDTO> obtenerPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                pedidoService.obtenerPorId(id)
        );
    }

    //ACTUALIZAR ESTADO
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Map<String, String>> actualizarEstado(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {

        String nuevoEstado = body.get("estado");

        pedidoService.actualizarEstado(id, nuevoEstado);

        return ResponseEntity.ok(Map.of(
                "mensaje",
                "Estado actualizado a: " + nuevoEstado
        ));
    }

    //ENDPOINT PARA EL EXCEL :c
    @GetMapping("/excel")
    public ResponseEntity<byte[]> descargarExcel() throws Exception {

        List<Pedido> pedidos =
                pedidoRepository.findAll();

        ByteArrayInputStream excel =
                pedidoExcelService.generarExcel(pedidos);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=pedidos.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel.readAllBytes());
    }
}