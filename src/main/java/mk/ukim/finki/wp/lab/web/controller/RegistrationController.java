package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/registration")
    public String register(
            @RequestParam String workshopTitle,
            @RequestParam String participantName,
            @RequestParam String participantEmail,
            @RequestParam Integer numSeats,
            HttpServletRequest request,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            Model model) {

        String clientIp = request.getRemoteAddr();
        String username = request.getRemoteUser();

        try {
            Registration registration = registrationService.register(
                    username,
                    workshopTitle,
                    participantName,
                    participantEmail,
                    numSeats
            );

            model.addAttribute("registration", registration);
            model.addAttribute("clientIp", clientIp);
            model.addAttribute("userAgent", userAgent);

            return "registrationConfirmation";

        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage() != null
                    ? exception.getMessage()
                    : "Invalid registration details";

            return "redirect:/workshops?errorMessage="
                    + URLEncoder.encode(message, StandardCharsets.UTF_8);
        }
    }
}
