package util;

import java.util.Properties;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Sends mail through any SMTP server configured with env vars:
 * SMTP_HOST, SMTP_PORT (default 587), SMTP_USER, SMTP_PASS, SMTP_FROM.
 * With SMTP_HOST unset (local development) the message is printed to the server log instead.
 */
public final class Mailer {
    private Mailer() {}

    public static boolean send(String to, String subject, String body) {
        String host = System.getenv("SMTP_HOST");
        if (host == null || host.isEmpty()) {
            System.out.println("[ManageX][mail not configured] To: " + to + " | " + subject + "\n" + body);
            return true;
        }
        final String user = System.getenv("SMTP_USER");
        final String pass = System.getenv("SMTP_PASS");
        String port = System.getenv("SMTP_PORT");
        String from = System.getenv("SMTP_FROM");
        if (from == null || from.isEmpty()) from = user;
        Properties p = new Properties();
        p.put("mail.smtp.host", host);
        p.put("mail.smtp.port", port == null || port.isEmpty() ? "587" : port);
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.connectiontimeout", "10000");
        p.put("mail.smtp.timeout", "10000");
        p.put("mail.smtp.writetimeout", "10000");
        p.put("mail.smtp.auth", String.valueOf(user != null && !user.isEmpty()));
        try {
            Session session = Session.getInstance(p, new javax.mail.Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(user, pass);
                }
            });
            MimeMessage m = new MimeMessage(session);
            m.setFrom(new InternetAddress(from, "ManageX"));
            m.setRecipient(Message.RecipientType.TO, new InternetAddress(to));
            m.setSubject(subject, "UTF-8");
            m.setText(body, "UTF-8");
            Transport.send(m);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
