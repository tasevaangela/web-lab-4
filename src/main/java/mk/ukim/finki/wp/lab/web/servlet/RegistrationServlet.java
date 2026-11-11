package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.web.context.WebApplicationContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "registrationServlet", urlPatterns = "/servlet/registration")
public class RegistrationServlet extends HttpServlet {

    private RegistrationService registrationService;
    private SpringTemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        super.init();

        WebApplicationContext context =
                (WebApplicationContext) getServletContext().getAttribute(
                        WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE
                );

        if (context == null) {
            throw new ServletException("Spring application context was not found.");
        }

        registrationService = context.getBean(RegistrationService.class);
        templateEngine = context.getBean(SpringTemplateEngine.class);
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String workshopTitle = req.getParameter("workshopTitle");
        String participantName = req.getParameter("participantName");
        String participantEmail = req.getParameter("participantEmail");
        String seatsParameter = req.getParameter("numSeats");

        try {
            int numberOfSeats = Integer.parseInt(seatsParameter);

            Registration registration = registrationService.register(
                    workshopTitle,
                    participantName,
                    participantEmail,
                    numberOfSeats
            );

            JakartaServletWebApplication application =
                    JakartaServletWebApplication.buildApplication(
                            getServletContext()
                    );

            IWebExchange exchange = application.buildExchange(req, resp);
            WebContext webContext = new WebContext(exchange);

            webContext.setVariable("registration", registration);
            webContext.setVariable("participantName", registration.getParticipantName());
            webContext.setVariable("participantEmail", registration.getParticipantEmail());
            webContext.setVariable("workshopTitle", registration.getWorkshopTitle());
            webContext.setVariable("numberOfSeats", registration.getNumberOfSeats());
            webContext.setVariable("clientIp", req.getRemoteAddr());
            webContext.setVariable("browser", req.getHeader("User-Agent"));

            templateEngine.process(
                    "registrationConfirmation",
                    webContext,
                    resp.getWriter()
            );

        } catch (IllegalArgumentException e) {
            String message = e.getMessage();

            if (message == null || message.isBlank()) {
                message = "Invalid registration details.";
            }

            String encodedMessage = URLEncoder.encode(
                    message,
                    StandardCharsets.UTF_8
            );

            resp.sendRedirect("/servlet/workshops?errorMessage=" + encodedMessage);
        }
    }
}
