package com.volunteerhub.repository;

import com.volunteerhub.model.Event;
import com.volunteerhub.model.Registration;
import com.volunteerhub.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByUserAndEvent(User user, Event event);
    long countByEvent(Event event);
    List<Registration> findByUser(User user);
    Optional<Registration> findByUserAndEvent(User user, Event event);

}
