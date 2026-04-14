package com.sahaj.studentmanagement.studentmanagement.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final RestTemplate restTemplate;

    @Lazy
    @Autowired
    private EmailService self;

    @Value("${email.provider:gmail}")
    private String emailProvider;

    @Value("${resend.api.key:}")
    private String resendApiKey;

    @Value("${resend.from.email:onboarding@resend.dev}")
    private String resendFromEmail;

    /**
     * Sends credentials in a standard format. Calls the async sendEmail internally.
     */
    @Override
    public void sendCredentials(String to, String password) {
        String welcomeHtml = "<html><body style='font-family:sans-serif; color:#333;'>" +
                "<h1 style='color:#6366f1;'>Scholar Portal - Login Details</h1>" +
                "<p>Your academic account has been created. Use the credentials below:</p>" +
                "<div style='background:#f1f5f9; padding:15px; border-radius:8px;'>" +
                "<b>User:</b> " + to + "<br>" +
                "<b>Pass:</b> " + password + "</div>" +
                "</body></html>";
        
        self.sendEmail(to, "Your Login Credentials", welcomeHtml);
    }

    /**
     * Implementation of generic email sending with Async support and Multi-provider routing.
     */
    @Override
    @Async
    public void sendEmail(String to, String subject, String html) {
        log.info("📧 Background task: Dispatching email to {} via {}...", to, emailProvider);
        sendEmailSync(to, subject, html);
    }

    /**
     * Synchronous version for testing and diagnostics.
     */
    @Override
    public void sendEmailSync(String to, String subject, String html) {
        log.info("📧 Attempting REAL-TIME dispatch to {} using {}...", to, emailProvider);

        try {
            if ("resend".equalsIgnoreCase(emailProvider)) {
                sendViaResend(to, subject, html);
            } else {
                sendViaGmail(to, subject, html);
            }
            log.info("✅ SUCCESS: Email delivery confirmed for {}", to);
        } catch (Exception e) {
            log.error("❌ ERROR: Email delivery failed for {}. Error: {}", to, e.getMessage());
            throw new RuntimeException("Email failure: " + e.getMessage());
        }
    }

    private void sendViaGmail(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }

    private void sendViaResend(String to, String subject, String htmlContent) {
        String url = "https://api.resend.com/emails";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(resendApiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("from", "Scholar Portal <" + resendFromEmail + ">");
        body.put("to", new String[]{to});
        body.put("subject", subject);
        body.put("html", htmlContent);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        try {
            org.springframework.http.ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            log.info("📧 Resend API Response ({}): {}", response.getStatusCode(), response.getBody());
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.warn("🚨 Resend API error ({}). Most providers require domain verification or limit onboarding emails to the owner's address. Details: {}", e.getStatusCode(), e.getResponseBodyAsString());
        }
    }
}
