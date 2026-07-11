package com.subhro.weatherview;

import com.google.gson.annotations.SerializedName;

public class Day {
    @SerializedName("maxtemp_c")
    private double maxTempC;

    @SerializedName("mintemp_c")
    private double minTempC;

    @SerializedName("condition")
    private Condition condition;

    public double getMaxTempC() { return maxTempC; }
    public double getMinTempC() { return minTempC; }
    public Condition getCondition() { return condition; }
}