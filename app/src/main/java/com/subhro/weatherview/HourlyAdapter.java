package com.subhro.weatherview; // Update if using an adapters package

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

public class HourlyAdapter extends RecyclerView.Adapter<HourlyAdapter.HourlyViewHolder> {

    private List<Hour> hourList;
    private Context context;

    public HourlyAdapter(Context context, List<Hour> hourList) {
        this.context = context;
        this.hourList = hourList;
    }

    @NonNull
    @Override
    public HourlyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hourly, parent, false);
        return new HourlyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HourlyViewHolder holder, int position) {
        Hour hour = hourList.get(position);

        // Format the temperature
        holder.tvTemp.setText(Math.round(hour.getTempC()) + "°");

        // Format the time from "2023-10-24 09:00" to "9 AM"
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("h a", Locale.getDefault());
            Date date = inputFormat.parse(hour.getTime());
            if (date != null) {
                holder.tvTime.setText(outputFormat.format(date));
            }
        } catch (ParseException e) {
            e.printStackTrace();
            holder.tvTime.setText(hour.getTime());
        }

        // Load the icon using Glide (adding https: prefix)
        String iconUrl = "https:" + hour.getCondition().getIcon();
        Glide.with(context).load(iconUrl).into(holder.ivIcon);
    }

    @Override
    public int getItemCount() {
        return hourList != null ? hourList.size() : 0;
    }

    public static class HourlyViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvTemp;
        ImageView ivIcon;

        public HourlyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvHourTime);
            tvTemp = itemView.findViewById(R.id.tvHourTemp);
            ivIcon = itemView.findViewById(R.id.ivHourIcon);
        }
    }
}