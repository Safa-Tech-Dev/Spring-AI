package com.safa.travelai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;
import org.stringtemplate.v4.ST;

@Component
public class WeatherTools {

    // getForcast

    @Tool(name = "getForecast", description = "Get the weather forecast for a specific city and date")
    public String getForecast(String city, String date){

        return city + " on " + date + ": 31C, Light rain, humidity 78%";
    }


}
