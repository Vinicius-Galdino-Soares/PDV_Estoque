package com.br;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PdvApplication {

    public static void main(String[] args) {
        // Delega a inicialização para a classe do JavaFX
        Application.launch(JavaFxApplication.class, args);
    }
}