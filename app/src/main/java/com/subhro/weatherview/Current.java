package com.subhro.weatherview;

import com.google.gson.annotations.SerializedName;

public class Current {
    @SerializedName("temp_c")
    private double tempC;

    @SerializedName("wind_kph")
    private double windKph;

    @SerializedName("humidity")
    private int humidity;

    @SerializedName("uv")
    private double uv;

    @SerializedName("is_day")
    private int isDay;

    @SerializedName("condition")
    private Condition condition;

    // Getters
    public double getTempC() { return tempC; }
    public double getWindKph() { return windKph; }
    public int getHumidity() { return humidity; }
    public double getUv() { return uv; }
    public int getIsDay() { return isDay; }
    public Condition getCondition() { return condition; }
}