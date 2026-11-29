package com.citucss.sims.Entity;

import jakarta.persistence.*;

/** A study subject offered on the platform (managed by the admin). */
@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true, length = 30)
    public String code;

    @Column(nullable = false, length = 150)
    public String name;
}
