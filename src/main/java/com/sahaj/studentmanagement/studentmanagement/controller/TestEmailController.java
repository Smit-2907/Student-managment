package com.sahaj.studentmanagement.studentmanagement.controller;

import com.sahaj.studentmanagement.studentmanagement.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-email")
@RequiredArgsConstructor
public class TestEmailController {

    private final EmailService emailService;

    /**
     * Endpoint to test email functionality asynchronously.
     * Use: /api/test-email/send?to=your_email@gmail.com
     */
    @GetMapping("/send")
    public String sendTestEmail(@RequestParam String to) {
        emailService.sendEmailSync(to, "Scholar Portal - SYNC DIAGNOSTIC", "<h1>🚀 Testing REAL-TIME delivery...</h1><p>If you see this in your inbox, it was sent synchronously.</p>");
        return "✅ SUCCESS: Real-time email task completed for " + to + ". Check your inbox.";
    }
}
