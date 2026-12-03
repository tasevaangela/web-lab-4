package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import mk.ukim.finki.wp.lab.service.InstructorService;
import org.springframework.web.context.WebApplicationContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "workshopListServlet", urlPatterns = "/servlet/workshops", loadOnStartup = 1)
public class WorkshopListServlet extends HttpServlet {

    private WorkshopService workshopService;
    private InstructorService instructorService;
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

        workshopService = context.getBean(WorkshopService.class);
        instructorService = context.getBean(InstructorService.class);
        templateEngine = context.getBean(SpringTemplateEngine.class);
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String text = request.getParameter("text");
        String maxPriceParameter = request.getParameter("maxPrice");

        if (text != null && text.isBlank()) {
            text = null;
        }

        Double maxPrice = null;

        if (maxPriceParameter != null && !maxPriceParameter.isBlank()) {
            try {
                maxPrice = Double.parseDouble(maxPriceParameter);
            } catch (NumberFormatException e) {
                response.sendRedirect("/servlet/workshops?errorMessage=Invalid%20maximum%20price");
                return;
            }
        }

        List<Workshop> workshops;

        if (text == null && maxPrice == null) {
            workshops = workshopService.listAll();
        } else {
            workshops = workshopService.search(text, maxPrice);
        }

        JakartaServletWebApplication application =
                JakartaServletWebApplication.buildApplication(
                        getServletContext()
                );

        IWebExchange exchange = application.buildExchange(request, response);
        WebContext webContext = new WebContext(exchange);

        webContext.setVariable("workshops", workshops);
        webContext.setVariable("instructors", instructorService.findAll());
        webContext.setVariable(
                "errorMessage",
                request.getParameter("errorMessage")
        );

        templateEngine.process(
                "listWorkshops",
                webContext,
                response.getWriter()
        );
    }
}
