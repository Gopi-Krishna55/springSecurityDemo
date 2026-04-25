package com.example.securtiyDemo.controller;

import com.example.securtiyDemo.entity.RoleEntity;
import com.example.securtiyDemo.entity.UserEntity;
import com.example.securtiyDemo.repository.RoleRepository;
import com.example.securtiyDemo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    DataSource dataSource;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

//    @PostMapping("/users")
//    @PreAuthorize("hasRole('ADMIN')")
//    public String createUser(@RequestParam String username,@RequestParam String password,@RequestParam String role){
//        JdbcUserDetailsManager userDetailsManager = new JdbcUserDetailsManager(dataSource);
//        if(userDetailsManager.userExists(username)){
//            return "User already exists";
//        }
//        UserDetails user = User.withUsername(username).password(passwordEncoder.encode(password)).roles(role).build();
//        userDetailsManager.createUser(user);
//        return "User created successfully";
//    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String createUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String roleName) {

        // Check if user already exists
        if (userRepository.findByUsername(username).isPresent()) {
            return "User already exists";
        }

        // Find or create the role
        RoleEntity role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new RoleEntity(roleName)));

        // Create new user
        UserEntity newUser = new UserEntity();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.getRoles().add(role);

        // Save user
        userRepository.save(newUser);

        return "User created successfully";
    }

}
