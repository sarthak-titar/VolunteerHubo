package com.volunteerhub.repository;
import org.springframework.data.domain.Sort;

import com.volunteerhub.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    // search by title or location
   
	
//	List<Event> findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(String title, String location);

	List<Event> findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(String title, String location, Sort sort);
}
