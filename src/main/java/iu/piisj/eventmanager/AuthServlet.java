package iu.piisj.eventmanager;

import iu.piisj.eventmanager.usermanagement.User;
import iu.piisj.eventmanager.usermanagement.UserRole;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebFilter("/*")
public class AuthServlet implements Filter {

    private static final String LOGIN_PAGE = "/login.xhtml";

    // Seiten die ohne Login erreichbar sind
    private static final List<String> PUBLIC_PAGES = List.of(
            "/login.xhtml",
            "/register.xhtml",
            "/index.xhtml"
    );

    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain) throws ServletException, IOException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String context = req.getContextPath();
        String path = uri.substring(context.length());

        User user = (User) req.getSession().getAttribute("user");

        // JSF Resources erlauben
        if (path.startsWith("/jakarta.faces.resource/")) {
            chain.doFilter(request, response);
            return;
        }

        // Public Pages darf jeder sehen
        if (PUBLIC_PAGES.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Ist der User eingeloggt?
        if (user == null){
            resp.sendRedirect(context + LOGIN_PAGE);
            return;
        }

        // Schutz fuer Verwaltungsseiten (/manage/) - nur TESTMANAGER, RE, ADMIN
        boolean isManagePage = path.startsWith("/manage/");
        if (isManagePage && user.getRole() == UserRole.TESTER){
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }
}
