package com.subhro.weatherview;

import com.google.gson.annotations.SerializedName;

public class Hour {
    @SerializedName("time")
    private String time; // e.g., "2023-10-24 09:00"

    @SerializedName("temp_c")
    private double tempC;

    @SerializedName("condition")
    private Condition condition;

    public String getTime() { return time; }
    public double getTempC() { return tempC; }
    public Condition getCondition() { return condition; }
}
