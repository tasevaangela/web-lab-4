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

        if (instructorRepository.count() == 0) {

            Instructor instructor1 = new Instructor();
            instructor1.setName("John");
            instructor1.setSurname("Smith");
            instructor1.setEmail("john@gmail.com");
            instructor1.setExpertise("Java Programming");

            Instructor instructor2 = new Instructor();
            instructor2.setName("Emily");
            instructor2.setSurname("Johnson");
            instructor2.setEmail("emily@gmail.com");
            instructor2.setExpertise("Web Development");

            Instructor instructor3 = new Instructor();
            instructor3.setName("David");
            instructor3.setSurname("Brown");
            instructor3.setEmail("david@gmail.com");
            instructor3.setExpertise("Databases");

            instructorRepository.save(instructor1);
            instructorRepository.save(instructor2);
            instructorRepository.save(instructor3);
        }

        if (workshopRepository.count() == 0) {

            List<Instructor> instructors = instructorRepository.findAll();

            Instructor john = instructors.stream()
                    .filter(i -> i.getEmail().equals("john@gmail.com"))
                    .findFirst()
                    .orElseThrow();

            Instructor emily = instructors.stream()
                    .filter(i -> i.getEmail().equals("emily@gmail.com"))
                    .findFirst()
                    .orElseThrow();

            Instructor david = instructors.stream()
                    .filter(i -> i.getEmail().equals("david@gmail.com"))
                    .findFirst()
                    .orElseThrow();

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

            workshopRepository.save(w1);
            workshopRepository.save(w2);
            workshopRepository.save(w3);
            workshopRepository.save(w4);
            workshopRepository.save(w5);
            workshopRepository.save(w6);
            workshopRepository.save(w7);
            workshopRepository.save(w8);
            workshopRepository.save(w9);
            workshopRepository.save(w10);
        }
    }
}
