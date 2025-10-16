package com.platzi.pizza.service.dto;

import lombok.Data;
//Data Transfer Object
@Data
public class UpdatePizzaPriceDto {
    private int pizzaId;
    private double newPrice;
}
