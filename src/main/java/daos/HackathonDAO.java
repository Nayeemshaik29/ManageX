package daos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Hackathon features: project submissions, judge scores and the leaderboard. */
public class HackathonDAO {

    /** One project submission with its scores. Plain fields keep the JSPs short. */
    public static class Sub {
        public int id, teamId, teamSize, reviews;
        public String teamName, leaderName, title, description, liveUrl, repoUrl, demoUrl;
        public double avg;          // average total out of 40, 0 when not reviewed
        public boolean reviewedByMe;
        public int innovation, technical, design, impact;   // this judge's own scores
        public String myComments;
    }

    /** One judge's review of one submission. */
    public static class Review {
        public String judgeName, comments;
        public int innovation, technical, design, impact;
        public int total() { return innovation + technical + design + impact; }
    }

    private static final String LIST_SQL =
        "SELECT s.submission_id, s.team_id, t.team_name, u.full_name, s.title, s.description, "
      + "s.live_url, s.repo_url, s.demo_url, "
      + "(SELECT COUNT(*) FROM team_members tm WHERE tm.team_id = s.team_id) AS members, "
      + "(SELECT COUNT(*) FROM evaluations e WHERE e.submission_id = s.submission_id) AS reviews, "
      + "(SELECT AVG(e.innovation + e.technical + e.design + e.impact) FROM evaluations e "
      + "  WHERE e.submission_id = s.submission_id) AS avg_total, "
      + "m.innovation, m.technical, m.design, m.impact, m.comments, m.evaluation_id "
      + "FROM submissions s JOIN teams t ON t.team_id = s.team_id "
      + "LEFT JOIN users u ON u.user_id = t.leader_id "
      + "LEFT JOIN evaluations m ON m.submission_id = s.submission_id AND m.judge_id = ? "
      + "ORDER BY s.updated_at DESC";

    /** All submissions; the "my" fields hold the given judge's scores (pass 0 for none). */
    public List<Sub> listSubmissions(int judgeId) {
        List<Sub> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(LIST_SQL)) {
            ps.setInt(1, judgeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Sub s = new Sub();
                    s.id = rs.getInt("submission_id");
                    s.teamId = rs.getInt("team_id");
                    s.teamName = rs.getString("team_name");
                    s.leaderName = rs.getString("full_name");
                    s.title = rs.getString("title");
                    s.description = rs.getString("description");
                    s.liveUrl = rs.getString("live_url");
                    s.repoUrl = rs.getString("repo_url");
                    s.demoUrl = rs.getString("demo_url");
                    s.teamSize = rs.getInt("members") + 1;   // members plus the leader
                    s.reviews = rs.getInt("reviews");
                    s.avg = rs.getDouble("avg_total");
                    s.reviewedByMe = rs.getObject("evaluation_id") != null;
                    if (s.reviewedByMe) {
                        s.innovation = rs.getInt("innovation");
                        s.technical = rs.getInt("technical");
                        s.design = rs.getInt("design");
                        s.impact = rs.getInt("impact");
                        s.myComments = rs.getString("comments");
                    }
                    out.add(s);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }

    /** Submissions ranked by average score; unreviewed ones last. */
    public List<Sub> leaderboard() {
        List<Sub> list = listSubmissions(0);
        list.sort(Comparator.<Sub>comparingInt(s -> s.reviews > 0 ? 0 : 1)
                .thenComparing((a, b) -> Double.compare(b.avg, a.avg))
                .thenComparing(a -> a.teamName == null ? "" : a.teamName));
        return list;
    }

    public Sub findByTeam(int teamId) {
        for (Sub s : listSubmissions(0)) if (s.teamId == teamId) return s;
        return null;
    }

    /** Create or update a team's submission; only the team's leader may do it. */
    public boolean saveSubmission(int teamId, int leaderId, String title, String description,
                                  String liveUrl, String repoUrl, String demoUrl) {
        try (Connection c = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM teams WHERE team_id = ? AND leader_id = ?")) {
                ps.setInt(1, teamId);
                ps.setInt(2, leaderId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return false;
                }
            }
            String sql = "INSERT INTO submissions (team_id, title, description, live_url, repo_url, demo_url, submitted_by) "
                       + "VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE title=VALUES(title), description=VALUES(description), "
                       + "live_url=VALUES(live_url), repo_url=VALUES(repo_url), demo_url=VALUES(demo_url), submitted_by=VALUES(submitted_by)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, teamId);
                ps.setString(2, title);
                ps.setString(3, description);
                ps.setString(4, liveUrl);
                ps.setString(5, repoUrl);
                ps.setString(6, demoUrl);
                ps.setInt(7, leaderId);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Create or update one judge's scores (each 1 to 10) for a submission. */
    public boolean saveReview(int submissionId, int judgeId, int innovation, int technical,
                              int design, int impact, String comments) {
        String sql = "INSERT INTO evaluations (submission_id, judge_id, innovation, technical, design, impact, comments) "
                   + "VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE innovation=VALUES(innovation), technical=VALUES(technical), "
                   + "design=VALUES(design), impact=VALUES(impact), comments=VALUES(comments)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, submissionId);
            ps.setInt(2, judgeId);
            ps.setInt(3, innovation);
            ps.setInt(4, technical);
            ps.setInt(5, design);
            ps.setInt(6, impact);
            ps.setString(7, comments);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Review> reviewsFor(int submissionId) {
        List<Review> out = new ArrayList<>();
        String sql = "SELECT u.full_name, e.innovation, e.technical, e.design, e.impact, e.comments "
                   + "FROM evaluations e JOIN users u ON u.user_id = e.judge_id "
                   + "WHERE e.submission_id = ? ORDER BY e.created_at";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, submissionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = new Review();
                    r.judgeName = rs.getString(1);
                    r.innovation = rs.getInt(2);
                    r.technical = rs.getInt(3);
                    r.design = rs.getInt(4);
                    r.impact = rs.getInt(5);
                    r.comments = rs.getString(6);
                    out.add(r);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }
}
