package com.sentinel.service;

import com.sentinel.entity.ApiKey;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.from-address:no-reply@apikeysentinel.com}")
    private String fromAddress;

    @Value("${app.mail.from-name:API Key Sentinel}")
    private String fromName;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Dispatches an HTML expiration alert email.
     * 
     * @param recipientEmail destination email address
     * @param apiKey the key nearing expiration
     * @param daysRemaining calculated days remaining
     * @param milestoneLabel descriptive milestone (e.g. "30 Days Notice", "CRITICAL - 1 Day Notice")
     */
    public void sendExpirationReminderEmail(String recipientEmail, ApiKey apiKey, long daysRemaining, String milestoneLabel) {
        log.info("Preparing expiration reminder email to: {} for API key: '{}' (Provider: {}) - Milestone: {}",
                recipientEmail, apiKey.getApiName(), apiKey.getProviderName(), milestoneLabel);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(fromAddress, fromName);
            helper.setTo(recipientEmail);

            String subject;
            if (daysRemaining <= 0) {
                subject = String.format("🚨 [EXPIRED] API Key Expiration Alert: %s (%s)", apiKey.getApiName(), apiKey.getProviderName());
            } else if (daysRemaining <= 3) {
                subject = String.format("⚠️ [CRITICAL] API Key Expiring in %d Day(s): %s (%s)", daysRemaining, apiKey.getApiName(), apiKey.getProviderName());
            } else {
                subject = String.format("🔔 [REMINDER] API Key Expiring in %d Days: %s (%s)", daysRemaining, apiKey.getApiName(), apiKey.getProviderName());
            }

            helper.setSubject(subject);
            helper.setText(buildHtmlEmailContent(apiKey, daysRemaining, milestoneLabel), true);

            mailSender.send(message);
            log.info("Email alert successfully sent to: {} for key #{}", recipientEmail, apiKey.getId());
        } catch (Exception ex) {
            log.error("Failed to deliver email to {}: {}", recipientEmail, ex.getMessage());
            throw new RuntimeException("Email delivery failed: " + ex.getMessage(), ex);
        }
    }

    /**
     * Builds a modern, responsive HTML email template.
     */
    private String buildHtmlEmailContent(ApiKey apiKey, long daysRemaining, String milestoneLabel) {
        String badgeColor = "#10b981"; // green
        String statusText = daysRemaining + " Days Remaining";

        if (daysRemaining <= 0) {
            badgeColor = "#ef4444"; // red
            statusText = "EXPIRED TODAY";
        } else if (daysRemaining <= 3) {
            badgeColor = "#ef4444"; // red
            statusText = "CRITICAL: " + daysRemaining + " Day(s) Remaining";
        } else if (daysRemaining <= 7) {
            badgeColor = "#f59e0b"; // yellow
            statusText = "WARNING: " + daysRemaining + " Days Remaining";
        } else if (daysRemaining <= 30) {
            badgeColor = "#3b82f6"; // blue
            statusText = daysRemaining + " Days Remaining";
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <style>
                    body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #0b0f19; margin: 0; padding: 20px; color: #f8fafc; }
                    .card { background-color: #131b2e; border: 1px solid #334155; border-radius: 12px; max-width: 600px; margin: 0 auto; overflow: hidden; }
                    .header { background: linear-gradient(135deg, #1e293b 0%%, #0f172a 100%%); padding: 24px; text-align: center; border-bottom: 1px solid #334155; }
                    .header h1 { margin: 0; color: #3b82f6; font-size: 22px; }
                    .badge { display: inline-block; padding: 8px 16px; border-radius: 20px; font-weight: bold; font-size: 14px; color: #ffffff; background-color: %s; margin-top: 10px; }
                    .content { padding: 28px; }
                    .table { width: 100%%; border-collapse: collapse; margin-top: 16px; }
                    .table td { padding: 10px 12px; border-bottom: 1px solid #1e293b; color: #cbd5e1; font-size: 14px; }
                    .table td.label { font-weight: 600; color: #94a3b8; width: 40%%; }
                    .code { font-family: monospace; background: #1e293b; padding: 3px 8px; border-radius: 4px; color: #38bdf8; }
                    .footer { padding: 18px; text-align: center; font-size: 12px; color: #64748b; background-color: #0d1322; border-top: 1px solid #1e293b; }
                    .btn { display: inline-block; background-color: #3b82f6; color: #ffffff; text-decoration: none; padding: 12px 24px; border-radius: 6px; font-weight: 600; margin-top: 20px; }
                </style>
            </head>
            <body>
                <div class="card">
                    <div class="header">
                        <h1>🛡️ API Key Sentinel</h1>
                        <div class="badge">%s</div>
                    </div>
                    <div class="content">
                        <p style="margin-top: 0; font-size: 15px;">Hello Developer,</p>
                        <p style="font-size: 14px; line-height: 1.5; color: #94a3b8;">
                            This is an automated reminder regarding an API key in your Sentinel inventory that is approaching its expiration deadline.
                        </p>
                        
                        <table class="table">
                            <tr>
                                <td class="label">API Name</td>
                                <td style="font-weight: 600; color: #ffffff;">%s</td>
                            </tr>
                            <tr>
                                <td class="label">Provider</td>
                                <td>%s</td>
                            </tr>
                            <tr>
                                <td class="label">Masked Key</td>
                                <td><span class="code">%s</span></td>
                            </tr>
                            <tr>
                                <td class="label">Environment</td>
                                <td>%s</td>
                            </tr>
                            <tr>
                                <td class="label">Expiration Date</td>
                                <td style="font-weight: 600; color: #f87171;">%s</td>
                            </tr>
                            <tr>
                                <td class="label">Milestone Notice</td>
                                <td>%s</td>
                            </tr>
                        </table>

                        <div style="text-align: center;">
                            <a href="http://localhost:8080/keys.html" class="btn">View & Renew API Key</a>
                        </div>
                    </div>
                    <div class="footer">
                        Sent by API Key Sentinel • Smart Expiration & Notification Management<br>
                        Security Notice: API secret values are never transmitted in emails.
                    </div>
                </div>
            </body>
            </html>
            """.formatted(
                badgeColor,
                statusText,
                apiKey.getApiName(),
                apiKey.getProviderName(),
                apiKey.getMaskedKey(),
                apiKey.getEnvironment(),
                apiKey.getExpirationDate(),
                milestoneLabel
        );
    }
}

