package com.mntools.mqttsuite.client.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Root controller for the client main layout.
 */
public class ClientMainController implements Initializable {

    private static final Logger LOG = LoggerFactory.getLogger(ClientMainController.class);

    @FXML private ConnectionPanelController connectionPanelController;
    @FXML private SubscriptionManagerController subscriptionManagerController;
    @FXML private ChartDashboardController chartDashboardController;
    @FXML private RawMessageLogController rawMessageLogController;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        LOG.info("Client main layout initialized");

        // Wire subscription manager to chart dashboard
        if (subscriptionManagerController != null && chartDashboardController != null) {
            subscriptionManagerController.setChartDashboard(chartDashboardController);
        }

        // Wire raw message log to subscription manager for message routing
        if (subscriptionManagerController != null && rawMessageLogController != null) {
            subscriptionManagerController.setRawMessageLog(rawMessageLogController);
        }
    }
}
