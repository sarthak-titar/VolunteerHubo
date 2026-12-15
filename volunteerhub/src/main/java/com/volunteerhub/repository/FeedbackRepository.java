package com.volunteerhub.repository;

import com.volunteerhub.model.Event;
import com.volunteerhub.model.Feedback;
import com.volunteerhub.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    boolean existsByUserAndEvent(User user, Event event);

    @Query("select avg(f.rating) from Feedback f")
    Double averageRating();
}