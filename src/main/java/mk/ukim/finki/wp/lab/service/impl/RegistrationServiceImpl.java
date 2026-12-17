package mk.ukim.finki.wp.lab.service.impl;

import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    public RegistrationServiceImpl(RegistrationRepository registrationRepository,
                                   WorkshopRepository workshopRepository) {
        this.registrationRepository = registrationRepository;
        this.workshopRepository = workshopRepository;
    }

    @Override
    @Transactional
    public Registration register(String username,
                                 String workshopTitle,
                                 String participantName,
                                 String participantEmail,
                                 int numberOfSeats) {

        if (username == null || username.isBlank()
                || workshopTitle == null || workshopTitle.isBlank()
                || participantName == null || participantName.isBlank()
                || participantEmail == null || participantEmail.isBlank()
                || numberOfSeats < 1) {
            throw new IllegalArgumentException();
        }

        Workshop workshop = workshopRepository.findByTitle(workshopTitle)
                .orElseThrow(IllegalArgumentException::new);

        if (registrationRepository.existsByUsernameAndWorkshop_Id(
                username, workshop.getId())) {
            throw new IllegalArgumentException(
                    "Already registered for this workshop"
            );
        }

        if (numberOfSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        workshop.setCapacity(workshop.getCapacity() - numberOfSeats);
        workshopRepository.save(workshop);

        Registration registration = new Registration(
                null,
                workshop,
                username,
                participantName,
                participantEmail,
                numberOfSeats
        );

        return registrationRepository.save(registration);
    }

    @Override
    public List<Registration> findAllByUsername(String username) {
        return registrationRepository.findAllByUsername(username);
    }

    @Override
    @Transactional
    public void cancel(Long registrationId, String username) {

        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(IllegalArgumentException::new);

        if (!registration.getUsername().equals(username)) {
            throw new AccessDeniedException(
                    "You cannot cancel another user's registration"
            );
        }

        Workshop workshop = registration.getWorkshop();

        workshop.setCapacity(
                workshop.getCapacity() + registration.getNumberOfSeats()
        );

        workshopRepository.save(workshop);
        registrationRepository.delete(registration);
    }
}
