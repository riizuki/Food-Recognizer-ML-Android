package com.foodrecognizer.app.model;

public class WeatherData {
    private String cityName;
    private double temperature;
    private String description;
    private String iconCode;
    private int humidity;
    private double windSpeed;

    public WeatherData() {}

    public WeatherData(String cityName, double temperature, String description, String iconCode) {
        this.cityName = cityName;
        this.temperature = temperature;
        this.description = description;
        this.iconCode = iconCode;
    }

    // Getters
    public String getCityName() { return cityName; }
    public double getTemperature() { return temperature; }
    public String getDescription() { return description; }
    public String getIconCode() { return iconCode; }
    public int getHumidity() { return humidity; }
    public double getWindSpeed() { return windSpeed; }

    public String getTemperatureFormatted() {
        return String.format("%.0f°C", temperature);
    }

    public String getIconUrl() {
        return "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";
    }

    public boolean isHotWeather() {
        return temperature > 30;
    }

    public boolean isColdWeather() {
        return temperature < 20;
    }

    // Setters
    public void setCityName(String cityName) { this.cityName = cityName; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    public void setDescription(String description) { this.description = description; }
    public void setIconCode(String iconCode) { this.iconCode = iconCode; }
    public void setHumidity(int humidity) { this.humidity = humidity; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
}
