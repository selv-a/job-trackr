// =====================================================================
// UserService.java - Business Logic for User Registration & Login
// =====================================================================
// The "Service" layer sits between the Controller (web layer) and
// the Repository (database layer). It contains the BUSINESS LOGIC.
//
// The Controller receives HTTP requests and delegates to the Service.
// The Service performs the actual work, then talks to the Repository.
// =====================================================================

package com.jobtrackr.service;

import com.jobtrackr.dto.AuthRequest;
import com.jobtrackr.dto.AuthResponse;
import com.jobtrackr.model.User;
import com.jobtrackr.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service  // Marks this as a Spring-managed Service bean
public class UserService {

    // @Autowired tells Spring to automatically inject (provide) the
    // UserRepository instance. We don't need to do "new UserRepository()" manually.
    @Autowired
    private UserRepository userRepository;

    // PasswordEncoder comes from Spring Security.
    // It's used to HASH passwords before saving them to the database.
    // BCrypt hashing is one-way: we can verify but not reverse it.
    @Autowired
    private PasswordEncoder passwordEncoder;

    // ---------------------------------------------------------------
    // METHOD: registerUser
    // ---------------------------------------------------------------
    // Called when the user submits the Registration form.
    // What it does:
    //   1. Checks if the username is already taken
    //   2. Hashes the password using BCrypt
    //   3. Saves the new user to the database
    //   4. Returns a success response
    // ---------------------------------------------------------------
    public AuthResponse registerUser(AuthRequest request) {
        // Step 1: Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            // Throw a custom exception so the Controller can catch it
            // and return a proper 400 Bad Request response.
            throw new RuntimeException("Username already exists: " + request.getUsername());
        }

        // Step 2: Create a new User object
        User newUser = new User();
        newUser.setUsername(request.getUsername());

        // Step 3: HASH the password before saving!
        // NEVER save plain-text passwords. BCrypt turns "password123"
        // into something like "$2a$10$Abc...XYZ" (a scrambled string).
        // Even if the database is hacked, passwords are safe.
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));

        // Step 4: Save the user to the PostgreSQL database
        User savedUser = userRepository.save(newUser);

        // Step 5: Return a success response to the Controller
        return new AuthResponse(savedUser.getId(), savedUser.getUsername(), "Registration successful!");
    }

    // ---------------------------------------------------------------
    // METHOD: loginUser
    // ---------------------------------------------------------------
    // Called when the user submits the Login form.
    // What it does:
    //   1. Finds the user by username
    //   2. Compares the entered password with the hashed DB password
    //   3. Returns a success response or throws an error
    // ---------------------------------------------------------------
    public AuthResponse loginUser(AuthRequest request) {
        // Step 1: Find the user by username. Optional handles "not found".
        User existingUser = userRepository.findByUsername(request.getUsername())
                // If user not found, throw an exception → Controller returns 401
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        // Step 2: Compare the entered raw password with the stored hashed password.
        // passwordEncoder.matches("entered_password", "hashed_from_db")
        // Returns true if they match, false otherwise.
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), existingUser.getPassword());

        if (!passwordMatches) {
            throw new RuntimeException("Invalid username or password");
        }

        // Step 3: Login successful! Return user info.
        return new AuthResponse(existingUser.getId(), existingUser.getUsername(), "Login successful!");
    }
}
