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

@WebServlet(
        name = "registrationServlet",
        urlPatterns = "/servlet/registration",
        loadOnStartup = 1
)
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
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String workshopTitle = request.getParameter("workshopTitle");
        String participantName = request.getParameter("participantName");
        String participantEmail = request.getParameter("participantEmail");
        String numSeatsParameter = request.getParameter("numSeats");

        try {
            int numSeats = Integer.parseInt(numSeatsParameter);

            String username = request.getRemoteUser();

            Registration registration = registrationService.register(
                    username,
                    workshopTitle,
                    participantName,
                    participantEmail,
                    numSeats
            );

            String clientIp = request.getRemoteAddr();
            String userAgent = request.getHeader("User-Agent");

            JakartaServletWebApplication application =
                    JakartaServletWebApplication.buildApplication(
                            getServletContext()
                    );

            IWebExchange exchange = application.buildExchange(request, response);
            WebContext webContext = new WebContext(exchange);

            webContext.setVariable("registration", registration);
            webContext.setVariable("clientIp", clientIp);
            webContext.setVariable("userAgent", userAgent);

            templateEngine.process(
                    "registrationConfirmation",
                    webContext,
                    response.getWriter()
            );

        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage();

            if (message == null || message.isBlank()) {
                message = "Invalid registration information";
            }

            response.sendRedirect(
                    "/servlet/workshops?errorMessage="
                            + URLEncoder.encode(message, StandardCharsets.UTF_8)
            );
        }
    }
}
