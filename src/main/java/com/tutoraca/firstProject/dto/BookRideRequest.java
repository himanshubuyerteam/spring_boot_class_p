package com.tutoraca.firstProject.dto;

public record BookRideRequest(
        Long riderId,
        double pickupLatitude,
        double pickupLongitude,
        double dropLatitude,
        double dropLongitude
) {
}
