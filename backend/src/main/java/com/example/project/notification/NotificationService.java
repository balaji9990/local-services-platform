package com.example.project.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    // Core send method
    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    // Send OTP email
    public void sendOtpEmail(String to, String otp, String purpose) {
        String subject = "Your OTP for " + purpose;
        String body = "Your OTP is: " + otp + "\n\n"
                + "This OTP is valid for 10 minutes.\n"
                + "Do not share this OTP with anyone.\n\n"
                + "If you did not request this, please ignore this email.";
        sendEmail(to, subject, body);
    }

    // Send welcome email after registration
    public void sendWelcomeEmail(String to, String name) {
        String subject = "Welcome to Local Services Platform";
        String body = "Hi " + name + ",\n\n"
                + "Welcome to Local Services Platform!\n"
                + "Your account has been created successfully.\n\n"
                + "You can now book local service providers near you.\n\n"
                + "Thank you for joining us!";
        sendEmail(to, subject, body);
    }

    // Notify provider of new booking
    public void sendBookingCreatedToProvider(String to, String providerName,
                                             String customerName, String title) {
        String subject = "New Booking Request";
        String body = "Hi " + providerName + ",\n\n"
                + "You have a new booking request from " + customerName + ".\n"
                + "Service: " + title + "\n\n"
                + "Please login to accept or reject this booking.\n\n"
                + "Local Services Platform";
        sendEmail(to, subject, body);
    }

    // Notify customer booking confirmed
    public void sendBookingConfirmedToCustomer(String to, String customerName,
                                               String providerName, String title) {
        String subject = "Booking Confirmed";
        String body = "Hi " + customerName + ",\n\n"
                + "Your booking has been confirmed by " + providerName + ".\n"
                + "Service: " + title + "\n\n"
                + "The provider will arrive at the scheduled time.\n\n"
                + "Local Services Platform";
        sendEmail(to, subject, body);
    }

    // Notify both parties booking completed
    public void sendBookingCompletedEmail(String to, String name, String title) {
        String subject = "Booking Completed";
        String body = "Hi " + name + ",\n\n"
                + "The booking for " + title + " has been marked as completed.\n\n"
                + "Please proceed with the payment.\n\n"
                + "Local Services Platform";
        sendEmail(to, subject, body);
    }

    // Notify provider account verified
    public void sendProviderVerifiedEmail(String to, String providerName) {
        String subject = "Account Verified";
        String body = "Hi " + providerName + ",\n\n"
                + "Congratulations! Your account has been verified.\n"
                + "You can now start receiving booking requests.\n\n"
                + "Local Services Platform";
        sendEmail(to, subject, body);
    }

    // Notify provider account rejected
    public void sendProviderRejectedEmail(String to, String providerName, String reason) {
        String subject = "Account Verification Failed";
        String body = "Hi " + providerName + ",\n\n"
                + "Unfortunately your account verification was rejected.\n"
                + "Reason: " + reason + "\n\n"
                + "Please update your documents and reapply.\n\n"
                + "Local Services Platform";
        sendEmail(to, subject, body);
    }

    // Notify user review received
    public void sendReviewReceivedEmail(String to, String name,
                                        String reviewerName, int rating) {
        String subject = "You received a new review";
        String body = "Hi " + name + ",\n\n"
                + reviewerName + " left you a " + rating + " star review.\n\n"
                + "Login to view the full review.\n\n"
                + "Local Services Platform";
        sendEmail(to, subject, body);
    }
}