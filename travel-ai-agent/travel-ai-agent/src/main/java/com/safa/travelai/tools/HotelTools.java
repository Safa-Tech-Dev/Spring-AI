package com.safa.travelai.tools;

import com.safa.travelai.model.Hotel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HotelTools {

    private final List<Hotel> hotels = List.of(
            new Hotel("Sea Breeze Resort", "Goa", 2200, 4.3),
            new Hotel("Budget Stay Inn", "Goa", 1100, 3.8),
            new Hotel("Palm Grove Villas", "Goa", 3500, 4.7),

            new Hotel("City Center Hotel", "Mumbai", 3000, 4.1),
            new Hotel("Luxury Suites", "Mumbai", 5000, 4.9),
            new Hotel("Heritage Inn", "Mumbai", 2500, 4.0)
    );

    // searchHotel tool
    @Tool(name = "searchHotel",
            description = "Search for hotels based on city and maximum price per night and return list of available hotels with their prices and ratings")
    public String searchHotel(String city, int maxPrice) {

        System.out.println("calling searchHotel Tool for " + city + " with max price " + maxPrice);

        List<Hotel> hotelList = hotels.stream()
                .filter(hotel -> hotel.city().equalsIgnoreCase(city)
                        && hotel.pricePerNightINR() <= maxPrice)
                .toList();

        if (hotelList.isEmpty()) {
            System.out.println("No hotels found in " + city + " under price " + maxPrice);
        }
        return hotelList.stream()
                .map(hotel -> hotel.name() + " - " + hotel.pricePerNightINR() + " INR - Rating: " + hotel.rating())
                .toList().toString();
    }
}
