/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.skypulse;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class RadarCanvas extends Canvas {

    private List<Flight> flights = new ArrayList<>();
    private double sweepAngle = 0;
    private Flight selectedFlight = null;

    public RadarCanvas(double width, double height) {
        super(width, height);

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                sweepAngle = (sweepAngle + 1.5) % 360;
                draw();
            }
        };
        timer.start();
    }

    public void setFlights(List<Flight> flights) {
        this.flights = flights;
    }

    public Flight getSelectedFlight() {
        return selectedFlight;
    }

    private void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();
        double cx = w / 2;
        double cy = h / 2;
        double radius = Math.min(w, h) / 2 - 30;

        // Dark Navy Background
        gc.setFill(Color.web("#0B132B"));
        gc.fillRect(0, 0, w, h);

        // Radar Concentric Circles
        gc.setStroke(Color.web("#1C2A4A"));
        gc.setLineWidth(1.5);
        for (int r = 1; r <= 4; r++) {
            gc.strokeOval(cx - (radius * r / 4), cy - (radius * r / 4), (radius * r / 2), (radius * r / 2));
        }

        // Radar Crosshair Lines
        gc.strokeLine(cx - radius, cy, cx + radius, cy);
        gc.strokeLine(cx, cy - radius, cx, cy + radius);

        // Rotating Neon Cyan Sweep Line
        double rad = Math.toRadians(sweepAngle);
        double sx = cx + radius * Math.cos(rad);
        double sy = cy + radius * Math.sin(rad);

        gc.setStroke(Color.web("#00F5FF"));
        gc.setLineWidth(2.0);
        gc.strokeLine(cx, cy, sx, sy);

        // Draw Live Planes
        gc.setFill(Color.web("#00F5FF"));
        for (Flight f : flights) {
            // Map lat/lon onto radar radius
            double px = cx + (f.getLongitude() % 10) * (radius / 10);
            double py = cy - (f.getLatitude() % 10) * (radius / 10);

            gc.fillOval(px - 4, py - 4, 8, 8);
            gc.fillText(f.getCallsign(), px + 8, py + 4);
        }
    }
}