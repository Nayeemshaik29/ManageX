package servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import daos.HackathonDAO;

/** A team leader submits (or updates) the team's project with its live link. */
@WebServlet("/submission")
public class SubmissionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final HackathonDAO dao = new HackathonDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        if (session == null || !"team_leader".equals(session.getAttribute("role"))) {
            resp.sendRedirect("login.jsp");
            return;
        }
        try {
            int teamId = Integer.parseInt(req.getParameter("teamId"));
            String title = clean(req.getParameter("title"), 150);
            String description = clean(req.getParameter("description"), 4000);
            String live = clean(req.getParameter("liveUrl"), 500);
            String repo = clean(req.getParameter("repoUrl"), 500);
            String demo = clean(req.getParameter("demoUrl"), 500);
            if (title.isEmpty() || !isWebUrl(live) || (!repo.isEmpty() && !isWebUrl(repo))
                    || (!demo.isEmpty() && !isWebUrl(demo))) {
                resp.sendRedirect("leader-dashboard.jsp?error=submission_invalid");
                return;
            }
            int leaderId = (Integer) session.getAttribute("userId");
            boolean ok = dao.saveSubmission(teamId, leaderId, title, description, live, repo, demo);
            resp.sendRedirect("leader-dashboard.jsp?" + (ok ? "success=submission_saved" : "error=submission_failed"));
        } catch (Exception e) {
            resp.sendRedirect("leader-dashboard.jsp?error=submission_invalid");
        }
    }

    private static String clean(String s, int max) {
        if (s == null) return "";
        s = s.trim();
        return s.length() > max ? s.substring(0, max) : s;
    }

    private static boolean isWebUrl(String s) {
        String l = s.toLowerCase();
        return l.startsWith("https://") || l.startsWith("http://");
    }
}
