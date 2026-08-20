package fr.poc.chat.adapter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the adapter micro-service.
 */
@SpringBootApplication
public class MatrixAdapterApplication {

    /**
     * Boots the micro-service; the homeserver is provisioned right after, in the background.
     *
     * @param args the standard Spring Boot command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(MatrixAdapterApplication.class, args);
    }
}
