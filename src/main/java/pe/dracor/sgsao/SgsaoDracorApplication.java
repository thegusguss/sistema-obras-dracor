package pe.dracor.sgsao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Sistema de Gestion y Seguimiento del Avance de Obras - DRACOR.
 * Clase principal: ejecutar esta clase (o "Run Project" en NetBeans) para iniciar el sistema.
 */
@SpringBootApplication
@EnableScheduling
public class SgsaoDracorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SgsaoDracorApplication.class, args);
    }
}
