package com.example.EventManagement.Controller;

import com.example.EventManagement.Model.User;
import com.example.EventManagement.Service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/")
public class UserController {

    @Autowired
    UserService userService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUser(){
        return new ResponseEntity<>(userService.getAllUser(), HttpStatus.OK) ;
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable int userId){
        return new ResponseEntity<>(userService.getUserById(userId), HttpStatus.OK);
    }

    @GetMapping("/user")
    public ResponseEntity<User> getUserByEmail(@RequestParam String email){
        return new ResponseEntity<>(userService.getUserByEmail(email), HttpStatus.OK);
    }

    @PostMapping("/users")
    public ResponseEntity<?> addUser(@Valid @RequestBody User user){
        try {
            return new ResponseEntity<>(userService.addUser(user), HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/users/{userId}/events/{eventId}")
    public ResponseEntity<?> registerForEvent(@PathVariable int userId, @PathVariable int eventId){
        try {
            return new ResponseEntity<>(userService.registerForEvent(userId, eventId), HttpStatus.OK);
        }
        catch(Exception e){
            return ResponseEntity.internalServerError().body("Error message: "+e.getMessage());
        }
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<?> updateUserById(@PathVariable int userId, @RequestBody User user){
        try{
            return new ResponseEntity<>(userService.updateUserById(userId, user), HttpStatus.OK);
        }
        catch(Exception e){
            return  ResponseEntity.internalServerError()
                    .body("Something went wrong!\nDetails might already exists.");
        }
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUserById(@PathVariable int userId){
        try {
            userService.deleteUserById(userId);
            return ResponseEntity.ok().body("User deleted successfully.");
        }
        catch (EntityNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
        catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong.");
        }
    }

    @DeleteMapping("/users/{userId}/events/{eventId}")
    public ResponseEntity<?> cancelRegistration(@PathVariable int userId, @PathVariable int eventId){
        userService.cancelRegistration(userId,eventId);
        return ResponseEntity.ok()
                .body("User with id "+ userId+" successfully cancelled the event with id "+eventId);
    }

    @PostMapping("/password-change/{userId}")
    public ResponseEntity<?> changePassword(@PathVariable int userId, @RequestParam String password){
        userService.changePassword(userId, password);
        return new ResponseEntity<>( HttpStatus.OK);
    }

    @GetMapping("/all-events/{userId}")
    public ResponseEntity<?> getAllEventsByUser(@PathVariable int userId){
        return new ResponseEntity<>(userService.getUserRegisteredEvents(userId), HttpStatus.OK);
    }

    @PostMapping("/update/{userId}")
    public ResponseEntity<?> getAllEventsByUser(@PathVariable int userId, @RequestParam String role){
        return new ResponseEntity<>(userService.updateUserRole(userId, role), HttpStatus.OK);
    }

    @GetMapping("/all-users/{eventId}")
    public ResponseEntity<?> getAllUsersByEvent(@PathVariable int eventId){
        return new ResponseEntity<>(userService.getUsersByEvent(eventId), HttpStatus.OK);
    }
}
