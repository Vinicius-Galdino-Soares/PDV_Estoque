package com.br.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class StageManager {

    private final ConfigurableApplicationContext springContext;
    private Stage primaryStage;

    public StageManager(ConfigurableApplicationContext springContext) {
        this.springContext = springContext;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    /**
     * Carrega uma nova cena e altera a tela principal.
     * @param fxmlPath Caminho do FXML dentro de /resources (ex: "/fxml/login.fxml")
     * @param title Título da janela
     */
    public void switchScene(String fxmlPath, String title) {
        try {
            Parent view = loadViewNode(fxmlPath);
            Scene scene = primaryStage.getScene();

            if (scene == null) {
                scene = new Scene(view);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(view);
            }

            primaryStage.setTitle(title);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar a tela: " + fxmlPath, e);
        }
    }

    /**
     * Carrega o nó FXML utilizando o ControllerFactory do Spring.
     */
    public Parent loadViewNode(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        // Faz com que o JavaFX utilize os controllers gerenciados pelo Spring
        loader.setControllerFactory(springContext::getBean);
        return loader.load();
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
}