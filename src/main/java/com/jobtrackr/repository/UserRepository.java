// =====================================================================
// UserRepository.java - The Data Access Layer for User
// =====================================================================
// A "Repository" in Spring Data JPA is an INTERFACE (not a class!)
// that gives us pre-built database operations for FREE, without us
// writing a single line of SQL!
//
// HOW IT WORKS:
// 1. We create an interface that EXTENDS JpaRepository.
// 2. Spring Boot automatically creates a concrete implementation
//    of this interface at startup.
// 3. We just inject this interface and call its methods.
//
// JpaRepository<User, Long> means:
//   - User = The Entity type this repository manages
//   - Long = The data type of the primary key (our id field is Long)
// =====================================================================

package com.jobtrackr.repository;  // This file lives in the 'repository' package

// Import our User entity that this repository will work with
import com.jobtrackr.model.User;

// JpaRepository comes from Spring Data JPA.
// It already provides these methods for FREE, no code needed:
//   - save(user)         → INSERT or UPDATE a user in the database
//   - findById(id)       → SELECT * FROM users WHERE id = ?
//   - findAll()          → SELECT * FROM users  (get ALL users)
//   - deleteById(id)     → DELETE FROM users WHERE id = ?
//   - count()            → SELECT COUNT(*) FROM users
//   - existsById(id)     → Check if a user with this ID exists
//   ...and many more!
import org.springframework.data.jpa.repository.JpaRepository;

// @Repository marks this as a Spring-managed Data Access Object (DAO).
// Spring will scan for this annotation and register it as a bean.
// Note: When extending JpaRepository, the @Repository annotation is
// technically optional (Spring detects it automatically), but
// it's good practice to include it for clarity and better
// exception handling (Spring translates DB exceptions).
import org.springframework.stereotype.Repository;

// Optional is a Java wrapper that safely handles the case where
// a value might be null (e.g., user not found).
import java.util.Optional;


@Repository  // Marks this as a Spring Data repository component
public interface UserRepository extends JpaRepository<User, Long> {
    // We extend JpaRepository to get all the built-in CRUD operations for FREE!

    // ---------------------------------------------------------------
    // CUSTOM QUERY METHOD: findByUsername
    // ---------------------------------------------------------------
    // Spring Data JPA has a powerful "Query Derivation" feature!
    // By writing a method name that FOLLOWS A SPECIFIC NAMING CONVENTION,
    // Spring automatically generates the SQL query for us.
    //
    // Method name breakdown:
    //   - "find"       → This is a SELECT operation
    //   - "By"         → This indicates the WHERE clause
    //   - "Username"   → This is the field name in our User entity to filter by
    //
    // Spring translates this to: SELECT * FROM users WHERE username = ?
    //
    // We return Optional<User> because:
    //   - The user might NOT exist (wrong username entered)
    //   - Optional is the modern, safe way to handle "value might be null"
    //   - It forces the calling code to explicitly handle the "not found" case
    //   - Without Optional, we'd get a NullPointerException if user not found
    Optional<User> findByUsername(String username);


    // ---------------------------------------------------------------
    // CUSTOM QUERY METHOD: existsByUsername
    // ---------------------------------------------------------------
    // Similar to findByUsername, but returns a boolean (true/false).
    // We use this during REGISTRATION to check if a username is already taken.
    //
    // Spring translates this to: SELECT COUNT(*) > 0 FROM users WHERE username = ?
    // Returns 'true' if at least one user with that username exists,
    // 'false' if the username is available.
    boolean existsByUsername(String username);

    // That's it! With just these 2 custom methods, plus the ~15 inherited
    // methods from JpaRepository, we have a complete data access layer
    // for the User entity. No SQL needed!
}
