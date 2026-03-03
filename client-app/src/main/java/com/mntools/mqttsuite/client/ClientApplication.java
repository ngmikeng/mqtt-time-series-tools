package com.mntools.mqttsuite.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mntools.mqttsuite.client.service.MqttClientService;

public class ClientApplication extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(ClientApplication.class);

    @Override
    public void start(Stage primaryStage) throws Exception {
        LOG.info("Starting MQTT Client Visualizer...");

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("view/client-main.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1000, 750);
        scene.getStylesheets().add(
                getClass().getResource("styles/dark-theme.css").toExternalForm());

        primaryStage.setTitle("MQTT Client Visualizer");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        LOG.info("Shutting down MQTT Client Visualizer...");
        MqttClientService.getInstance().disconnect();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
