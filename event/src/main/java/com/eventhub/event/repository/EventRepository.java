package com.eventhub.event.repository;

import com.eventhub.event.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
	@Query("""
			select e from Event e
			where (:keyword is null or lower(e.title) like lower(concat('%', :keyword, '%')))
			and (:category is null or lower(e.category) = lower(:category))
			and (:location is null or lower(e.location) like lower(concat('%', :location, '%')))
			order by e.startsAt asc
			""")
	List<Event> search(@Param("keyword") String keyword, @Param("category") String category, @Param("location") String location);
}
