package com.subhro.weatherview;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Forecast {
    @SerializedName("forecastday")
    private List<ForecastDay> forecastDayList;

    public List<ForecastDay> getForecastDayList() { return forecastDayList; }
}
