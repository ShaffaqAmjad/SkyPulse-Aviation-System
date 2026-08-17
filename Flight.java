package com.mycompany.skypulse;

public class Flight {
    private String callsign;
    private String originCountry;
    private double longitude;
    private double latitude;
    private double altitude;
    private double velocity;
    private double heading;

    // 7-parameters constructor (OpenSky API & Fallback Data)
    public Flight(String callsign, String originCountry, double longitude, double latitude, double altitude, double velocity, double heading) {
        this.callsign = callsign != null ? callsign.trim() : "UNKNOWN";
        this.originCountry = originCountry != null ? originCountry : "UNKNOWN";
        this.longitude = longitude;
        this.latitude = latitude;
        this.altitude = altitude;
        this.velocity = velocity;
        this.heading = heading;
    }

    // Getters
    public String getCallsign() {
        return callsign;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getAltitude() {
        return altitude;
    }

    public double getVelocity() {
        return velocity;
    }

    public double getHeading() {
        return heading;
    }
}