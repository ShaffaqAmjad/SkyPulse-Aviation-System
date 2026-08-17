/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.skypulse;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class FlightDetailsPanel extends VBox {
    private Label lblCallsign = new Label("CALLSIGN: --");
    private Label lblCountry = new Label("COUNTRY: --");
    private Label lblAltitude = new Label("ALTITUDE: -- m");
    private Label lblSpeed = new Label("SPEED: -- m/s");
    private Label lblHeading = new Label("HEADING: --°");

    public FlightDetailsPanel() {
        this.setPadding(new Insets(20));
        this.setSpacing(15);
        this.setStyle("-fx-background-color: #111844; -fx-border-color: #3b4b82; -fx-border-width: 0 0 0 2;");

        Label title = new Label("COCKPIT HUD");
        title.setStyle("-fx-text-fill: #f5ebd9; -fx-font-size: 16px; -fx-font-weight: bold;");

        String labelStyle = "-fx-text-fill: #f5ebd9; -fx-font-family: 'Monospaced'; -fx-font-size: 12px;";
        lblCallsign.setStyle(labelStyle);
        lblCountry.setStyle(labelStyle);
        lblAltitude.setStyle(labelStyle);
        lblSpeed.setStyle(labelStyle);
        lblHeading.setStyle(labelStyle);

        this.getChildren().addAll(title, lblCallsign, lblCountry, lblAltitude, lblSpeed, lblHeading);
    }

    public void updateDetails(Flight f) {
        if (f == null) return;
        lblCallsign.setText("CALLSIGN: " + f.getCallsign());
        lblCountry.setText("COUNTRY:  " + f.getOriginCountry());
        lblAltitude.setText(String.format("ALTITUDE: %.1f m", f.getAltitude()));
        lblSpeed.setText(String.format("SPEED:    %.1f m/s", f.getVelocity()));
        lblHeading.setText(String.format("HEADING:  %.1f°", f.getHeading()));
    }
}
