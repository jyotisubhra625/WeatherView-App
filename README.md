# WeatherView-App

A modern, sleek Android weather application built with Java that provides real-time weather updates and forecasts with a focus on a clean, glassmorphism-inspired UI.

## ✨ Features

- **Real-time Weather**: Get current temperature, weather conditions, wind speed, humidity, and UV index.
- **Location-based Updates**: Automatically detects your current location to provide local weather data.
- **Search Capability**: Search for any city worldwide to get its weather information.
- **3-Day Forecast**: View daily forecasts for the next three days.
- **Hourly Forecast**: Stay updated with a detailed hourly breakdown of the day's weather.
- **Dynamic Backgrounds**: The app's theme and background color change dynamically based on the weather condition and time of day (Day/Night).
- **Smooth UI**: Integrated with Facebook Shimmer for loading states and Lottie/Glide for visual elements.

## 🛠️ Tech Stack

- **Language**: Java
- **Architecture**: MVC
- **Networking**: [Retrofit 2](https://square.github.io/retrofit/) & [Gson](https://github.com/google/gson)
- **Image Loading**: [Glide](https://github.com/bumptech/glide)
- **Location**: Google Play Services (Fused Location Provider)
- **Animations**: [Lottie](https://airbnb.io/lottie/) & [Facebook Shimmer](http://facebook.github.io/shimmer-android/)
- **API**: [WeatherAPI.com](https://www.weatherapi.com/)

## 🚀 Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/jyotisubhra625/WeatherView-App.git
   ```
2. **Open in Android Studio:**
   Open the project folder in Android Studio (Arctic Fox or newer recommended).
3. **Add API Key:**
   - Go to [WeatherAPI.com](https://www.weatherapi.com/) and sign up for a free API key.
   - Open `MainActivity.java` and replace the `API_KEY` constant with your key:
     ```java
     private static final String API_KEY = "YOUR_API_KEY_HERE";
     ```
4. **Run the app:**
   Select an emulator or connect a physical device and click the **Run** button.

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---
Developed by Subhrajyoti Das 

(https://github.com/jyotisubhra625)
