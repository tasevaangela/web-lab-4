package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataHolder {

    private final InstructorRepository instructorRepository;
    private final WorkshopRepository workshopRepository;

    public DataHolder(InstructorRepository instructorRepository,
                      WorkshopRepository workshopRepository) {
        this.instructorRepository = instructorRepository;
        this.workshopRepository = workshopRepository;
    }

    @PostConstruct
    public void init() {

        Instructor john = findOrCreateInstructor(
                "John", "Smith", "john@gmail.com",
                "Java Programming", "john.smith"
        );

        Instructor emily = findOrCreateInstructor(
                "Emily", "Johnson", "emily@gmail.com",
                "Web Development", "emily.johnson"
        );

        Instructor david = findOrCreateInstructor(
                "David", "Brown", "david@gmail.com",
                "Databases", "david.brown"
        );

        if (workshopRepository.count() == 0) {

            Workshop w1 = new Workshop(null, "Java Basics", "Programming", 250, 20, john);
            Workshop w2 = new Workshop(null, "Spring Boot", "Programming", 350, 15, john);
            Workshop w3 = new Workshop(null, "Web Development", "Web", 300, 10, emily);
            Workshop w4 = new Workshop(null, "Database Fundamentals", "Database", 200, 25, david);
            Workshop w5 = new Workshop(null, "Python for Beginners", "Programming", 220, 18, john);
            Workshop w6 = new Workshop(null, "HTML and CSS", "Web", 15.0, 300, emily);
            Workshop w7 = new Workshop(null, "JavaScript Essentials", "Web", 280, 12, emily);
            Workshop w8 = new Workshop(null, "Software Testing", "Testing", 240, 8, david);
            Workshop w9 = new Workshop(null, "Cloud Computing", "Cloud", 400, 0, david);
            Workshop w10 = new Workshop(null, "Cybersecurity Basics", "Security", 320, 14, david);

            workshopRepository.saveAll(List.of(
                    w1, w2, w3, w4, w5,
                    w6, w7, w8, w9, w10
            ));
        }
    }

    private Instructor findOrCreateInstructor(
            String name,
            String surname,
            String email,
            String expertise,
            String username) {

        Instructor instructor = instructorRepository.findByUsername(username)
                .orElseGet(() -> instructorRepository.findAll().stream()
                        .filter(i -> i.getEmail().equals(email))
                        .findFirst()
                        .orElseGet(Instructor::new));

        instructor.setName(name);
        instructor.setSurname(surname);
        instructor.setEmail(email);
        instructor.setExpertise(expertise);
        instructor.setUsername(username);

        return instructorRepository.save(instructor);
    }
}
