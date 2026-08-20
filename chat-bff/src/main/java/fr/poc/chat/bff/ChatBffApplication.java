package fr.poc.chat.bff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Backend For Frontend.
 */
@SpringBootApplication
public class ChatBffApplication {

    /**
     * Boots the BFF; its STOMP client keeps trying to reach the adapter until it answers.
     *
     * @param args the standard Spring Boot command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(ChatBffApplication.class, args);
    }
}
