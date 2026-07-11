package com.subhro.weatherview;

import com.google.gson.annotations.SerializedName;

public class Condition {
    @SerializedName("text")
    private String text;

    @SerializedName("icon")
    private String icon;

    @SerializedName("code") // Maps to the unique weather ID
    private int code;

    public String getText() { return text; }
    public String getIcon() { return icon; }
    public int getCode() { return code; } // Required for updateBackground()
}