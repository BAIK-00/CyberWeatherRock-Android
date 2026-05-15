package com.sopyun.cyberweatherrock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WeatherRepository {
    public WeatherSnapshot fetch(double latitude, double longitude, String timezone) throws Exception {
        String tz = URLEncoder.encode(timezone, "UTF-8");
        String url = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                + "&hourly=precipitation_probability,visibility"
                + "&forecast_days=1"
                + "&timezone=" + tz;

        String json = get(url);
        JSONObject root = new JSONObject(json);
        JSONObject current = root.getJSONObject("current");

        WeatherSnapshot ws = new WeatherSnapshot();
        ws.temperatureC = current.optDouble("temperature_2m", Double.NaN);
        ws.apparentTemperatureC = current.optDouble("apparent_temperature", ws.temperatureC);
        ws.humidityPercent = current.optDouble("relative_humidity_2m", Double.NaN);
        ws.windSpeedKmh = current.optDouble("wind_speed_10m", Double.NaN);
        ws.weatherCode = current.optInt("weather_code", -1);
        ws.precipitationProbabilityPercent = findNearestHourlyValue(root, "precipitation_probability", current.optString("time"));
        double visibilityM = findNearestHourlyValue(root, "visibility", current.optString("time"));
        ws.visibilityKm = Double.isNaN(visibilityM) ? Double.NaN : visibilityM / 1000.0;
        return ws;
    }

    private String get(String urlString) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "CyberWeatherRock/0.1");
            int code = conn.getResponseCode();
            InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            if (code < 200 || code >= 300) throw new RuntimeException("Weather API error " + code + ": " + sb);
            return sb.toString();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private double findNearestHourlyValue(JSONObject root, String key, String currentTime) {
        try {
            JSONObject hourly = root.getJSONObject("hourly");
            JSONArray times = hourly.getJSONArray("time");
            JSONArray values = hourly.getJSONArray(key);
            LocalDateTime current = LocalDateTime.parse(currentTime, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            int bestIndex = 0;
            long bestMinutes = Long.MAX_VALUE;
            for (int i = 0; i < times.length(); i++) {
                LocalDateTime t = LocalDateTime.parse(times.getString(i), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                long diff = Math.abs(java.time.Duration.between(current, t).toMinutes());
                if (diff < bestMinutes) {
                    bestMinutes = diff;
                    bestIndex = i;
                }
            }
            if (values.isNull(bestIndex)) return Double.NaN;
            return values.getDouble(bestIndex);
        } catch (Exception e) {
            return Double.NaN;
        }
    }
}
