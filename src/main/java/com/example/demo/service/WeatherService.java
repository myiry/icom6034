package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

@Service
public class WeatherService {

    private final RestTemplate restTemplate = new RestTemplate();

    public String getWeather(String city) {
        String apiKey = "YOUR_OPENWEATHERMAP_API_KEY"; // Replace with your API key
        String url = "http://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKey + "&units=metric";

        try {
            return restTemplate.getForObject(url, String.class);
        } catch (RestClientException e) {
            return "Error fetching weather data";
        }
    }
}