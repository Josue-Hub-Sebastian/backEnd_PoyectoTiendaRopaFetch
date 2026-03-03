package pe.edu.cibertec.thread;

import org.springframework.stereotype.Service;

@Service
public class PedidoThreadService {

    private final AsyncService asyncService;

    public PedidoThreadService(AsyncService asyncService) {
        this.asyncService = asyncService;
    }

    public void procesarPedidoAsync(Object pedidoId) {

        asyncService.ejecutarTarea(() -> {

            System.out.println("================================");
            System.out.println("POOL DE HILOS ACTIVADO");
            System.out.println("Procesando pedido: " + pedidoId);

            try {
                Thread.sleep(4000);
            } catch (Exception e) {
                e.printStackTrace();
            }

            System.out.println("Pedido terminado en pool de hilos");
            System.out.println("================================");

        });

    }
}