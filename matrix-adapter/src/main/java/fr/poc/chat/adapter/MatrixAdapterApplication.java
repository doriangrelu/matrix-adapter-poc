package fr.poc.chat.adapter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du micro-service adapter.
 */
@SpringBootApplication
public class MatrixAdapterApplication {

    /**
     * Démarre le micro-service ; le homeserver est provisionné juste après, en tâche de fond.
     *
     * @param args les arguments de ligne de commande standard de Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(MatrixAdapterApplication.class, args);
    }
}