package com.example.demo.service;

import com.example.demo.entity.Article;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendDailyDigest(String toEmail, List<Article> articles) {
        if (articles.isEmpty()) {
            System.out.println("No new articles found today. Skipping email digest.");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject("🚀 Your Daily Tech Digest");
            helper.setFrom("digest@techdigest.local");

            // Build a clean, styled HTML body
            StringBuilder htmlContent = new StringBuilder();
            htmlContent.append("<h2 style='color:#2c3e50;'>Good Morning! Here is your Tech Update:</h2>");
            htmlContent.append("<table border='0' cellpadding='10' cellspacing='0' style='width:100%; border-collapse:collapse;'>");

            for (Article article : articles) {
                htmlContent.append("<tr style='border-bottom: 1px solid #ddd;'>");
                htmlContent.append("<td>");
                htmlContent.append("<h3 style='margin:0 0 5px 0;'><a href='").append(article.getUrl()).append("' style='color:#3498db; text-decoration:none;'>").append(article.getTitle()).append("</a></h3>");
                htmlContent.append("<p style='margin:0; color:#7f8c8d; font-size:14px;'>").append(article.getDescription() != null ? article.getDescription() : "No description available.").append("</p>");
                htmlContent.append("<span style='font-size:12px; color:#bdc3c7;'>Source: ").append(article.getSource()).append(" | Views: ").append(article.getViewsCount() != null ? article.getViewsCount() : 0).append("</span>");
                htmlContent.append("</td>");
                htmlContent.append("</tr>");
            }
            htmlContent.append("</table>");

            helper.setText(htmlContent.toString(), true); // 'true' targets HTML content parsing
            mailSender.send(message);
            System.out.println("📬 Digest email successfully sent to " + toEmail);

        } catch (Exception e) {
            System.err.println("Failed to send digest email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}