package com.volunteerhub;

import com.volunteerhub.model.*;
import com.volunteerhub.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;

@SpringBootApplication
public class VolunteerHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(VolunteerHubApplication.class, args);
    }

    // Runs once at startup: creates the admin account, categories and sample events
    @Bean
    CommandLineRunner seed(UserRepository users, CategoryRepository cats, EventRepository events, PasswordEncoder enc) {
        return args -> {
            if (users.count() > 0) return;
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@volunteerhub.com");
            admin.setPassword(enc.encode("admin123"));
            admin.setRole("ADMIN");
            users.save(admin);

            Category env = cats.save(new Category("Environment"));
            Category edu = cats.save(new Category("Education"));
            Category health = cats.save(new Category("Health"));

            events.save(sample("Beach Clean-up", "Clean the beach with the community", "Juhu Beach", 10, 5, env));
            events.save(sample("Teach Kids", "Weekend classes for school children", "Community Hall", 15, 3, edu));
            events.save(sample("Blood Donation Camp", "Help run the donation camp", "City Hospital", 20, 2, health));
        };
    }

    private Event sample(String title, String desc, String place, int daysFromNow, int max, Category c) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription(desc);
        e.setLocation(place);
        e.setEventDate(LocalDate.now().plusDays(daysFromNow));
        e.setMaxVolunteers(max);
        e.setCategory(c);
        return e;
    }
}
