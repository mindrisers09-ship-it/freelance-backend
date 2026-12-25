
package com.certed.trainerbackend.service;

import jakarta.mail.internet.MimeMessage;

import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    

    private static final String FROM_EMAIL = "certded37@gmail.com";
    private static final String COMPANY_NAME = "CertED Technologies";

    private static final String LOGO_PATH =
            "static/images/logo_certed.png";

    private static final String PRIMARY_COLOR = "#0B2D6B";

    // =====================================================
    // WEBSITE AND LOGIN URLS
    // Replace with your actual frontend URLs if different.
    // =====================================================

    private static final String WEBSITE_URL =
            "https://www.certedtechnologies.com";

    private static final String LOGIN_URL =
            "https://freelance.certedtechnologies.com/login";

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // =====================================================
    // COMMON PROFESSIONAL HTML EMAIL SENDER
    // =====================================================

    private void sendEmail(
            String email,
            String subject,
            String body
    ) {
        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    true,
                    "UTF-8"
            );

            helper.setFrom(FROM_EMAIL, COMPANY_NAME);
            helper.setTo(email);
            helper.setSubject(subject);

            ClassPathResource logo =
                    new ClassPathResource(LOGO_PATH);

            String logoHtml;

            if (logo.exists()) {
                logoHtml =
                        "<img src='cid:certedLogo' " +
                        "alt='CertED Technologies' " +
                        "style='width:180px;max-width:100%;height:auto;" +
                        "display:block;margin:0 auto 12px auto;'>";
            } else {
                logoHtml =
                        "<div style='font-size:25px;font-weight:bold;" +
                        "color:#ffffff;'>CertED Technologies</div>";
            }

            String html = buildEmailTemplate(logoHtml, body);

            helper.setText(html, true);

            // Embed logo inside the email, not as an attachment.
            if (logo.exists()) {
                helper.addInline("certedLogo", logo);
            }

            mailSender.send(message);

            System.out.println(
                    "EMAIL SENT SUCCESSFULLY TO: " + email
            );

        } catch (Exception e) {
            System.err.println(
                    "FAILED TO SEND EMAIL TO: " + email
            );

            e.printStackTrace();

            throw new IllegalStateException(
                    "Unable to send email to " + email, e
            );
        }
    }

    // =====================================================
    // PROFESSIONAL HTML EMAIL TEMPLATE
    // =====================================================

    private String buildEmailTemplate(
            String logoHtml,
            String body
    ) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<meta name='viewport' " +
                "content='width=device-width, initial-scale=1.0'>" +
                "</head>" +

                "<body style='margin:0;padding:0;" +
                "background-color:#f4f2f9;" +
                "font-family:Arial,Helvetica,sans-serif;" +
                "color:#333333;'>" +

                "<table role='presentation' width='100%' " +
                "cellpadding='0' cellspacing='0' border='0' " +
                "style='background-color:#f4f2f9;padding:30px 10px;'>" +

                "<tr><td align='center'>" +

                "<table role='presentation' width='600' " +
                "cellpadding='0' cellspacing='0' border='0' " +
                "style='width:100%;max-width:600px;" +
                "background-color:#ffffff;border-radius:12px;" +
                "overflow:hidden;border:1px solid #e7e1f0;'>" +

                // Header with logo
                "<tr><td align='center' " +
                "style='background-color:" + PRIMARY_COLOR + ";" +
                "padding:30px 20px;color:#ffffff;'>" +

                logoHtml +

                "<div style='font-size:13px;letter-spacing:1px;" +
                "color:#eee5ff;'>TRAINER &amp; PARTNER PORTAL</div>" +

                "</td></tr>" +

                // Main content
                "<tr><td style='padding:32px 28px;" +
                "font-size:15px;line-height:1.8;color:#333333;'>" +

                body +

                "</td></tr>" +

                // Footer
                "<tr><td align='center' " +
                "style='background-color:#faf8fd;" +
                "padding:22px 20px;border-top:1px solid #eee8f6;'>" +

                "<div style='font-size:14px;font-weight:bold;" +
                "color:" + PRIMARY_COLOR + ";'>" +
                COMPANY_NAME + "</div>" +

                "<div style='font-size:12px;line-height:1.8;" +
                "color:#777777;margin-top:8px;'>" +
                "Empowering Skills. Enabling Careers." +
                "<br>This is an automated email. " +
                "Please do not reply directly to this message." +
                "</div>" +

                "<div style='font-size:12px;margin-top:10px;'>" +
                "<a href='" + WEBSITE_URL + "' " +
                "target='_blank' " +
                "style='color:" + PRIMARY_COLOR + ";" +
                "text-decoration:underline;'>" +
                "Visit Our Website" +
                "</a></div>" +

                "<div style='font-size:11px;color:#999999;" +
                "margin-top:12px;'>" +
                "&copy; CertED Technologies. All rights reserved." +
                "</div>" +

                "</td></tr>" +
                "</table>" +
                "</td></tr>" +
                "</table>" +
                "</body></html>";
    }

    // =====================================================
    // HTML ESCAPE HELPER
    // =====================================================

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // =====================================================
    // GREETING
    // =====================================================

    private String greeting(String name) {
        return "<p style='margin-top:0;'>Hello " +
                escapeHtml(name) + ",</p>";
    }

    // =====================================================
    // STATUS BOX
    // =====================================================

    private String statusBox(String title, String status) {
        return "<table role='presentation' width='100%' " +
                "cellpadding='0' cellspacing='0' " +
                "style='margin:22px 0;background:#f4efff;" +
                "border-left:4px solid " + PRIMARY_COLOR + ";'>" +

                "<tr><td style='padding:16px;'>" +

                "<div style='font-size:12px;color:#666666;'>" +
                escapeHtml(title) + "</div>" +

                "<div style='font-size:16px;font-weight:bold;" +
                "color:" + PRIMARY_COLOR + ";margin-top:5px;'>" +
                escapeHtml(status) +

                "</div></td></tr></table>";
    }

    // =====================================================
    // LOGIN AND WEBSITE TEXT LINKS - NO BUTTONS
    // =====================================================

    private String actionLinks() {

        return "<div style='margin:24px 0;line-height:2;'>" +

                "<p style='margin:0 0 8px;'>" +
                "<strong>Login:</strong> " +

                "<a href='" + LOGIN_URL + "' " +
                "target='_blank' " +
                "style='color:" + PRIMARY_COLOR + ";" +
                "text-decoration:underline;'>" +

                "Click here to login" +

                "</a></p>" +

                "<p style='margin:0;'>" +
                "<strong>Website:</strong> " +

                "<a href='" + WEBSITE_URL + "' " +
                "target='_blank' " +
                "style='color:" + PRIMARY_COLOR + ";" +
                "text-decoration:underline;'>" +

                "Visit CertED Technologies" +

                "</a></p>" +

                "</div>";
    }

    // =====================================================
    // CREDENTIAL BOX
    // =====================================================

    private String credentialBox(
            String email,
            String password,
            String role
    ) {
        return "<table role='presentation' width='100%' " +
                "cellpadding='0' cellspacing='0' " +
                "style='margin:22px 0;border:1px solid #e5def0;" +
                "border-radius:8px;'>" +

                "<tr><td style='padding:12px 16px;" +
                "background:#f7f3fc;font-weight:bold;" +
                "color:" + PRIMARY_COLOR + ";'>" +
                "Your Login Details</td></tr>" +

                "<tr><td style='padding:16px;'>" +

                "<p style='margin:0 0 12px;'>" +
                "<strong>Login Email:</strong><br>" +
                escapeHtml(email) + "</p>" +

                "<p style='margin:0 0 12px;'>" +
                "<strong>Temporary Password:</strong><br>" +
                escapeHtml(password) + "</p>" +

                "<p style='margin:0;'>" +
                "<strong>Role:</strong><br>" +
                escapeHtml(role) + "</p>" +

                "</td></tr></table>";
    }

    // =====================================================
    // PENDING APPROVAL EMAIL BODY
    // =====================================================

    private String pendingApprovalBody(
            String name,
            String accountType
    ) {
        return greeting(name) +

                "<p>Thank you for registering with " +
                "<strong>CertED Technologies</strong>.</p>" +

                "<p>We are pleased to confirm that your " +
                escapeHtml(accountType) +
                " registration has been submitted successfully.</p>" +

                statusBox("ACCOUNT STATUS", "PENDING APPROVAL") +

                "<p>Our administration team will review your " +
                "registration details. Once your account is approved, " +
                "you will receive a confirmation email with your " +
                "login instructions.</p>" +

                "<p>Please wait for approval before attempting to login.</p>" +

                actionLinks() +

                "<p>Thank you for choosing CertED Technologies. " +
                "We look forward to working with you.</p>" +

                "<p style='margin-bottom:0;'>Best regards,<br>" +
                "<strong>Team CertED Technologies</strong></p>";
    }

    // =====================================================
    // APPROVED ACCOUNT CREDENTIALS EMAIL BODY
    // =====================================================

    private String changePasswordButton() {
    String changePasswordUrl =
            "https://freelance.certedtechnologies.com/forgot-password";

    return "<div style='margin:24px 0;text-align:center;'>" +
            "<a href='" + changePasswordUrl + "' " +
            "target='_blank' " +
            "style='display:inline-block;" +
            "background-color:" + PRIMARY_COLOR + ";" +
            "color:#ffffff;text-decoration:none;" +
            "padding:13px 25px;border-radius:6px;" +
            "font-weight:bold;'>" +
            "Change Password" +
            "</a></div>";
}

    private String credentialsBody(
        String name,
        String email,
        String password,
        String role
) {
    return greeting(name) +

            "<p>Congratulations! Your account with " +
            "<strong>CertED Technologies</strong> " +
            "has been successfully approved and is ready to use.</p>" +

            statusBox("ACCOUNT STATUS", "APPROVED") +

            credentialBox(email, password, role) +

            "<p>You can now sign in to the relevant CertED portal " +
            "using the login details above.</p>" +

            actionLinks() +

            changePasswordButton() +

            "<p><strong>Security notice:</strong> Please change " +
            "your temporary password after your first login. " +
            "Never share your password with anyone.</p>" +

            "<p>If you experience any login issues, please contact " +
            "the CertED support team.</p>" +

            "<p style='margin-bottom:0;'>Best regards,<br>" +
            "<strong>Team CertED Technologies</strong></p>";
}
    // =====================================================
    // TRAINER REGISTRATION - PENDING APPROVAL
    // =====================================================

    public void sendTrainerPendingApprovalEmail(
            String email,
            String name
    ) {
        String subject =
                "CertED Technologies | Trainer Registration Received";

        sendEmail(
                email,
                subject,
                pendingApprovalBody(name, "Trainer")
        );
    }

    // =====================================================
    // PARTNER REGISTRATION - PENDING APPROVAL
    // =====================================================

    public void sendPartnerPendingApprovalEmail(
            String email,
            String name
    ) {
        String subject =
                "CertED Technologies | Partner Registration Received";

        sendEmail(
                email,
                subject,
                pendingApprovalBody(name, "Partner")
        );
    }

    // =====================================================
    // EMPLOYEE REGISTRATION - CREDENTIAL EMAIL
    // =====================================================

    public void sendEmployeeCredentials(
            String email,
            String name,
            String password
    ) {
        String subject =
                "CertED Technologies | Employee Account Details";

        sendEmail(
                email,
                subject,
                credentialsBody(
                        name,
                        email,
                        password,
                        "EMPLOYEE"
                )
        );
    }

    // =====================================================
    // PARTNER - CREDENTIAL EMAIL AFTER ADMIN APPROVAL
    // =====================================================

    public void sendPartnerCredentials(
            String email,
            String name,
            String password
    ) {
        String subject =
                "CertED Technologies | Partner Account Approved";

        sendEmail(
                email,
                subject,
                credentialsBody(
                        name,
                        email,
                        password,
                        "PARTNER"
                )
        );
    }

    // =====================================================
    // TRAINER - CREDENTIAL EMAIL AFTER ADMIN APPROVAL
    // =====================================================

    public void sendTrainerCredentials(
            String email,
            String name,
            String password
    ) {
        String subject =
                "CertED Technologies | Trainer Account Approved";

        sendEmail(
                email,
                subject,
                credentialsBody(
                        name,
                        email,
                        password,
                        "TRAINER"
                )
        );
    }

    // =====================================================
// FORGOT PASSWORD EMAIL
// =====================================================

public void sendPasswordResetEmail(
        String email,
        String name,
        String resetLink
) {

    String subject =
            "CertED Technologies | Password Reset Request";

    String safeResetLink = escapeHtml(resetLink);

    String body = greeting(name) +

            "<p>We received a request to reset the password " +
            "associated with your CertED Technologies account.</p>" +

            "<p>To create a new password, open the link below:</p>" +

            "<div style='margin:25px 0;'>" +

            "<a href='" + safeResetLink + "' " +
            "target='_blank' " +
            "style='display:inline-block;" +
            "background-color:" + PRIMARY_COLOR + ";" +
            "color:#ffffff;text-decoration:none;" +
            "padding:13px 25px;border-radius:6px;" +
            "font-weight:bold;'>" +

            "Reset My Password" +

            "</a></div>" +

            "<p style='font-size:13px;color:#666666;'>" +
            "If the button does not work, copy and paste this link " +
            "into your browser:</p>" +

            "<p style='word-break:break-all;'>" +
            "<a href='" + safeResetLink + "' " +
            "style='color:" + PRIMARY_COLOR + ";'>" +
            safeResetLink +
            "</a></p>" +

            statusBox("LINK VALIDITY", "15 MINUTES") +

            "<p><strong>Security information:</strong></p>" +

            "<ul>" +
            "<li>This password-reset link can only be used once.</li>" +
            "<li>It expires after 15 minutes.</li>" +
            "<li>If you did not request this reset, " +
            "you can safely ignore this email.</li>" +
            "</ul>" +

            "<p style='margin-bottom:0;'>Best regards,<br>" +
            "<strong>Team CertED Technologies</strong></p>";

        sendEmail(email, subject, body);
}

// =====================================================
// APPLICATION STATUS UPDATE EMAIL
// =====================================================

private String formatApplicationStatus(String status) {

    if (status == null || status.trim().isEmpty()) {
        return "";
    }

    String formatted = status
            .replace("_", " ")
            .toLowerCase();

    StringBuilder result = new StringBuilder();

    boolean capitalizeNext = true;

    for (char ch : formatted.toCharArray()) {

        if (Character.isWhitespace(ch)) {
            result.append(ch);
            capitalizeNext = true;
        } else {
            if (capitalizeNext) {
                result.append(Character.toUpperCase(ch));
                capitalizeNext = false;
            } else {
                result.append(ch);
            }
        }
    }

    return result.toString();
}
public void sendApplicationStatusEmail(
        String email,
        String name,
        String jobTitle,
        String status,
        String remarks
) {
    String subject =
            "CertED Technologies | Application Status Update";

    String body = greeting(name) +
            "<p>Your application status has been updated.</p>" +
          statusBox(
        "APPLICATION STATUS",
        formatApplicationStatus(status)
) +
            "<p><strong>Job Title:</strong> " +
            escapeHtml(jobTitle) + "</p>" +
            (remarks != null && !remarks.trim().isEmpty()
                    ? "<p><strong>Remarks:</strong> " +
                      escapeHtml(remarks) + "</p>"
                    : "") +
            "<p>You can login to your CertED account to view " +
            "your application details.</p>" +
            actionLinks() +
            "<p>Best regards,<br><strong>Team CertED Technologies</strong></p>";

    sendEmail(email, subject, body);
}

// =====================================================
// INTERVIEW INVITATION / RESCHEDULE EMAIL
// =====================================================

public void sendInterviewInvitationEmail(
        String email,
        String name,
        String jobTitle,
        String companyName,
        String interviewDate,
        String interviewTime,
        String mode,
        String meetingLink,
        String interviewLocation,
        String message,
        boolean isRescheduled
) {
    String subject = isRescheduled
            ? "CertED Technologies | Interview Rescheduled"
            : "CertED Technologies | Interview Invitation";

    String destinationDetails;

   if ("ONLINE".equalsIgnoreCase(mode)) {

    if (meetingLink != null && !meetingLink.trim().isEmpty()) {

        destinationDetails =
                "<p><strong>Meeting Link:</strong><br>" +
                "<a href='" + escapeHtml(meetingLink) + "'>" +
                escapeHtml(meetingLink) + "</a></p>";

    } else {

        destinationDetails =
                "<p><strong>Meeting Link:</strong><br>" +
                "The meeting link will be shared separately.</p>";
    }

}else {
        destinationDetails =
                "<p><strong>Interview Venue:</strong><br>" +
                escapeHtml(interviewLocation) + "</p>";
    }

    String body = greeting(name) +
            "<p>" +
            (isRescheduled
                    ? "Your interview schedule has been updated."
                    : "You have received an interview invitation.") +
            "</p>" +
            statusBox(
                    "INTERVIEW STATUS",
                    isRescheduled ? "RESCHEDULED" : "SCHEDULED"
            ) +
            "<p><strong>Company:</strong> " +
            escapeHtml(companyName) + "</p>" +
            "<p><strong>Job Title:</strong> " +
            escapeHtml(jobTitle) + "</p>" +
            "<p><strong>Interview Date:</strong> " +
            escapeHtml(interviewDate) + "</p>" +
            "<p><strong>Interview Time:</strong> " +
            escapeHtml(interviewTime) + "</p>" +
            "<p><strong>Interview Mode:</strong> " +
            escapeHtml(mode) + "</p>" +
            destinationDetails +
            (message != null && !message.trim().isEmpty()
                    ? "<p><strong>Message from the partner:</strong><br>" +
                      escapeHtml(message) + "</p>"
                    : "") +
            "<p>Please be available at the scheduled time.</p>" +
            actionLinks() +
            "<p>Best regards,<br><strong>Team CertED Technologies</strong></p>";

    sendEmail(email, subject, body);
}


// =====================================================
// TRAINER STATUS UPDATE EMAIL
// =====================================================

// =====================================================
// TRAINER STATUS UPDATE EMAIL
// =====================================================

public void sendTrainerStatusUpdateEmail(
        String email,
        String name,
        String status,
        String reason
) {
    String subject =
            "CertED Technologies | Trainer Account Status Update";

    String body = greeting(name) +

            "<p>Your trainer account status has been updated " +
            "by the CertED administration team.</p>" +

            statusBox("CURRENT ACCOUNT STATUS", status) +

            (reason != null && !reason.trim().isEmpty()
                    ? "<p><strong>Reason:</strong><br>" +
                      escapeHtml(reason) + "</p>"
                    : "") +

            "<p>If you have questions regarding this status, " +
            "please contact the CertED administration team.</p>" +

            actionLinks() +

            "<p style='margin-bottom:0;'>Best regards,<br>" +
            "<strong>Team CertED Technologies</strong></p>";

    sendEmail(email, subject, body);
}

// =====================================================
// PARTNER STATUS UPDATE EMAIL
// =====================================================

public void sendPartnerStatusUpdateEmail(
        String email,
        String name,
        String status,
        String reason
) {
    String subject =
            "CertED Technologies | Partner Account Status Update";

    String body = greeting(name) +

            "<p>Your partner account status has been updated " +
            "by the CertED administration team.</p>" +

            statusBox("CURRENT ACCOUNT STATUS", status) +

            (reason != null && !reason.trim().isEmpty()
                    ? "<p><strong>Reason:</strong><br>" +
                      escapeHtml(reason) + "</p>"
                    : "") +

            "<p>If you have questions regarding this status, " +
            "please contact the CertED administration team.</p>" +

            actionLinks() +

            "<p style='margin-bottom:0;'>Best regards,<br>" +
            "<strong>Team CertED Technologies</strong></p>";

    sendEmail(email, subject, body);
}

}

