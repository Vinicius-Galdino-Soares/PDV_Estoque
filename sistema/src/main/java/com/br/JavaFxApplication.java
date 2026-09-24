package com.br;

import com.br.util.StageManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class JavaFxApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        // Inicializa o contexto do Spring Boot antes de exibir a interface
        springContext = new SpringApplicationBuilder(PdvApplication.class).run();
    }

    @Override
public void start(Stage primaryStage) {
    try {
        StageManager stageManager = springContext.getBean(StageManager.class);
        stageManager.setPrimaryStage(primaryStage);
        stageManager.switchScene("/fxml/login.fxml", "PDV System - Autenticação");
    } catch (Exception e) {
        e.printStackTrace(); // Imprime o motivo exato no terminal
    }
}

    @Override
    public void stop() {
        // Encerra o Spring Boot e a aplicação
        springContext.close();
        Platform.exit();
        System.exit(0);
    }
}