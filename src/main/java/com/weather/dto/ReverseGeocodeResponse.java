package com.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReverseGeocodeResponse {
    
    @JsonProperty("display_name")
    private String displayName;
    
    @JsonProperty("address")
    private AddressComponents address;
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AddressComponents {
        @JsonProperty("neighbourhood")
        private String neighbourhood;
        
        @JsonProperty("suburb")
        private String suburb;
        
        @JsonProperty("city")
        private String city;
        
        @JsonProperty("town")
        private String town;
        
        @JsonProperty("village")
        private String village;
        
        @JsonProperty("county")
        private String county;
        
        @JsonProperty("state")
        private String state;
        
        @JsonProperty("state_district")
        private String stateDistrict;
        
        @JsonProperty("city_district")
        private String cityDistrict;
        
        @JsonProperty("district")
        private String district;
        
        @JsonProperty("locality")
        private String locality;
        
        @JsonProperty("quarter")
        private String quarter;
        
        @JsonProperty("residential")
        private String residential;
        
        @JsonProperty("road")
        private String road;
        
        @JsonProperty("country")
        private String country;
        
        @JsonProperty("postcode")
        private String postcode;
    }
}
