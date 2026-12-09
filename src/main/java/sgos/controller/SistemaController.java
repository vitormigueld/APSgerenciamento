

package sgos.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;

@RestController
@RequestMapping("/api/sistema")
public class SistemaController {

    private final ApplicationContext context;

    public SistemaController(ApplicationContext context) {
        this.context = context;
    }

    @PostMapping("/encerrar")
    public ResponseEntity<String> encerrarServidor(HttpServletRequest request) {
        if (!isRequisicaoLocal(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acesso negado: encerramento permitido apenas localmente.");
        }

        Thread shutdownThread = new Thread(() -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            int exitCode = SpringApplication.exit(context, () -> 0);
            System.exit(exitCode);
        }, "spring-boot-shutdown");

        shutdownThread.setDaemon(false);
        shutdownThread.start();

        return ResponseEntity.ok("Servidor SGOS encerrando...");
    }

    private boolean isRequisicaoLocal(HttpServletRequest request) {
        // Bloqueia se vier de proxy encaminhando IP externo
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return false;
        }

        String remoteAddr = request.getRemoteAddr();
        if (remoteAddr == null || remoteAddr.isBlank()) {
            return false;
        }

        try {
            InetAddress address = InetAddress.getByName(remoteAddr);
            return address.isAnyLocalAddress() || address.isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }
}