package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasRole('INSTRUCTOR')")
public class InstructorDashboardController {

    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;
    private final WorkshopService workshopService;

    public InstructorDashboardController(
            WorkshopRepository workshopRepository,
            RegistrationRepository registrationRepository,
            WorkshopService workshopService) {

        this.workshopRepository = workshopRepository;
        this.registrationRepository = registrationRepository;
        this.workshopService = workshopService;
    }

    @GetMapping("/my-workshops")
    public String myWorkshops(
            HttpServletRequest request,
            Model model) {

        String username = request.getRemoteUser();

        List<Workshop> instructorWorkshops =
                workshopRepository.findAllByInstructor_Username(username);

        List<Map<String, Object>> workshopDetails = new ArrayList<>();

        for (Workshop workshop : instructorWorkshops) {

            List<Registration> registrations =
                    registrationRepository.findAllByWorkshop_Id(workshop.getId());

            int totalReservedSeats = registrations.stream()
                    .mapToInt(Registration::getNumberOfSeats)
                    .sum();

            Map<String, Object> details = new LinkedHashMap<>();
            details.put("workshop", workshop);
            details.put("registrationCount", registrations.size());
            details.put("totalReservedSeats", totalReservedSeats);

            workshopDetails.add(details);
        }

        model.addAttribute("workshops", workshopDetails);
        model.addAttribute("username", username);

        return "myWorkshops";
    }

    @GetMapping("/my-workshops/{id}/participants")
    public String workshopParticipants(
            @PathVariable Long id,
            HttpServletRequest request,
            Model model) {

        String username = request.getRemoteUser();

        boolean allowed = workshopService.canEdit(id, username, false);

        if (!allowed) {
            throw new AccessDeniedException(
                    "You are not allowed to view participants of this workshop."
            );
        }

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Workshop not found"));

        List<Registration> participants =
                registrationRepository.findAllByWorkshop_Id(id);

        model.addAttribute("workshop", workshop);
        model.addAttribute("participants", participants);

        return "workshopParticipants";
    }
}
