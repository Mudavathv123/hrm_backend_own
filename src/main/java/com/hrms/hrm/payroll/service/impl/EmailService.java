package com.hrms.hrm.payroll.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendPayslip(String toEmail, String employeeName, String payslipUrl) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, false);

            helper.setTo(toEmail);
            helper.setSubject("Your Monthly Payslip");

            helper.setText(
                    "<p>Dear <b>" + employeeName + "</b>,</p>" +

                            "<p>Your monthly payslip is ready.</p>" +

                            "<p>📄 <b>Download Payslip:</b></p>" +
                            "<p><a href='" + payslipUrl + "' target='_blank'>Click here to download your payslip</a></p>" +

                            "<br>" +

                            "<p>🔐 <b>Payslip Password Hint:</b></p>" +
                            "<p>Password = your firstname (lowercase) + Date of Birth (DDMMYYYY).</p>" +

                            "<p><b>Example:</b><br>" +
                            "If your name is Rahul and DOB is 05-09-1998<br>" +
                            "Password will be: <b>rahul05091998</b></p>" +

                            "<br>" +

                            "<p>If you face any issue opening the payslip, please contact HR.</p>" +

                            "<br>" +

                            "<p>Regards,<br>" +
                            "<b>HR Team</b><br>" +
                            "Raynx Systems</p>",

                    true // Enables HTML email
            );

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send payslip email", e);
        }
    }
}