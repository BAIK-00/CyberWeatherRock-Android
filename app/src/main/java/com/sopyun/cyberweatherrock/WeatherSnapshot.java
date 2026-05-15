package com.sopyun.cyberweatherrock;

public class WeatherSnapshot {
    public double temperatureC;
    public double apparentTemperatureC;
    public double humidityPercent;
    public double windSpeedKmh;
    public int weatherCode;
    public double precipitationProbabilityPercent;
    public double visibilityKm;

    public boolean isRainLike() {
        // WMO weather codes: drizzle 51-57, rain 61-67, showers 80-82, thunderstorm 95-99
        return (weatherCode >= 51 && weatherCode <= 67)
                || (weatherCode >= 80 && weatherCode <= 82)
                || (weatherCode >= 95 && weatherCode <= 99);
    }

    public boolean isFogLike() {
        // WMO weather codes: fog/depositing rime fog
        return weatherCode == 45 || weatherCode == 48;
    }
}
