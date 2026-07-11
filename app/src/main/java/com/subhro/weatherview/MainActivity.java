package com.subhro.weatherview;

import android.Manifest;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.OnSuccessListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "WeatherAppDebug";
    private static final String API_KEY = "ec38da9d67f84bbfa80202416262003";
    private static final int LOCATION_PERMISSION_CODE = 100;

    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "WeatherPrefs";
    private static final String KEY_LAST_CITY = "lastCity";

    private FusedLocationProviderClient fusedLocationClient;

    // UI Elements
    private TextView tvCityName, tvCurrentTemp, tvCondition, tvLastUpdated;
    private TextView tvWind, tvHumidity, tvUV;
    private RecyclerView rvHourly, rvDaily;
    private EditText etSearchCity;
    private ImageButton btnSearch, btnLocation;

    // Shimmer Elements
    private ShimmerFrameLayout shimmerView;
    private View mainContentLayout;

    private HourlyAdapter hourlyAdapter;
    private DailyAdapter dailyAdapter;
    private List<Hour> hourlyList;
    private List<ForecastDay> dailyList;

    private final BroadcastReceiver gpsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (LocationManager.PROVIDERS_CHANGED_ACTION.equals(intent.getAction())) {
                Log.d(TAG, "GPS status changed.");
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        initViews();
        setupRecyclerViews();

        btnSearch.setOnClickListener(v -> {
            String city = etSearchCity.getText().toString().trim();
            if (!city.isEmpty()) {
                fetchWeatherData(city);
                etSearchCity.setText("");
                hideKeyboard(v);
            } else {
                Toast.makeText(MainActivity.this, "Please enter a city name", Toast.LENGTH_SHORT).show();
            }
        });

        btnLocation.setOnClickListener(v -> {
            Toast.makeText(this, "Updating to current location...", Toast.LENGTH_SHORT).show();
            checkLocationPermissionAndFetch();
        });

        startupCheck();
    }

    private void initViews() {
        tvCityName = findViewById(R.id.tvCityName);
        tvCurrentTemp = findViewById(R.id.tvCurrentTemp);
        tvCondition = findViewById(R.id.tvCondition);
        tvLastUpdated = findViewById(R.id.tvLastUpdated);

        // Initialize Detail Grid
        tvWind = findViewById(R.id.tvWind);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvUV = findViewById(R.id.tvUV);

        rvHourly = findViewById(R.id.rvHourly);
        rvDaily = findViewById(R.id.rvDaily);
        etSearchCity = findViewById(R.id.etSearchCity);
        btnSearch = findViewById(R.id.btnSearch);
        btnLocation = findViewById(R.id.btnLocation);
        shimmerView = findViewById(R.id.shimmerView);
        mainContentLayout = findViewById(R.id.mainContentLayout);
    }

    private void setupRecyclerViews() {
        hourlyList = new ArrayList<>();
        dailyList = new ArrayList<>();
        hourlyAdapter = new HourlyAdapter(this, hourlyList);
        dailyAdapter = new DailyAdapter(this, dailyList);

        rvHourly.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvHourly.setAdapter(hourlyAdapter);

        rvDaily.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        rvDaily.setAdapter(dailyAdapter);
    }

    private void startupCheck() {
        if (!hasLocationPermission()) {
            // 1. If permission is missing, ask for it IMMEDIATELY on launch
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        } else {
            // 2. We have permission, now check if the GPS toggle is actually ON
            LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            boolean isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

            if (isGpsEnabled) {
                fetchCurrentLocation(); // GPS is on, get live data
            } else {
                // GPS is off, fallback to local storage or New Delhi
                String lastCity = sharedPreferences.getString(KEY_LAST_CITY, "New Delhi");
                fetchWeatherData(lastCity);
                Toast.makeText(this, "GPS is off. Loading last known city.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void checkLocationPermissionAndFetch() {
        if (hasLocationPermission()) {
            fetchCurrentLocation();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
        }
    }

    private void fetchCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        String latLonQuery = location.getLatitude() + "," + location.getLongitude();
                        fetchWeatherData(latLonQuery);
                    } else {
                        Toast.makeText(MainActivity.this, "Could not find GPS signal.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchCurrentLocation();
            }
        }
    }

    private void fetchWeatherData(String query) {
        mainContentLayout.setVisibility(View.GONE);
        shimmerView.setVisibility(View.VISIBLE);
        shimmerView.startShimmer();

        WeatherApiService apiService = RetrofitClient.getApiService();
        Call<WeatherResponse> call = apiService.getForecast(API_KEY, query, 3, "no", "no");

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                shimmerView.stopShimmer();
                shimmerView.setVisibility(View.GONE);
                mainContentLayout.setVisibility(View.VISIBLE);

                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse weatherData = response.body();
                    Current current = weatherData.getCurrent();

                    // 1. Dynamic Background Transition
                    updateBackgroundWithAnimation(current.getCondition().getCode(), current.getIsDay());

                    // 2. Main Weather Info
                    tvCityName.setText(weatherData.getLocation().getName());
                    tvCurrentTemp.setText(Math.round(current.getTempC()) + "°");
                    tvCondition.setText(current.getCondition().getText());

                    // 3. New Detail Grid (Wind, Humidity, UV)
                    tvWind.setText(current.getWindKph() + " km/h");
                    tvHumidity.setText(current.getHumidity() + "%");
                    tvUV.setText(String.valueOf((int) current.getUv()));

                    // 4. Update Timestamp
                    SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
                    tvLastUpdated.setText("Updated at " + sdf.format(new Date()));

                    // 5. Persistence & Lists
                    sharedPreferences.edit().putString(KEY_LAST_CITY, weatherData.getLocation().getName()).apply();

                    hourlyList.clear();
                    if (weatherData.getForecast() != null && !weatherData.getForecast().getForecastDayList().isEmpty()) {
                        hourlyList.addAll(weatherData.getForecast().getForecastDayList().get(0).getHourList());
                    }
                    hourlyAdapter.notifyDataSetChanged();

                    dailyList.clear();
                    if (weatherData.getForecast() != null) {
                        dailyList.addAll(weatherData.getForecast().getForecastDayList());
                    }
                    dailyAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                shimmerView.stopShimmer();
                shimmerView.setVisibility(View.GONE);
                mainContentLayout.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateBackgroundWithAnimation(int code, int isDay) {
        ConstraintLayout rootLayout = findViewById(R.id.rootLayout);
        int newColor;

        if (isDay == 1) {
            if (code == 1000) newColor = Color.parseColor("#4A90E2");
            else if (code <= 1009) newColor = Color.parseColor("#507293");
            else if (code <= 1195) newColor = Color.parseColor("#37474F");
            else newColor = Color.parseColor("#1A237E");
        } else {
            newColor = Color.parseColor("#121212");
        }

        int colorFrom = Color.TRANSPARENT;
        if (rootLayout.getBackground() instanceof ColorDrawable) {
            colorFrom = ((ColorDrawable) rootLayout.getBackground()).getColor();
        }

        ValueAnimator colorAnimation = ValueAnimator.ofObject(new ArgbEvaluator(), colorFrom, newColor);
        colorAnimation.setDuration(800);
        colorAnimation.addUpdateListener(animator -> {
            rootLayout.setBackgroundColor((int) animator.getAnimatedValue());
            getWindow().setStatusBarColor((int) animator.getAnimatedValue());
        });
        colorAnimation.start();
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION);
        registerReceiver(gpsReceiver, filter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(gpsReceiver);
    }
}