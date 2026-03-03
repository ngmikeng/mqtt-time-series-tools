package com.mntools.mqttsuite.broker;

/**
 * Plain launcher class — workaround for JavaFX module-path class loading.
 * Used as the mainClass in build.gradle.kts.
 */
public class BrokerLauncher {
    public static void main(String[] args) {
        BrokerApplication.main(args);
    }
}
