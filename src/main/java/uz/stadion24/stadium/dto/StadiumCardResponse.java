package uz.stadion24.stadium.dto;

import java.math.BigDecimal;

public record StadiumCardResponse(
        Long id,
        String name,
        String address,
        String imageUrl,
        BigDecimal hourlyPrice,
        Integer depositPercent,
        Double distanceKm
) {}
