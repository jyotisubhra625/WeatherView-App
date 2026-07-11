package com.subhro.weatherview;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ForecastDay {
    @SerializedName("date")
    private String date; // e.g., "2023-10-24"

    @SerializedName("day")
    private Day day;

    @SerializedName("hour")
    private List<Hour> hourList; // This powers your Horizontal Hourly RecyclerView

    public String getDate() { return date; }
    public Day getDay() { return day; }
    public List<Hour> getHourList() { return hourList; }
}
