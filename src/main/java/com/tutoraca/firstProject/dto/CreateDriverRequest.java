package com.tutoraca.firstProject.dto;

public record CreateDriverRequest(
        String name,
        double latitude,
        double longitude
) {
}
