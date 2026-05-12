package com.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String roomNumber;
    private Double pricePerNight;
    private Integer capacity;

    @ManyToOne
    @JoinColumn(name = "type_id")
    private RoomType roomType;
}