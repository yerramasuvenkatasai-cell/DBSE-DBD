package com.klh.pharma.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "medicines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String genericName;
    private String manufacturer;
    private String dosageForm; // tablet, syrup, injection...
    private String strength;   // e.g. 500mg

    @Column(nullable = false)
    private String category; // e.g. Antibiotic, Analgesic

    @Column(nullable = false)
    private Integer reorderLevel; // triggers low-stock alert when total stock <= this
}
