package com.hrms.hrm.payroll.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.io.File;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendPayslip(String toEmail, String employeeName, String pdfPath) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Your Monthly Payslip");

            helper.setText(
                    "Dear " + employeeName + ",\n\n" +
                            "Your monthly payslip is attached to this email.\n\n" +

                            "🔐 Payslip Password Hint:\n" +
                            "Password = your firstname (lowercase) + Date of Birth (DDMMYYYY).\n\n" +

                            "Example:\n" +
                            "If your name is Rahul and DOB is 05-09-1998\n" +
                            "Password will be: rahul05091998\n\n" +

                            "If you face any issue opening the payslip, please contact HR.\n\n" +

                            "Regards,\n" +
                            "HR Team\n" +
                            "Raynx Systems"
            );

            FileSystemResource file = new FileSystemResource(new File(pdfPath));
            helper.addAttachment("Payslip.pdf", file);

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send payslip email", e);
        }
    }
}