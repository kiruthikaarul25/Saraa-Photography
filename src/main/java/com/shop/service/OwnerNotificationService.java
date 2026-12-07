package com.shop.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
public class OwnerNotificationService {

    private static final Logger log = LoggerFactory.getLogger(OwnerNotificationService.class);

    private final JavaMailSender mailSender;

    @Value("${app.notification.owner-email:}")
    private String ownerEmail;

    @Value("${app.mail.from:}")
    private String senderEmail;

    @Value("${spring.mail.username:}")
    private String smtpUsername;

    @Value("${spring.mail.password:}")
    private String smtpPassword;

    @Value("${app.base-url:http://localhost:8765}")
    private String baseUrl;

    public OwnerNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /** Returns the name of the first missing setting, or null when everything is set. */
    private String missingSetting() {
        if (smtpUsername == null || smtpUsername.isBlank()) return "MAIL_USERNAME";
        if (smtpPassword == null || smtpPassword.isBlank()) return "MAIL_PASSWORD";
        if (senderEmail == null || senderEmail.isBlank()) return "MAIL_FROM";
        if (ownerEmail == null || ownerEmail.isBlank()) return "OWNER_NOTIFICATION_EMAIL";
        return null;
    }

    private static Throwable rootCause(Throwable t) {
        Throwable r = t;
        while (r.getCause() != null && r.getCause() != r) r = r.getCause();
        return r;
    }

    public void sendApprovalRequest(
            String type, String username, String rawToken) {

        // 1) Settings check: tells exactly which environment variable is missing
        String missing = missingSetting();
        if (missing != null) {
            log.error("Approval email NOT sent: environment variable {} is not set.", missing);
            throw new IllegalStateException(
                    "Could not send approval email: " + missing + " is not set on the server.");
        }

        String requestType = "SIGNUP".equals(type)
                ? "New Admin Signup"
                : "Admin Password Change";

        String base = baseUrl.replaceAll("/$", "")
                + "/owner/approval/" + rawToken;

        String acceptUrl = base + "?action=accept";
        String rejectUrl = base + "?action=reject";

        String html =
            "<div style=\"font-family:Arial,sans-serif;font-size:14px;color:#222;\">"
          + "<p>Hello Owner,</p>"
          + "<p>A new request requires your approval.</p>"
          + "<p><b>Request Type:</b> " + HtmlUtils.htmlEscape(requestType) + "<br>"
          + "<b>Admin Username:</b> " + HtmlUtils.htmlEscape(username) + "</p>"
          + "<table role=\"presentation\" cellspacing=\"0\" cellpadding=\"0\" style=\"margin:20px 0;\"><tr>"
          + "<td style=\"padding-right:12px;\">"
          + "<a href=\"" + acceptUrl + "\" style=\"background:#2e7d32;color:#ffffff;"
          + "padding:12px 28px;text-decoration:none;border-radius:6px;font-weight:bold;"
          + "display:inline-block;\">Accept</a></td>"
          + "<td><a href=\"" + rejectUrl + "\" style=\"background:#c62828;color:#ffffff;"
          + "padding:12px 28px;text-decoration:none;border-radius:6px;font-weight:bold;"
          + "display:inline-block;\">Reject</a></td>"
          + "</tr></table>"
          + "<p style=\"color:#666;font-size:12px;\">"
          + "No password is included in this email.<br>"
          + "Each button opens a confirmation page; the decision is saved only when you press the confirm button.<br>"
          + "Links expire in 30 minutes and can be used only once.</p>"
          + "<p>Saara Photography</p>"
          + "</div>";

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, false, "UTF-8");

            helper.setFrom(senderEmail);
            helper.setTo(ownerEmail);
            helper.setSubject("Saara Photography - Approval Required: " + requestType);
            helper.setText(html, true);   // true = HTML

            mailSender.send(message);

        } catch (Exception ex) {
            Throwable root = rootCause(ex);
            log.error("Approval email failed. Root cause: {}: {}",
                    root.getClass().getSimpleName(), root.getMessage(), ex);
            // The reason is shown on the page so it is easy to fix.
            // After the mail works, replace this with the plain message if you prefer.
            throw new IllegalStateException(
                    "Could not send approval email (" + root.getClass().getSimpleName()
                            + ": " + root.getMessage() + ")", ex);
        }
    }
}