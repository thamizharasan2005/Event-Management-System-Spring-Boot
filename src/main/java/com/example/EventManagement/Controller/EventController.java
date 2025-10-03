package com.example.EventManagement.Controller;

import com.example.EventManagement.Model.Event;
import com.example.EventManagement.Model.User;
import com.example.EventManagement.Service.EventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/events")
public class EventController {

    @Autowired
    EventService eventService;

    @PreAuthorize("hasAnyRole('ATTENDEE', 'ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<Event>> getEventInfo(){
        return new ResponseEntity<>(eventService.getEventInfo(), HttpStatus.OK);
    }

    @GetMapping("/id/{eventId}")
    public ResponseEntity<Event> getEventById(@PathVariable int eventId){
        return new ResponseEntity<>(eventService.getEventById(eventId), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<?> addEvent(@Valid @RequestBody Event event){
        try {
            return new ResponseEntity<>(eventService.addEvent(event), HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error got: "+e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update/{eventId}")
    public ResponseEntity<?> updateEventById(@Valid @PathVariable int eventId, @RequestBody Event event){
        return new ResponseEntity<>(eventService.updateEventById(eventId, event), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{eventId}")
    public ResponseEntity<?> deleteEventById(@PathVariable int eventId){
        try{
            eventService.deleteEventById(eventId);
            return ResponseEntity.status(HttpStatus.OK).body("Event with id "+ eventId+" successfully deleted");
        }
        catch(Exception e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Exception: "+e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/participants/{eventId}")
    public ResponseEntity<Set<User>> getRegisteredUsers(@PathVariable int eventId){
        return eventService.getRegisteredUsers(eventId);
    }

    @GetMapping("/events")
    public Page<Event> getEvents(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(defaultValue = "eventDate") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return eventService.getAllEvents(pageable);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Event>> searchEvents(@RequestParam(required = false) String keyword,
                                                    @RequestParam(required = false) String venue,
                                                    @RequestParam(required = false) LocalDate startDate,
                                                    @RequestParam(required = false) LocalDate endDate){
        return ResponseEntity.ok(eventService.searchEvents(keyword, venue, startDate, endDate));
    }

    @PostMapping("/{eventId}/register/{userId}")
    public ResponseEntity<Event> registerToEvent(@PathVariable int eventId,
                                                    @PathVariable int userId){
        return ResponseEntity.ok(eventService.registerUser(eventId, userId));
    }

    @PostMapping("/{eventId}/unregister/{userId}")
    public ResponseEntity<Event> unRegisterToEvent(@PathVariable int eventId,
                                                    @PathVariable int userId){
        return ResponseEntity.ok(eventService.unregisterUser(eventId, userId));
    }

    @PostMapping("/update/status/{eventId}")
    public ResponseEntity<Event> updateEventStatus(@PathVariable int eventId){
        return ResponseEntity.ok(eventService.updateEventStatus(eventId));
    }

}
