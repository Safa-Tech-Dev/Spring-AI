package com.safa.travelai.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Flight {

    private String airline;
    private String source;
    private String destination;
    private String date;
    private Integer price;

}
