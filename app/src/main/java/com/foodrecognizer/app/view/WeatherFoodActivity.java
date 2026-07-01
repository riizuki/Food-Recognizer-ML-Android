package com.foodrecognizer.app.view;

import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.foodrecognizer.app.R;
import com.foodrecognizer.app.helper.AppPreferences;
import com.foodrecognizer.app.helper.LocationHelper;
import com.foodrecognizer.app.helper.WeatherApiService;
import com.foodrecognizer.app.model.WeatherData;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;

public class WeatherFoodActivity extends AppCompatActivity {

    private TextView tvCity, tvTemperature, tvWeatherDesc, tvSuggestionTitle;
    private TextView tvHumidity, tvWind, tvCondition;
    private ImageView ivWeatherIcon;
    private LinearLayout foodSuggestionsContainer;

    private LocationHelper locationHelper;
    private WeatherApiService weatherApiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_food);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvCity = findViewById(R.id.tvCity);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvWeatherDesc = findViewById(R.id.tvWeatherDesc);
        tvSuggestionTitle = findViewById(R.id.tvSuggestionTitle);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvWind = findViewById(R.id.tvWind);
        tvCondition = findViewById(R.id.tvCondition);
        ivWeatherIcon = findViewById(R.id.ivWeatherIcon);
        foodSuggestionsContainer = findViewById(R.id.foodSuggestionsContainer);

        locationHelper = new LocationHelper(this);
        weatherApiService = new WeatherApiService();

        fetchWeatherData();
    }

    private void fetchWeatherData() {
        String apiKey = AppPreferences.getInstance(this).getWeatherApiKey();

        if (apiKey.isEmpty()) {
            showDemoWeather();
            return;
        }

        if (!locationHelper.hasLocationPermission()) {
            locationHelper.requestLocationPermission(this);
            return;
        }

        locationHelper.getLastLocation(new LocationHelper.LocationListener() {
            @Override
            public void onLocationReceived(Location location) {
                new Thread(() -> {
                    try {
                        WeatherData weather = weatherApiService.getCurrentWeather(
                                location.getLatitude(), location.getLongitude(), apiKey);

                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (weather != null) {
                                showWeatherData(weather);
                            } else {
                                showDemoWeather();
                            }
                        });
                    } catch (Exception e) {
                        new Handler(Looper.getMainLooper()).post(() -> showDemoWeather());
                    }
                }).start();
            }

            @Override
            public void onLocationError(String error) {
                Toast.makeText(WeatherFoodActivity.this, error, Toast.LENGTH_SHORT).show();
                showDemoWeather();
            }
        });
    }

    private void showWeatherData(WeatherData weather) {
        tvCity.setText(weather.getCityName());
        tvTemperature.setText(weather.getTemperatureFormatted());
        tvWeatherDesc.setText(weather.getDescription());
        tvHumidity.setText(weather.getHumidity() + "%");
        tvWind.setText(String.format("%.1f m/s", weather.getWindSpeed()));

        double temp = weather.getTemperature();
        if (temp > 30) {
            tvCondition.setText("Panas");
        } else if (temp < 20) {
            tvCondition.setText("Dingin");
        } else {
            tvCondition.setText("Sejuk");
        }

        Glide.with(this).load(weather.getIconUrl()).into(ivWeatherIcon);

        showFoodSuggestions(weather.getTemperature());
    }

    private void showDemoWeather() {
        tvCity.setText("Bandung (Demo)");
        tvTemperature.setText("27°C");
        tvWeatherDesc.setText("Hujan Ringan");
        tvHumidity.setText("75%");
        tvWind.setText("3.2 m/s");
        tvCondition.setText("Sejuk");
        showFoodSuggestions(27);
    }

    private void showFoodSuggestions(double temperature) {
        String[] foods;
        if (temperature > 30) {
            tvSuggestionTitle.setText(getString(R.string.hot_weather_suggest));
            foods = WeatherApiService.getHotWeatherFoods();
        } else if (temperature < 20) {
            tvSuggestionTitle.setText(getString(R.string.cold_weather_suggest));
            foods = WeatherApiService.getColdWeatherFoods();
        } else {
            tvSuggestionTitle.setText("Cuaca cerah! Cocok untuk menikmati:");
            foods = WeatherApiService.getMildWeatherFoods();
        }

        foodSuggestionsContainer.removeAllViews();
        for (int i = 0; i < foods.length; i++) {
            foodSuggestionsContainer.addView(createFoodCard(foods[i], i + 1));
        }
    }

    private MaterialCardView createFoodCard(String foodName, int number) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dpToPx(8);
        card.setLayoutParams(cardParams);
        card.setRadius(dpToPx(14));
        card.setCardElevation(dpToPx(1));
        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.card_stroke));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.HORIZONTAL);
        innerLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
        innerLayout.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));

        FrameLayout badge = new FrameLayout(this);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(dpToPx(36), dpToPx(36));
        badge.setLayoutParams(badgeParams);
        badge.setBackgroundResource(R.drawable.bg_circle_primary_light);

        TextView numText = new TextView(this);
        FrameLayout.LayoutParams numParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        numText.setLayoutParams(numParams);
        numText.setText(String.valueOf(number));
        numText.setTextColor(ContextCompat.getColor(this, R.color.primary));
        numText.setTextSize(14);
        numText.setTypeface(null, android.graphics.Typeface.BOLD);
        badge.addView(numText);

        innerLayout.addView(badge);

        TextView foodText = new TextView(this);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textParams.leftMargin = dpToPx(14);
        foodText.setLayoutParams(textParams);
        foodText.setText(foodName);
        foodText.setTextColor(ContextCompat.getColor(this, R.color.on_background));
        foodText.setTextSize(15);

        innerLayout.addView(foodText);

        card.addView(innerLayout);
        return card;
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
