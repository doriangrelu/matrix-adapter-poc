package fr.poc.chat.bff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du Backend For Frontend.
 */
@SpringBootApplication
public class ChatBffApplication {

    /**
     * Démarre le BFF ; son consommateur de flux réessaie d'atteindre l'adapter jusqu'à ce qu'il
     * réponde.
     *
     * @param args les arguments de ligne de commande standard de Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(ChatBffApplication.class, args);
    }
}