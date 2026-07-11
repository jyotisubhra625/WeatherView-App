package com.subhro.weatherview;

import com.google.gson.annotations.SerializedName;

public class WeatherResponse {
    @SerializedName("location")
    private Location location;

    @SerializedName("current")
    private Current current;

    @SerializedName("forecast")
    private Forecast forecast;

    // Getters
    public Location getLocation() { return location; }
    public Current getCurrent() { return current; }
    public Forecast getForecast() { return forecast; }
}
