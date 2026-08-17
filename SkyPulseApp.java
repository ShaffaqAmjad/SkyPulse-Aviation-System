/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.skypulse;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class SkyPulseApp extends Application {
    private RadarCanvas radarCanvas;
    private FlightDetailsPanel detailsPanel;
    private ScheduledExecutorService executor;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        radarCanvas = new RadarCanvas(600, 600);
        detailsPanel = new FlightDetailsPanel();

        root.setCenter(radarCanvas);
        root.setRight(detailsPanel);

        Scene scene = new Scene(root, 850, 600);
        primaryStage.setTitle("SkyPulse - Live Aviation Radar");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Update sidebar when a flight is clicked
        radarCanvas.setOnMouseClicked(e -> {
            detailsPanel.updateDetails(radarCanvas.getSelectedFlight());
        });

        // Background thread: Fetch live data every 10 seconds
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
          OpenSkyService service = new OpenSkyService();
List<Flight> flights = service.fetchLiveFlights();
            Platform.runLater(() -> radarCanvas.setFlights(flights));
        }, 0, 10, TimeUnit.SECONDS);
    }

    @Override
    public void stop() {
        if (executor != null) executor.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}