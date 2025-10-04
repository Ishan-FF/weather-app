package com.example.weather;

import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Controller
public class WeatherController {

    private final String API_KEY = "8969674a03f2ac4bc54ae23d4bb92cda";

    @GetMapping("/")
    public String getWeather(@RequestParam(required = false) String city, Model model) {
        if (city != null && !city.isEmpty()) {
            JSONObject result = fetchWeather(city);

            if(result != null){
                System.out.println(result);
                model.addAttribute("weather", result.toString()); // Raw JSON
                model.addAttribute("windSpeed",result.getJSONObject("wind").getDouble("speed"));
               model.addAttribute("humidity",result.getJSONObject("main").getDouble("humidity"));
                model.addAttribute("temperature", result.getJSONObject("main").getDouble("temp"));
                model.addAttribute("description", result.getJSONArray("weather").getJSONObject(0).getString("description"));
            } else {
                model.addAttribute("error", "Could not fetch weather for " + city);
            }
        }
        return "index";
    }

    private JSONObject fetchWeather(String city) {
        try {
            String endpoint = "https://api.openweathermap.org/data/2.5/weather?q="
                    + city + "&appid=" + API_KEY + "&units=metric";

            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            return new JSONObject(response.toString());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
