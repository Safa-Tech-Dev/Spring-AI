package com.safa.travelai.tools;

import com.safa.travelai.model.Flight;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FlightTools {

    // Fake data of Flight
    private final List<Flight> flights = List.of(
            new Flight("IndiGo", "Delhi", "Goa", "2026-08-21", 4200),
            new Flight("Air India", "Delhi", "Goa", "2026-08-21", 5600),
            new Flight("SpiceJet", "Delhi", "Goa", "2026-08-21", 3900),

            new Flight("IndiGo", "Delhi", "Mumbai", "2026-08-21", 3500),
            new Flight("Air India", "Delhi", "Mumbai", "2026-08-21", 4800),
            new Flight("SpiceJet", "Delhi", "Mumbai", "2026-08-21", 3200)
    );

    // Tool searchFlight
    @Tool( name = "searchFlight",
            description = "Search for flights based on source, destination, " +
                    "and date and return list of available flights with their prices")
    public String searchFlight(String source, String destination, String date) {

        System.out.println("calling searchFlight Tool for " + source + " to " + destination + " on " + date);

        List<Flight> flightList = flights.stream()
                .filter(flight -> flight.getSource().equalsIgnoreCase(source)
                        && flight.getDestination().equalsIgnoreCase(destination)
                        && flight.getDate().equals(date))
                .toList();

        if (flightList.isEmpty()) {
            System.out.println("No flights found for " + source + " to " + destination + " on " + date);
        }
        return flightList.stream()
                .map(flight -> flight.getAirline() + " - " + flight.getPrice() + " INR")
                .collect(Collectors.joining(", "));
    }



}
