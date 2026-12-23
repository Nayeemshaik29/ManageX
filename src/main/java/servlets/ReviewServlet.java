package servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import daos.HackathonDAO;

/** A judge (or the admin acting as hackathon head) scores a submission on four criteria, 1 to 10 each. */
@WebServlet("/review")
public class ReviewServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final HackathonDAO dao = new HackathonDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Object role = session == null ? null : session.getAttribute("role");
        if (!"judge".equals(role) && !"admin".equals(role)) {
            resp.sendRedirect("login.jsp");
            return;
        }
        try {
            int submissionId = Integer.parseInt(req.getParameter("submissionId"));
            int innovation = score(req.getParameter("innovation"));
            int technical = score(req.getParameter("technical"));
            int design = score(req.getParameter("design"));
            int impact = score(req.getParameter("impact"));
            String comments = req.getParameter("comments") == null ? "" : req.getParameter("comments").trim();
            if (comments.length() > 2000) comments = comments.substring(0, 2000);
            int judgeId = (Integer) session.getAttribute("userId");
            boolean ok = dao.saveReview(submissionId, judgeId, innovation, technical, design, impact, comments);
            resp.sendRedirect("judge-dashboard.jsp?" + (ok ? "success=review_saved" : "error=review_failed"));
        } catch (Exception e) {
            resp.sendRedirect("judge-dashboard.jsp?error=review_invalid");
        }
    }

    private static int score(String s) {
        int v = Integer.parseInt(s.trim());
        if (v < 1 || v > 10) throw new IllegalArgumentException("score out of range");
        return v;
    }
}
