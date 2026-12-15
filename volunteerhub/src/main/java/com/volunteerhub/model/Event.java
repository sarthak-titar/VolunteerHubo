package com.volunteerhub.model;
import jakarta.validation.constraints.*;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Title is required")
    private String title;
    @Column(length = 500)
    private String description;
    @NotBlank(message = "Location is required")
    private String location;
    

@NotNull(message = "Date is required")
@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate eventDate;
@Min(value = 1, message = "At least 1 volunteer is needed")
    private int maxVolunteers;   // slot limit

    @ManyToOne
    private Category category;

    // One event -> many registrations (deleted together with the event)
    @OneToMany(mappedBy = "event", cascade = CascadeType.REMOVE)
    private List<Registration> registrations = new ArrayList<>();
    
 // One event -> many feedbacks (deleted together with the event)
    @OneToMany(mappedBy = "event", cascade = CascadeType.REMOVE)
    private List<Feedback> feedbacks = new ArrayList<>();   
}
