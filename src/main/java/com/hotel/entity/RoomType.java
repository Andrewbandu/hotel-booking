package com.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Data
@Entity
@Table(name = "room_types")
public class RoomType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    // Саме цього поля не вистачало для відображення картинок на сайті
    private String imagePath;

    @OneToMany(mappedBy = "roomType")
    private List<Room> rooms;
}