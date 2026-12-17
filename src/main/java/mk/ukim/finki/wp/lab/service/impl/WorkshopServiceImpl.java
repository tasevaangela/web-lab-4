package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;

    public WorkshopServiceImpl(WorkshopRepository workshopRepository,
                               InstructorRepository instructorRepository) {
        this.workshopRepository = workshopRepository;
        this.instructorRepository = instructorRepository;
    }

    @Override
    public List<Workshop> listAll() {
        return workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {

        String searchText = text == null ? "" : text.trim().toLowerCase();

        return workshopRepository.findAll().stream()
                .filter(workshop ->
                        searchText.isEmpty()
                                || (workshop.getTitle() != null
                                && workshop.getTitle().toLowerCase().contains(searchText))
                                || (workshop.getCategory() != null
                                && workshop.getCategory().toLowerCase().contains(searchText))
                )
                .filter(workshop ->
                        maxPrice == null || workshop.getPrice() <= maxPrice
                )
                .toList();
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return workshopRepository.findById(id);
    }

    @Override
    public Workshop create(String title, String category, Double price,
                           Integer capacity, Long instructorId) {

        validateWorkshop(title, category, price, capacity);

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor not found"));

        Workshop workshop = new Workshop(
                null, title, category, price, capacity, instructor
        );

        return workshopRepository.save(workshop);
    }

    @Override
    public Workshop update(Long id, String title, String category, Double price,
                           Integer capacity, Long instructorId) {

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Workshop not found"));

        validateWorkshop(title, category, price, capacity);

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor not found"));

        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);

        return workshopRepository.save(workshop);
    }

    @Override
    public void deleteById(Long id) {
        workshopRepository.deleteById(id);
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return workshopRepository.findAllByInstructor_Id(instructorId);
    }

    @Override
    public boolean canEdit(Long workshopId, String username, boolean isAdmin) {

        if (isAdmin) {
            return true;
        }

        if (username == null) {
            return false;
        }

        return workshopRepository.findById(workshopId)
                .map(workshop ->
                        workshop.getInstructor() != null
                                && username.equals(workshop.getInstructor().getUsername())
                )
                .orElse(false);
    }

    private void validateWorkshop(String title, String category,
                                  Double price, Integer capacity) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty");
        }

        if (price == null || price < 0) {
            throw new IllegalArgumentException("Price cannot be negative or empty");
        }

        if (capacity == null || capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative or empty");
        }
    }
}
