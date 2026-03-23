package com.sahaj.studentmanagement.studentmanagement.services;



import com.sahaj.studentmanagement.studentmanagement.services.EmailService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender){
        this.mailSender = mailSender;
    }

    @Override
    public void sendCredentials(String to, String password){

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject("Your Login Credentials");
        message.setText("Your password is: " + password);

        mailSender.send(message);
    }
}
