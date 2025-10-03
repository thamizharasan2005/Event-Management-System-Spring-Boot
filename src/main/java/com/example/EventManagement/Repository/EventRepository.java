package com.example.EventManagement.Repository;

import com.example.EventManagement.Model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Integer> {

    Optional<Event> findByEventDateAndVenue(LocalDate eventDate, String venue);

    @Query("SELECT e FROM Event e " +
            "WHERE (:keyword IS NULL OR LOWER(e.eventName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:venue IS NULL OR LOWER(e.venue) LIKE LOWER(CONCAT('%', :venue, '%'))) " +
            "AND (:startDate IS NULL OR e.eventDate >= :startDate) " +
            "AND (:endDate IS NULL OR e.eventDate <= :endDate)")
    List<Event> searchEvents(@Param("keyword") String keyword,
                             @Param("venue") String venue,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate);

}
