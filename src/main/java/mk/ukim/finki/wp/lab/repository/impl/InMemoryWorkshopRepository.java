package mk.ukim.finki.wp.lab.repository.impl;

import mk.ukim.finki.wp.lab.bootstrap.DataHolder;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryWorkshopRepository implements WorkshopRepository {

    @Override
    public List<Workshop> findAll() {
        return DataHolder.workshops;
    }

    @Override
    public Optional<Workshop> findByTitle(String title) {
        return DataHolder.workshops.stream()
                .filter(workshop -> workshop.getTitle().equals(title))
                .findFirst();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {

        String searchText = text == null ? "" : text.trim().toLowerCase();

        return DataHolder.workshops.stream()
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
        return DataHolder.workshops.stream()
                .filter(workshop -> workshop.getId().equals(id))
                .findFirst();
    }

    @Override
    public Workshop save(Workshop workshop) {

        if (workshop.getId() == null) {
            Long newId = DataHolder.workshops.stream()
                    .map(Workshop::getId)
                    .filter(id -> id != null)
                    .max(Long::compareTo)
                    .orElse(0L) + 1;

            workshop.setId(newId);
        }

        Optional<Workshop> existingWorkshop = findById(workshop.getId());

        if (existingWorkshop.isPresent()) {
            int index = DataHolder.workshops.indexOf(existingWorkshop.get());
            DataHolder.workshops.set(index, workshop);
        } else {
            DataHolder.workshops.add(workshop);
        }

        return workshop;
    }

    @Override
    public void deleteById(Long id) {
        DataHolder.workshops.removeIf(workshop ->
                workshop.getId().equals(id));
    }
}
