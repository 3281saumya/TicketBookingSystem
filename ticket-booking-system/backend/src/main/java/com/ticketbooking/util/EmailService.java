package com.ticketbooking.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import jakarta.mail.internet.MimeMessage;

@Component
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendBookingConfirmation(String toEmail, String bookingReference, String eventTitle, 
                                       String seatNumbers, String qrCodeBase64) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Booking Confirmation - Ticket Booking System");

            String htmlContent = "<html><body>" +
                    "<h2>Booking Confirmation</h2>" +
                    "<p>Your booking has been confirmed successfully!</p>" +
                    "<p><strong>Booking Reference:</strong> " + bookingReference + "</p>" +
                    "<p><strong>Event:</strong> " + eventTitle + "</p>" +
                    "<p><strong>Seats:</strong> " + seatNumbers + "</p>" +
                    "<p>Your QR code is attached below:</p>" +
                    "<img src='data:image/png;base64," + qrCodeBase64 + "' alt='QR Code'/>" +
                    "<p>Please present this QR code at the venue on the day of the event.</p>" +
                    "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send booking confirmation email", e);
        }
    }

    public void sendWaitlistOffer(String toEmail, String eventTitle, String categoryName, 
                                  String bookingLink, String expiryTime) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Seat Available - Booking Offer");

            String htmlContent = "<html><body>" +
                    "<h2>Seat Available!</h2>" +
                    "<p>A seat has become available for the event you were interested in!</p>" +
                    "<p><strong>Event:</strong> " + eventTitle + "</p>" +
                    "<p><strong>Category:</strong> " + categoryName + "</p>" +
                    "<p>Click the link below to complete your booking (valid until " + expiryTime + "):</p>" +
                    "<a href='" + bookingLink + "'>Complete Booking</a>" +
                    "</body></html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send waitlist offer email", e);
        }
    }

    public void sendCancellationConfirmation(String toEmail, String bookingReference) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Booking Cancelled - Ticket Booking System");
            message.setText("Your booking with reference " + bookingReference + " has been cancelled successfully.");
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send cancellation email", e);
        }
    }
}
