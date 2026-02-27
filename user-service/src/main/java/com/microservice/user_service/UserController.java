package com.microservice.user_service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public Users createUser(@RequestBody Users user){
        return userRepository.save(user);
    }

    @GetMapping("/{id}")
    public Users getUser(@PathVariable Long id){
        return userRepository.findById(id).orElse(null);
    }
}
