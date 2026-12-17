package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import mk.ukim.finki.wp.lab.service.InstructorService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
public class WorkshopController {

    private final WorkshopService workshopService;
    private final InstructorService instructorService;
    private final InstructorRepository instructorRepository;

    public WorkshopController(WorkshopService workshopService,
                              InstructorService instructorService,
                              InstructorRepository instructorRepository) {
        this.workshopService = workshopService;
        this.instructorService = instructorService;
        this.instructorRepository = instructorRepository;
    }

    @GetMapping("/")
    public String redirectToWorkshops() {
        return "redirect:/workshops";
    }

    @GetMapping("/workshops")
    public String getWorkshopsPage(
            @RequestParam(required = false) String text,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String errorMessage,
            @RequestParam(required = false) Long instructorId,
            HttpServletRequest request,
            Model model) {

        if (text != null && text.isBlank()) {
            text = null;
        }

        List<Workshop> workshops;

        if (instructorId != null) {
            workshops = workshopService.findAllByInstructor(instructorId);
        } else if (text != null || maxPrice != null) {
            workshops = workshopService.search(text, maxPrice);
        } else {
            workshops = workshopService.listAll();
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("instructors", instructorService.findAll());
        model.addAttribute("selectedInstructorId", instructorId);
        model.addAttribute("currentUsername", request.getRemoteUser());

        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
        }

        return "listWorkshops";
    }

    @GetMapping("/workshops/workshop-form")
    public String getAddWorkshopPage(
            HttpServletRequest request,
            Model model) {

        if (request.isUserInRole("INSTRUCTOR")) {
            Instructor instructor = getLoggedInInstructor(request);
            model.addAttribute("currentInstructor", instructor);
        } else {
            model.addAttribute("instructors", instructorService.findAll());
        }

        return "workshop-form";
    }

    @GetMapping("/workshops/workshop-form/{id}")
    public String getEditWorkshopForm(
            @PathVariable Long id,
            HttpServletRequest request,
            Model model) {

        boolean allowed = workshopService.canEdit(
                id,
                request.getRemoteUser(),
                request.isUserInRole("ADMIN")
        );

        if (!allowed) {
            throw new AccessDeniedException(
                    "You are not allowed to edit this workshop."
            );
        }

        Workshop workshop = workshopService.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Workshop not found"));

        model.addAttribute("workshop", workshop);

        if (request.isUserInRole("INSTRUCTOR")) {
            Instructor instructor = getLoggedInInstructor(request);
            model.addAttribute("currentInstructor", instructor);
        } else {
            model.addAttribute("instructors", instructorService.findAll());
        }

        return "workshop-form";
    }

    @PostMapping("/workshops/add")
    public String saveWorkshop(
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Integer capacity,
            @RequestParam(required = false) Long instructorId,
            HttpServletRequest request) {

        try {
            Instructor instructor;

            if (request.isUserInRole("INSTRUCTOR")) {
                instructor = getLoggedInInstructor(request);
                instructorId = instructor.getId();
            }

            workshopService.create(
                    title, category, price, capacity, instructorId
            );

            return "redirect:/workshops";

        } catch (IllegalArgumentException exception) {
            return "redirect:/workshops?errorMessage="
                    + URLEncoder.encode(exception.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/workshops/edit/{workshopId}")
    public String editWorkshop(
            @PathVariable Long workshopId,
            @RequestParam String title,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam Integer capacity,
            @RequestParam(required = false) Long instructorId,
            HttpServletRequest request) {

        boolean allowed = workshopService.canEdit(
                workshopId,
                request.getRemoteUser(),
                request.isUserInRole("ADMIN")
        );

        if (!allowed) {
            throw new AccessDeniedException(
                    "You are not allowed to edit this workshop."
            );
        }

        try {
            if (request.isUserInRole("INSTRUCTOR")) {
                Instructor instructor = getLoggedInInstructor(request);
                instructorId = instructor.getId();
            }

            workshopService.update(
                    workshopId, title, category, price, capacity, instructorId
            );

            return "redirect:/workshops";

        } catch (IllegalArgumentException exception) {
            return "redirect:/workshops?errorMessage="
                    + URLEncoder.encode(exception.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/workshops/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        workshopService.deleteById(id);
        return "redirect:/workshops";
    }

    private Instructor getLoggedInInstructor(HttpServletRequest request) {
        return instructorRepository.findByUsername(request.getRemoteUser())
                .orElseThrow(() ->
                        new IllegalArgumentException("Instructor account not found"));
    }
}
