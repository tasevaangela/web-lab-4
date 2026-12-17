package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MyRegistrationsController {

    private final RegistrationService registrationService;

    public MyRegistrationsController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/my-registrations")
    public String myRegistrations(HttpServletRequest request, Model model) {

        String username = request.getRemoteUser();

        model.addAttribute(
                "registrations",
                registrationService.findAllByUsername(username)
        );

        return "myRegistrations";
    }

    @PostMapping("/my-registrations/{id}/cancel")
    public String cancelRegistration(
            @PathVariable Long id,
            HttpServletRequest request) {

        String username = request.getRemoteUser();

        registrationService.cancel(id, username);

        return "redirect:/my-registrations";
    }
}
