package com.mntools.mqttsuite.broker;

import com.mntools.mqttsuite.broker.service.ActivityLogService;
import com.mntools.mqttsuite.broker.service.BrokerService;
import com.mntools.mqttsuite.broker.service.PublisherEngine;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main JavaFX application for the MQTT Broker / Data Producer.
 */
public class BrokerApplication extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(BrokerApplication.class);

    @Override
    public void start(Stage primaryStage) throws Exception {
        LOG.info("Starting MQTT Broker Application");

        FXMLLoader loader = new FXMLLoader(getClass().getResource("view/main-layout.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1100, 750);
        scene.getStylesheets().add(getClass().getResource("styles/dark-theme.css").toExternalForm());

        primaryStage.setTitle("MQTT Broker / Data Producer");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    @Override
    public void stop() {
        LOG.info("Shutting down MQTT Broker Application");
        try {
            PublisherEngine.getInstance().stopAll();
        } catch (Exception e) {
            LOG.warn("Error stopping publisher engine", e);
        }
        try {
            BrokerService.getInstance().stop();
        } catch (Exception e) {
            LOG.warn("Error stopping broker", e);
        }
        ActivityLogService.getInstance().shutdown();
    }

    public static void main(String[] args) {
        launch(BrokerApplication.class, args);
    }
}
