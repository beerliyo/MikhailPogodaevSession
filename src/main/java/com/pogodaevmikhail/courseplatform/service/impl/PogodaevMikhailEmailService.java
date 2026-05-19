package com.pogodaevmikhail.courseplatform.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class PogodaevMikhailEmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendWelcomeEmail(String to, String username) {
        log.info("Sending welcome email to: {}", to);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@courseplatform.com");
            message.setTo(to);
            message.setSubject("Welcome to Course Platform!");
            message.setText("Hello " + username + "!\n\nWelcome to our online course platform. Start learning today!");
            mailSender.send(message);
            log.info("Welcome email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send welcome email to {}: {}", to, e.getMessage());
        }
    }

    @Async
    public void sendEnrollmentConfirmation(String to, String username, String courseTitle) {
        log.info("Sending enrollment confirmation to: {}", to);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@courseplatform.com");
            message.setTo(to);
            message.setSubject("Enrollment Confirmed: " + courseTitle);
            message.setText("Hello " + username + "!\n\nYou have successfully enrolled in: " + courseTitle + "\n\nHappy learning!");
            mailSender.send(message);
            log.info("Enrollment confirmation sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send enrollment email to {}: {}", to, e.getMessage());
        }
    }

    @Async
    public CompletableFuture<String> sendCoursePublishedNotification(String to, String courseTitle) {
        log.info("Sending course published notification to: {}", to);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@courseplatform.com");
            message.setTo(to);
            message.setSubject("Your course is now live: " + courseTitle);
            message.setText("Your course \"" + courseTitle + "\" has been published successfully!");
            mailSender.send(message);
            log.info("Course published notification sent to: {}", to);
            return CompletableFuture.completedFuture("Email sent");
        } catch (Exception e) {
            log.error("Failed to send course published notification to {}: {}", to, e.getMessage());
            return CompletableFuture.completedFuture("Email failed");
        }
    }
}
