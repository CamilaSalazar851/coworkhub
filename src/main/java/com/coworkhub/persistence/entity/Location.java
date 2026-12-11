package com.coworkhub.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import lombok.*;

@Entity
@Table(name = "locations")
@Getter
@Setter
@NoArgsConstructor
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private String name;
    @Column(nullable = false) private String city;
    private String address;
    @Column(nullable = false) private LocalTime openingTime;
    @Column(nullable = false) private LocalTime closingTime;
    @OneToMany(mappedBy = "location") private List<Room> rooms = new ArrayList<>();
}
