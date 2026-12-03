package pe.dracor.sgsao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Sistema de Gestion y Seguimiento del Avance de Obras - DRACOR.
 * Clase principal: ejecutar esta clase (o "Run Project" en NetBeans) para iniciar el sistema.
 */
@SpringBootApplication   // activa la configuracion automatica y el escaneo de componentes
@EnableScheduling        // habilita tareas programadas (respaldo diario, RNF-08)
public class SgsaoDracorApplication {

    // Punto de entrada: levanta el servidor web embebido en el puerto 8080
    public static void main(String[] args) {
        SpringApplication.run(SgsaoDracorApplication.class, args);
    }
}
