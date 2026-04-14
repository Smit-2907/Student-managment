package com.sahaj.studentmanagement.studentmanagement.services;

public interface EmailService {
    void sendCredentials(String to, String password);
    void sendEmail(String to, String subject, String html);
    void sendEmailSync(String to, String subject, String html);
}
