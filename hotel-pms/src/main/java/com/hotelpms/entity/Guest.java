package com.hotelpms.entity;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "guests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Guest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 30)
    private String idProofType; // PASSPORT, AADHAAR, DRIVING_LICENSE, etc.

    @Column(length = 50)
    private String idProofNumber;

    @Column(length = 255)
    private String address;
}
