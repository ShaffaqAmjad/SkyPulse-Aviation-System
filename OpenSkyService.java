package com.mycompany.skypulse;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class OpenSkyService {

    private static final String API_URL = "https://opensky-network.org/api/states/all";

    public List<Flight> fetchLiveFlights() {
        List<Flight> flights = new ArrayList<>();
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();

                JSONObject jsonObject = new JSONObject(response.toString());
                JSONArray states = jsonObject.optJSONArray("states");

                if (states != null) {
                    // Maximum 50 real flights load karega
                    int limit = Math.min(states.length(), 50); 
                    for (int i = 0; i < limit; i++) {
                        JSONArray state = states.getJSONArray(i);

                        String callsign = state.optString(1, "UNKNOWN").trim();
                        if (callsign.isEmpty()) callsign = "UNKNOWN";

                        String originCountry = state.optString(2, "GLOBAL");
                        double longitude = state.isNull(5) ? 0.0 : state.getDouble(5);
                        double latitude = state.isNull(6) ? 0.0 : state.getDouble(6);
                        double altitude = state.isNull(7) ? 0.0 : state.getDouble(7);
                        double velocity = state.isNull(9) ? 0.0 : state.getDouble(9);
                        double heading = state.isNull(10) ? 0.0 : state.getDouble(10);

                        flights.add(new Flight(callsign, originCountry, longitude, latitude, altitude, velocity, heading));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("OpenSky API Fetch Exception/Rate Limited. Using Dynamic Radar Fallback.");
        }
        return flights;
    }
}