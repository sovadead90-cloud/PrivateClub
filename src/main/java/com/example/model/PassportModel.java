package com.example.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "Passports")
@Getter
@Setter

public class PassportModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private UUID secretCode;
    @ManyToOne
            @JoinColumn(name = "member_id")
    private MemberModel memberModel;
}
