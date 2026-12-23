package com.managex.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Sends mail over SMTP; with SMTP_HOST blank (local use) it prints the message to the log instead. */
@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final JavaMailSender sender;
    private final String host;
    private final String from;
    private final String user;

    public MailService(JavaMailSender sender,
                       @Value("${spring.mail.host:}") String host,
                       @Value("${app.mail.from:}") String from,
                       @Value("${spring.mail.username:}") String user) {
        this.sender = sender;
        this.host = host;
        this.from = from;
        this.user = user;
    }

    public boolean send(String to, String subject, String body) {
        if (host == null || host.isBlank()) {
            log.info("[mail not configured] To: {} | {}\n{}", to, subject, body);
            return true;
        }
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            m.setFrom(from == null || from.isBlank() ? user : from);
            m.setTo(to);
            m.setSubject(subject);
            m.setText(body);
            sender.send(m);
            return true;
        } catch (Exception e) {
            log.error("Could not send mail to {}: {}", to, e.getMessage());
            return false;
        }
    }
}
