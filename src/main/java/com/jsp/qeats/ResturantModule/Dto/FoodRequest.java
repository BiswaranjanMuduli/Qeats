package com.jsp.qeats.ResturantModule.Dto;

import com.jsp.lets_eat.ResturantModule.Model.FoodCategory;
import lombok.Data;

@Data
public class FoodRequest {
    private String foodName;
    private String description;
    private Double price;
    private FoodCategory catogry;
    private String imageUrl;
    private Integer stock;
    private Long resturant_id;
}
