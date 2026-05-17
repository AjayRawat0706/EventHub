package com.eventhub.event.repository;

import com.eventhub.event.model.Seat;
import com.eventhub.event.model.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
	long countByEventId(Long eventId);
	List<Seat> findByEventIdOrderBySeatNumber(Long eventId);
	List<Seat> findByEventIdAndStatusOrderBySeatNumber(Long eventId, SeatStatus status);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from Seat s join fetch s.event e join fetch e.venue where e.id = :eventId and s.id in :seatIds")
	List<Seat> findAllForUpdate(@Param("eventId") Long eventId, @Param("seatIds") Collection<Long> seatIds);
}
