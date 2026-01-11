package com.weather.service;

import com.weather.dto.ReverseGeocodeResponse;
import com.weather.dto.WeatherResponse;
import com.weather.dto.WeatherResponse.OpenWeatherMapResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class WeatherService {

    private final WebClient webClient;
    private final WebClient nominatimClient;
    
    @Value("${weather.api.key}")
    private String apiKey;

    public WeatherService(WebClient weatherApiClient) {
        this.webClient = weatherApiClient;
        this.nominatimClient = WebClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader("User-Agent", "WeatherForecastApp/1.0")
                .build();
    }

    public WeatherResponse getWeatherByCity(String city) {
        try {
            OpenWeatherMapResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("q", city)
                            .queryParam("appid", apiKey)
                            .queryParam("units", "metric")
                            .build())
                    .retrieve()
                    .bodyToMono(OpenWeatherMapResponse.class)
                    .block();

            return mapToWeatherResponse(response);
        } catch (WebClientResponseException.NotFound e) {
            throw new RuntimeException("City not found: " + city);
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error fetching weather data: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error: " + e.getMessage());
        }
    }

    public WeatherResponse getWeatherByCoordinates(double latitude, double longitude) {
        try {
            // Get weather data
            OpenWeatherMapResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .queryParam("appid", apiKey)
                            .queryParam("units", "metric")
                            .build())
                    .retrieve()
                    .bodyToMono(OpenWeatherMapResponse.class)
                    .block();

            // Get accurate location name using reverse geocoding
            String accurateLocationName = getLocationNameFromCoordinates(latitude, longitude);
            
            // Use accurate location name if available, otherwise use OpenWeatherMap's name
            if (accurateLocationName != null && !accurateLocationName.isEmpty()) {
                response.setName(accurateLocationName);
            }

            return mapToWeatherResponse(response);
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error fetching weather data: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error: " + e.getMessage());
        }
    }
    
    private String getLocationNameFromCoordinates(double latitude, double longitude) {
        try {
            // Using Nominatim (OpenStreetMap) for reverse geocoding - provides better location names
            ReverseGeocodeResponse geocodeResponse = nominatimClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/reverse")
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .queryParam("format", "json")
                            .queryParam("addressdetails", "1")
                            .build())
                    .retrieve()
                    .bodyToMono(ReverseGeocodeResponse.class)
                    .block();

            if (geocodeResponse != null) {
                ReverseGeocodeResponse.AddressComponents address = geocodeResponse.getAddress();
                
                // Build location name with priority for Indian addresses:
                // neighbourhood > suburb > locality > city_district > residential > city/town
                if (address != null) {
                    StringBuilder locationName = new StringBuilder();
                    String primaryLocation = null;
                    
                    // Try multiple fields to find the most specific location name
                    if (address.getNeighbourhood() != null && !address.getNeighbourhood().isEmpty()) {
                        primaryLocation = address.getNeighbourhood();
                    } else if (address.getSuburb() != null && !address.getSuburb().isEmpty()) {
                        primaryLocation = address.getSuburb();
                    } else if (address.getLocality() != null && !address.getLocality().isEmpty()) {
                        primaryLocation = address.getLocality();
                    } else if (address.getCityDistrict() != null && !address.getCityDistrict().isEmpty()) {
                        primaryLocation = address.getCityDistrict();
                    } else if (address.getResidential() != null && !address.getResidential().isEmpty()) {
                        primaryLocation = address.getResidential();
                    } else if (address.getQuarter() != null && !address.getQuarter().isEmpty()) {
                        primaryLocation = address.getQuarter();
                    }
                    
                    if (primaryLocation != null && !primaryLocation.isEmpty()) {
                        locationName.append(primaryLocation);
                    }
                    
                    // Add city/town for context
                    String city = address.getCity() != null ? address.getCity() : 
                                 (address.getTown() != null ? address.getTown() : 
                                  (address.getVillage() != null ? address.getVillage() : null));
                    
                    if (city != null && !city.isEmpty()) {
                        if (locationName.length() > 0 && !city.equalsIgnoreCase(locationName.toString())) {
                            locationName.append(", ").append(city);
                        } else if (locationName.length() == 0) {
                            locationName.append(city);
                        }
                    }
                    
                    if (locationName.length() > 0) {
                        return locationName.toString();
                    }
                }
                
                // Fallback to display_name - parse it more intelligently
                if (geocodeResponse.getDisplayName() != null) {
                    String displayName = geocodeResponse.getDisplayName();
                    // For Indian addresses, typically format is: "Location, City, State, Country"
                    // Extract first two parts for better accuracy
                    String[] parts = displayName.split(",");
                    if (parts.length >= 2) {
                        // Return first two parts (usually locality and city)
                        return parts[0].trim() + ", " + parts[1].trim();
                    } else if (parts.length == 1) {
                        return parts[0].trim();
                    }
                    return displayName;
                }
            }
        } catch (Exception e) {
            // If reverse geocoding fails, we'll use OpenWeatherMap's location name
            System.err.println("Reverse geocoding failed: " + e.getMessage());
        }
        return null;
    }

    private WeatherResponse mapToWeatherResponse(OpenWeatherMapResponse response) {
        if (response == null || response.getWeather() == null || response.getWeather().isEmpty()) {
            throw new RuntimeException("Invalid weather response");
        }

        WeatherResponse.Weather weather = response.getWeather().get(0);
        WeatherResponse.Main main = response.getMain();
        WeatherResponse.Wind wind = response.getWind();
        WeatherResponse.Sys sys = response.getSys();

        return WeatherResponse.builder()
                .location(response.getName())
                .country(sys != null ? sys.getCountry() : "")
                .temperature(main != null ? main.getTemp() : 0.0)
                .feelsLike(main != null ? main.getFeels_like() : 0.0)
                .tempMin(main != null ? main.getTemp_min() : 0.0)
                .tempMax(main != null ? main.getTemp_max() : 0.0)
                .humidity(main != null ? main.getHumidity() : 0)
                .pressure(main != null ? main.getPressure() : 0.0)
                .description(weather.getDescription())
                .mainWeather(weather.getMain())
                .windSpeed(wind != null ? wind.getSpeed() : 0.0)
                .windDirection(wind != null ? wind.getDeg() : 0)
                .visibility(response.getVisibility() / 1000) // Convert to km
                .icon(weather.getIcon())
                .sunrise(sys != null ? LocalDateTime.ofInstant(Instant.ofEpochSecond(sys.getSunrise()), ZoneId.systemDefault()) : null)
                .sunset(sys != null ? LocalDateTime.ofInstant(Instant.ofEpochSecond(sys.getSunset()), ZoneId.systemDefault()) : null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
