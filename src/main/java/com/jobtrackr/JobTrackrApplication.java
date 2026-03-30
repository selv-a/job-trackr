// =====================================================================
// JobTrackrApplication.java - The Main Entry Point
// =====================================================================
// Every Spring Boot application needs ONE main class with a main() method.
// This is the very first file that runs when you start the server.
// Think of it as the "ignition key" for the entire Spring Boot engine.
// =====================================================================

package com.jobtrackr;  // This declares the "package" (folder namespace) this file belongs to.

// We need to import the classes we are going to use.
// Spring Boot's auto-configuration magic is loaded by @SpringBootApplication.
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication is a POWERFUL "combo annotation". It combines:
//   1. @Configuration     → Marks this as a source of Spring Bean definitions
//   2. @EnableAutoConfiguration → Tells Spring Boot to automatically set up things
//                                  (like database connections) based on what libraries
//                                  are in our pom.xml
//   3. @ComponentScan     → Tells Spring to scan THIS package and all sub-packages
//                            for our custom classes (@RestController, @Service, etc.)
@SpringBootApplication
public class JobTrackrApplication {

    // The standard Java main method - this is where Java ALWAYS starts execution.
    public static void main(String[] args) {
        // SpringApplication.run() bootstraps the entire Spring Boot application:
        // 1. Starts the embedded Tomcat web server
        // 2. Connects to the PostgreSQL database
        // 3. Creates all the database tables (based on our @Entity classes)
        // 4. Registers all our REST API routes
        SpringApplication.run(JobTrackrApplication.class, args);
        System.out.println("🚀 JobTrackr backend is running at http://localhost:8080");
    }
}
