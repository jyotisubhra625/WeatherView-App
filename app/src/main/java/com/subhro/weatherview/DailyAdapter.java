package com.subhro.weatherview;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DailyAdapter extends RecyclerView.Adapter<DailyAdapter.DailyViewHolder> {

    private List<ForecastDay> dailyList;
    private Context context;

    public DailyAdapter(Context context, List<ForecastDay> dailyList) {
        this.context = context;
        this.dailyList = dailyList;
    }

    @NonNull
    @Override
    public DailyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_daily, parent, false);
        return new DailyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DailyViewHolder holder, int position) {
        ForecastDay forecastDay = dailyList.get(position);

        // Format temperatures
        holder.tvMaxTemp.setText(Math.round(forecastDay.getDay().getMaxTempC()) + "°");
        holder.tvMinTemp.setText(Math.round(forecastDay.getDay().getMinTempC()) + "°");

        // Format the date from "2023-10-24" to "Monday"
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE", Locale.getDefault());
            Date date = inputFormat.parse(forecastDay.getDate());
            if (date != null) {
                // If it's today, show "Today" instead of the day name
                if (position == 0) {
                    holder.tvDay.setText("Today");
                } else {
                    holder.tvDay.setText(outputFormat.format(date));
                }
            }
        } catch (ParseException e) {
            e.printStackTrace();
            holder.tvDay.setText(forecastDay.getDate());
        }

        // Load the icon using Glide
        String iconUrl = "https:" + forecastDay.getDay().getCondition().getIcon();
        Glide.with(context).load(iconUrl).into(holder.ivIcon);
    }

    @Override
    public int getItemCount() {
        return dailyList != null ? dailyList.size() : 0;
    }

    public static class DailyViewHolder extends RecyclerView.ViewHolder {
        TextView tvDay, tvMinTemp, tvMaxTemp;
        ImageView ivIcon;

        public DailyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tvDailyDay);
            tvMinTemp = itemView.findViewById(R.id.tvDailyMinTemp);
            tvMaxTemp = itemView.findViewById(R.id.tvDailyMaxTemp);
            ivIcon = itemView.findViewById(R.id.ivDailyIcon);
        }
    }
}