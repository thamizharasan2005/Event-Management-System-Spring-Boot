package com.example.EventManagement.Service;

import com.example.EventManagement.Model.Event;
import com.example.EventManagement.Model.User;
import com.example.EventManagement.Repository.EventRepository;
import com.example.EventManagement.Repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    UserRepository userRepo;
    @Autowired
    EventRepository eventRepo;

    @Autowired
    PasswordEncoder passwordEncoder;

    public List<User> getAllUser() {
        return userRepo.findAll();
    }

    public User getUserById(int userId) {
        return userRepo.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User Not found"));
    }

    public User addUser(User user) {
        Optional<User> emailExist=userRepo.findByEmail(user.getEmail());
        if(emailExist.isPresent()){
            throw new RuntimeException("Email already exists.");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));  //Encrypting password
        return userRepo.save(user);
    }


    public User updateUserById(int userId, User user) {
        if(!userRepo.existsById(userId)){
            throw new EntityNotFoundException("User not exist");
        }
        User userExist=getUserById(userId);

        userExist.setUserName(user.getUserName());
        userExist.setEmail(user.getEmail());
        userExist.setRole(user.getRole());
        userExist.setRegisteredEvent(user.getRegisteredEvent());
        userExist.setPassword(passwordEncoder.encode(user.getPassword()));

        Optional<User> emailExist=userRepo.findByEmail(userExist.getEmail());
        if(emailExist.isPresent() && emailExist.get().getUserId() != userId){
            throw new RuntimeException("Email already exist!");
        }
        return userRepo.save(userExist);
    }

    public void deleteUserById(int userId) {
        if(userRepo.existsById(userId)){
            userRepo.deleteById(userId);
            return;
        }
        throw new EntityNotFoundException("User id "+userId+" not found.");
    }

    public boolean isUserRegisteredForEvent(int userId, int eventId) {
        User user = getUserById(userId);
        Event event = eventRepo.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found"));
        return user.getRegisteredEvent().contains(event);
    }

    public User registerForEvent(int userId, int eventId) {
        User user=getUserById(userId);
        Event event=eventRepo.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found"));

        if(isUserRegisteredForEvent(userId, eventId)){
            throw new RuntimeException("User already registered for this event.");
        }

        if(event.getRegisteredUser().size() >= event.getCapacity()){
            throw new RuntimeException("Event is full");
        }

        user.getRegisteredEvent().add(event);
        event.getRegisteredUser().add(user);
        eventRepo.save(event);

        return userRepo.save(user);
    }

    public void cancelRegistration(int userId, int eventId) {
        User user = getUserById(userId);
        Event event = eventRepo.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found"));

        if(!isUserRegisteredForEvent(userId, eventId)){
            throw new RuntimeException("User has not registered for this event.");
        }

        user.getRegisteredEvent().remove(event);
        event.getRegisteredUser().remove(user);
        userRepo.save(user);
        eventRepo.save(event);
    }

    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + email + " not found."));
    }

    public void changePassword(int userId, String newPassword) {
        User user = getUserById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);
    }

    public Set<Event> getUserRegisteredEvents(int userId) {
        User user = getUserById(userId);
        return user.getRegisteredEvent();
    }

    public User updateUserRole(int userId, String role) {
        User user = getUserById(userId);
        try {
            User.Role role1 = User.Role.valueOf(role.toUpperCase());
            user.setRole(role1);
        }
        catch (Exception e){
            throw new IllegalStateException("Incompatible type of role");
        }

        return userRepo.save(user);
    }

    public Set<User> getUsersByEvent(int eventId) {
        Event event = eventRepo.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Event not found"));
        return event.getRegisteredUser();
    }

}
