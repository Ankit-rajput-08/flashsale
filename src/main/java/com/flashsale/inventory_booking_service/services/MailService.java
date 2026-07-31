package com.flashsale.inventory_booking_service.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;


    public boolean signUpMail(String toEmail, String userName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Welcome to FlashSale App! 🎉");
            helper.setText("""
                    <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto;">
                        <h2 style="color: #c9a84c;">Welcome to FlashSale App!</h2>
                        <p>Hello <b>%s</b>,</p>
                        <p>Thank you for registering with <b>FlashSale App</b>.</p>
                        <p>Your account has been successfully created. You can now log in and start transacting.</p>
                        <br>
                        <p>Happy shopping! ✨</p>
                        <p style="color: #888;">– The FlashSale
                         
                         Team</p>
                    </div>
                    """.formatted(userName), true);
            mailSender.send(message);
            log.info("Signup email sent to: {}", toEmail);
            return true;
        } catch (MessagingException e) {
            log.error("Signup email failed for {}: {}", toEmail, e.getMessage());
            return false;
        }
    }


    public boolean loginAlertMail(String toEmail, String userName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("New Login Detected – FlashSale App ");
            helper.setText("""
                    <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto;">
                        <h2 style="color: #c9a84c;">New Login Detected</h2>
                        <p>Hello <b>%s</b>,</p>
                        <p>A new login was detected on your <b>FlashSale App</b> account.</p>
                        <table style="border-collapse: collapse; width: 100%%; margin: 16px 0;">
                            <tr>
                                <td style="padding: 8px; background: #f4f4f4; font-weight: bold;">Time</td>
                                <td style="padding: 8px; background: #f9f9f9;">%s</td>
                            </tr>
                        </table>
                        <p style="color: #e53935;">
                            <b>If this was not you</b>, please change your password immediately
                            and contact our support team.
                        </p>
                        <br>
                        <p style="color: #888;">– The FlashSale Security Team</p>
                    </div>
                    """.formatted(userName, java.time.LocalDateTime.now()), true);
            mailSender.send(message);
            log.info("Login alert email sent to: {}", toEmail);
            return true;
        } catch (MessagingException e) {
            log.error("Login alert email failed for {}: {}", toEmail, e.getMessage());
            return false;
        }
    }

    public boolean sendOrderConfirmation(String toEmail, String orderId, UUID id, int quantity, BigDecimal totalAmount) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Order Confirmed! – FlashSale App 🛍️");
            helper.setText("""
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto;">
                    <h2 style="color: #2e7d32;">Order Confirmation</h2>
                    <p>Thank you for your purchase!</p>
                    <table style="border-collapse: collapse; width: 100%%; margin: 16px 0;">
                        <tr>
                            <td style="padding: 8px; background: #f4f4f4; font-weight: bold;">Order ID</td>
                            <td style="padding: 8px; background: #f9f9f9;">%s</td>
                        </tr>
                        <tr>
                            <td style="padding: 8px; background: #f4f4f4; font-weight: bold;">Item</td>
                            <td style="padding: 8px; background: #f9f9f9;">%s (x%d)</td>
                        </tr>
                        <tr>
                            <td style="padding: 8px; background: #f4f4f4; font-weight: bold;">Total Paid</td>
                            <td style="padding: 8px; background: #f9f9f9;">$%s</td>
                        </tr>
                    </table>
                    <p style="color: #888;">– The FlashSale Team</p>
                </div>
                """.formatted(orderId, id, quantity, totalAmount.toString()), true);
            mailSender.send(message);
            log.info("Order confirmation email sent to: {}", toEmail);
            return true;
        } catch (MessagingException e) {
            log.error("Order confirmation email failed for {}: {}", toEmail, e.getMessage());
            return false;
        }
    }
}