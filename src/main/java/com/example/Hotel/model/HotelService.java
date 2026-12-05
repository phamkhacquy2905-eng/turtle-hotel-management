package com.example.Hotel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelService {
    private String serviceId;
    private String serviceName;
    private BigDecimal price;
}