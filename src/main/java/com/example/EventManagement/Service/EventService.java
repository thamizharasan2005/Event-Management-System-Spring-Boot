package com.example.EventManagement.Service;

import com.example.EventManagement.Model.Event;
import com.example.EventManagement.Model.User;
import com.example.EventManagement.Repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class EventService {

    @Autowired
    EventRepository eventRepo;
    @Autowired
    UserService userService;

    public List<Event> getEventInfo() {
        return eventRepo.findAll();
    }

    public Event getEventById(int eventId) {
        return eventRepo.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Not found"));
    }

    public Event addEvent(Event event) {
        Optional<Event> existEvent=eventRepo.findByEventDateAndVenue(event.getEventDate(), event.getVenue());
        if(existEvent.isPresent()){
            throw new RuntimeException(" An event has already registered on this date in this venue.");
        }

        return eventRepo.save(event);
    }

    public Event updateEventById(int eventId, Event event) {
        if(! eventRepo.existsById(eventId)){
            throw new EntityNotFoundException("Event not found.");
        }
        Event event1=getEventById(eventId);

        event1.setEventName(event.getEventName());
        event1.setCapacity(event.getCapacity());
        event1.setVenue(event.getVenue());
        event1.setDescription(event.getDescription());
        event1.setRegisteredUser(event.getRegisteredUser());
        event1.setEventDate(event.getEventDate());

        return eventRepo.save(event1);
    }

    public void deleteEventById(int eventId){
        if(! eventRepo.existsById(eventId)){
            throw new EntityNotFoundException("There is no such event with Event Id "+eventId);
        }
        eventRepo.deleteById(eventId);
    }

    public ResponseEntity<Set<User>> getRegisteredUsers(int eventId) {
        try {
            Event event = getEventById(eventId);
            return new ResponseEntity<>(event.getRegisteredUser(), HttpStatus.OK);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Page<Event> getAllEvents(Pageable pageable) {
        return eventRepo.findAll(pageable);
    }

    public Event registerUser(int eventId, int userId) {
        User user = userService.getUserById(userId);
        Event event = getEventById(eventId);

        if (event.getRegisteredUser().size() >= event.getCapacity()) {
            throw new RuntimeException("Event is already full");
        }
        if (event.getRegisteredUser().contains(user)) {
            throw new RuntimeException("User already registered for this event");
        }

        event.getRegisteredUser().add(user);
        return eventRepo.save(event);
    }

    public Event unregisterUser(int eventId, int userId) {
        User user = userService.getUserById(userId);
        Event event = getEventById(eventId);

        if (!event.getRegisteredUser().contains(user)) {
            throw new RuntimeException("User not registered for this event");
        }

        event.getRegisteredUser().remove(user);
        return eventRepo.save(event);
    }

    //search by parameters
    public List<Event> searchEvents(String keyword, String venue, LocalDate startDate, LocalDate endDate) {
        return eventRepo.searchEvents(keyword, venue, startDate, endDate);
    }

    public Event updateEventStatus(int eventId) {
        Event event = getEventById(eventId);
        LocalDate today = LocalDate.now();

        if (event.getEventDate().isAfter(today)) {
            event.setStatus(Event.EventStatus.UPCOMING);
        } else if (event.getEventDate().isEqual(today)) {
            event.setStatus(Event.EventStatus.ONGOING);
        } else {
            event.setStatus(Event.EventStatus.COMPLETED);
        }

        return eventRepo.save(event);
    }


}
