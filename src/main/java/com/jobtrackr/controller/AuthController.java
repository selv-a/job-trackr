// =====================================================================
// AuthController.java - REST API Endpoints for Login & Registration
// =====================================================================
// A "Controller" handles incoming HTTP requests from the frontend.
// It receives the request, validates it, calls the Service, and
// returns an HTTP response back to the frontend.
//
// @RestController = @Controller + @ResponseBody (returns JSON by default)
// @RequestMapping = All endpoints in this class start with /api/auth
// =====================================================================

package com.jobtrackr.controller;

import com.jobtrackr.dto.AuthRequest;
import com.jobtrackr.dto.AuthResponse;
import com.jobtrackr.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")  // All routes here start with /api/auth
@CrossOrigin(origins = "*")   // Allow requests from the frontend (HTML file or localhost:3000)
public class AuthController {

    @Autowired
    private UserService userService;

    // ---------------------------------------------------------------
    // ENDPOINT: POST /api/auth/register
    // ---------------------------------------------------------------
    // Called by the frontend when the user clicks "Register".
    // Request Body (JSON):  { "username": "john", "password": "pass123" }
    // Success Response:     200 OK with AuthResponse JSON
    // Failure Response:     400 Bad Request if username is taken
    // ---------------------------------------------------------------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request) {
        try {
            AuthResponse response = userService.registerUser(request);
            return ResponseEntity.ok(response);  // 200 OK
        } catch (RuntimeException e) {
            // Return 400 Bad Request with the error message
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // ENDPOINT: POST /api/auth/login
    // ---------------------------------------------------------------
    // Called by the frontend when the user clicks "Login".
    // Request Body (JSON):  { "username": "john", "password": "pass123" }
    // Success Response:     200 OK with AuthResponse JSON
    // Failure Response:     401 Unauthorized if credentials are wrong
    // ---------------------------------------------------------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            AuthResponse response = userService.loginUser(request);
            return ResponseEntity.ok(response);  // 200 OK
        } catch (RuntimeException e) {
            // Return 401 Unauthorized with the error message
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }
}
