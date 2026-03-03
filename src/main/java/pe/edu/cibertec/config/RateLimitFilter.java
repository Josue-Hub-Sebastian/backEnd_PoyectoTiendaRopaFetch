package pe.edu.cibertec.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

	private static final long VENTANA_MS = 14_000L;  //14 segundos
	private static final int MAX_GENERAL = 100;   //100 peticiones en 14 seg
	private static final int MAX_AUTH    = 5;    //5 logins en 14 seg

    //Mapa thread-safe: IP → contador + timestamp
    private final ConcurrentHashMap<String, IpInfo> contadores = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String ip = obtenerIp(request);
        String path = request.getRequestURI();

        //Determinar límite según la ruta
        int limite = path.startsWith("/api/auth") ? MAX_AUTH : MAX_GENERAL;

        IpInfo info = contadores.computeIfAbsent(ip, k -> new IpInfo());

        if (info.excedeLimite(limite)) {
            long tiempoEspera = info.tiempoRestante();
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write(String.format(
                "{\"error\": \"Demasiadas peticiones. Espera %d segundos.\", \"status\": 429}",
                tiempoEspera / 1000
            ));
            System.out.printf("Rate limit: IP=%s path=%s%n", ip, path);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String obtenerIp(HttpServletRequest request) {
        // Soporte para proxies/load balancers
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        //X-Forwarded-For puede tener múltiples IPs, tomar la primera
        return ip.split(",")[0].trim();
    }


    private static class IpInfo {
        private final AtomicInteger contador = new AtomicInteger(0);
        private volatile long inicioVentana = System.currentTimeMillis();
        private volatile boolean bloqueada = false;

        synchronized boolean excedeLimite(int limite) {
            long ahora = System.currentTimeMillis();

            //Si ya paso la ventana de tiempo, reiniciar contador
            if (ahora - inicioVentana > VENTANA_MS) {
                contador.set(0);
                inicioVentana = ahora;
                bloqueada = false;
            }

            int actual = contador.incrementAndGet();

            if (actual > limite) {
                bloqueada = true;
                return true;
            }

            return false;
        }

        synchronized long tiempoRestante() {
            return VENTANA_MS - (System.currentTimeMillis() - inicioVentana);
        }
    }
}