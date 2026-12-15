package com.volunteerhub.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

// A user's rating for an event. One feedback per user per event.
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "event_id"}))
@Getter @Setter
public class Feedback {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private User user;
    @ManyToOne
    private Event event;
    private int rating;            // 1 to 5
    @Column(length = 500)
    private String comment;
    private LocalDate givenOn = LocalDate.now();
}