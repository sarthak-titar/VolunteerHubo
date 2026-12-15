package com.volunteerhub.model;
import java.util.Optional;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

// A user volunteering for an event. DB-level unique key also blocks duplicates.
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "event_id"}))
@Getter @Setter
public class Registration {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private User user;
    @ManyToOne
    private Event event;
    private LocalDate registeredOn = LocalDate.now();
    private boolean attended;   // did the volunteer actually come?
    private int hours;          // volunteer hours given by admin
}
