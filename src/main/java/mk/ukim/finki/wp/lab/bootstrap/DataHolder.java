
package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class DataHolder {

    public static List<Workshop> workshops = null;
    public static List<Instructor> instructors = null;
    public static List<Registration> registrations = null;


@PostConstruct
public void init() {

    instructors = new ArrayList<>(Arrays.asList(
            new Instructor(1L, "John", "Smith", "john@gmail.com", "Java Programming"),
            new Instructor(2L, "Emily", "Johnson", "emily@gmail.com", "Web Development"),
            new Instructor(3L, "David", "Brown", "david@gmail.com", "Databases")
    ));

    workshops = new ArrayList<>(Arrays.asList(
            new Workshop(1L, "Java Basics", "Programming", 250, 20, instructors.get(0)),
            new Workshop(2L, "Spring Boot", "Programming", 350, 15, instructors.get(0)),
            new Workshop(3L, "Web Development", "Web", 300, 10, instructors.get(1)),
            new Workshop(4L, "Database Fundamentals", "Database", 200, 25, instructors.get(2)),
            new Workshop(5L, "Python for Beginners", "Programming", 220, 18, instructors.get(0)),
            new Workshop(6L, "HTML and CSS", "Web", 15.0, 300, instructors.get(1)),
            new Workshop(7L, "JavaScript Essentials", "Web", 280, 12, instructors.get(1)),
            new Workshop(8L, "Software Testing", "Testing", 240, 8, instructors.get(2)),
            new Workshop(9L, "Cloud Computing", "Cloud", 400, 0, instructors.get(2)),
            new Workshop(10L, "Cybersecurity Basics", "Security", 320, 14, instructors.get(2))
    ));

    registrations = new ArrayList<>();
}

}
