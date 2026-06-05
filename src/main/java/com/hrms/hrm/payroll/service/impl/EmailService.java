package com.hrms.hrm.payroll.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendPayslip(String toEmail,
                            String employeeName,
                            InputStream payslipStream,
                            int month,
                            int year) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);

            String monthName = java.time.Month.of(month)
                    .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH);

            helper.setSubject("Your Payslip - " + monthName + " " + year);

            helper.setText(
                    "<p>Dear <b>" + employeeName + "</b>,</p>" +

                            "<p>Please find attached your <b>monthly payslip for " + month + "/" + year + "</b>.</p>" +

                            "<p><b>Attachment:</b> Payslip_" + month + "_" + year + ".pdf</p>" +

                            "<br>" +

                            "<p><b>Payslip Password:</b></p>" +
                            "<p>Your payslip is password protected.</p>" +

                            "<p>Password format:</p>" +
                            "<p><b>firstname (lowercase) + DateOfBirth (DDMMYYYY)</b></p>" +

                            "<p><b>Example:</b><br>" +
                            "Name: Rahul<br>" +
                            "DOB: 05-09-1998<br>" +
                            "Password: <b>rahul05091998</b></p>" +

                            "<br>" +

                            "<p>If you have any questions, please contact the HR department.</p>" +

                            "<br>" +

                            "<p>Best Regards,<br>" +
                            "<b>HR Team</b><br>" +
                            "Raynx Systems</p>" +

                            "<p style=\"margin-top:24px;\">" +
                            "<img src=\"cid:companyLogo\" alt=\"Raynx Systems\" style=\"width:140px;height:auto;\">" +
                            "</p>",

                    true
            );
            helper.addInline("companyLogo", new ClassPathResource("static/logo/company-logo.png"));

            byte[] pdfBytes = payslipStream.readAllBytes();


            helper.addAttachment(
                    employeeName + "_Payslip_" + monthName + "_" + year + ".pdf",
                    new ByteArrayResource(pdfBytes)
            );

            mailSender.send(message);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to send payslip email", e);
        }
    }
}
