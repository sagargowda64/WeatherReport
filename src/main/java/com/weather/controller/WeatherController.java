package com.weather.controller;

import com.weather.dto.WeatherResponse;
import com.weather.service.WeatherService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        return "dashboard";
    }

    @PostMapping("/weather")
    public String getWeather(@RequestParam("city") String city, 
                            Model model, 
                            RedirectAttributes redirectAttributes) {
        try {
            WeatherResponse weather = weatherService.getWeatherByCity(city);
            model.addAttribute("weather", weather);
            model.addAttribute("success", true);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error fetching weather: " + e.getMessage());
            return "redirect:/dashboard";
        }
        return "dashboard";
    }

    @GetMapping("/weather")
    public String getWeatherByCoordinates(@RequestParam("lat") double latitude,
                                         @RequestParam("lon") double longitude,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        try {
            WeatherResponse weather = weatherService.getWeatherByCoordinates(latitude, longitude);
            model.addAttribute("weather", weather);
            model.addAttribute("success", true);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error fetching weather: " + e.getMessage());
            return "redirect:/dashboard";
        }
        return "dashboard";
    }
}
