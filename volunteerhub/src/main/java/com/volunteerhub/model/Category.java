package com.volunteerhub.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    // One category -> many events
    @OneToMany(mappedBy = "category")
    private List<Event> events = new ArrayList<>();

    public Category() {}
    public Category(String name) { this.name = name; }
}
