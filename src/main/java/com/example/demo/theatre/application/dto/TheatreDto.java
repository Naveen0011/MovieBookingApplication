package com.example.demo.theatre.application.dto;
import com.example.demo.theatre.domain.Theatre;
public record TheatreDto(Long id, String name, String city, String address, int totalCapacity, String contactEmail, boolean active) {
    public static TheatreDto from(Theatre t) {
        return new TheatreDto(t.getId(), t.getName(), t.getCity(), t.getAddress(), t.getTotalCapacity(), t.getContactEmail(), t.isActive());
    }
}
