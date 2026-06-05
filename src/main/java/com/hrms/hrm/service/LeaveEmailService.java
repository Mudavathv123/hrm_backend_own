package com.hrms.hrm.service;

import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.Leave;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LeaveEmailService {

    @Qualifier("hrMailSender")
    private final JavaMailSender mailSender;

    public void sendLeaveEmail(String toEmail, Leave leave, String actionBy, String status) {

        try {

            Employee emp = leave.getEmployee();

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Leave " + status + " | " + emp.getEmployeeId());

            String statusColor = switch (status) {
                case "APPROVED" -> "#28a745";
                case "REJECTED" -> "#dc3545";
                case "APPLIED" -> "#f39c12";
                default -> "#007bff";
            };

            String approveLink = "https://d26mxacz2d6zh9.cloudfront.net/api/leaves/approve/" + leave.getId();
            String rejectLink = "https://d26mxacz2d6zh9.cloudfront.net/api/leaves/reject/" + leave.getId();

            String greeting;

            if ("APPLIED".equalsIgnoreCase(status)) {
                greeting = "HR Team";
            } else {
                greeting = emp.getFirstName() + " " + emp.getLastName();
            }


            String messageText;

            switch (status) {
                case "APPLIED":
                    messageText = "A new leave request has been submitted.";
                    break;
                case "APPROVED":
                    messageText = "Your leave request has been approved.";
                    break;
                case "REJECTED":
                    messageText = "Your leave request has been rejected.";
                    break;
                default:
                    messageText = "Leave request update.";
            }

            String actionButtons = "";

            if ("APPLIED".equalsIgnoreCase(status)) {
                actionButtons = """
        <div style="text-align:center;margin-top:25px">

            <a href="%s"
               style="background:#28a745;color:white;
               padding:10px 18px;
               text-decoration:none;
               border-radius:6px;
               margin-right:10px;
               font-weight:bold">
               Approve
            </a>

            <a href="%s"
               style="background:#dc3545;color:white;
               padding:10px 18px;
               text-decoration:none;
               border-radius:6px;
               font-weight:bold">
               Reject
            </a>

        </div>
        """.formatted(approveLink, rejectLink);
            }

            String html = """
                    
                    <div style="background:#f4f6f9;padding:30px;font-family:Arial">

                        <div style="max-width:700px;margin:auto;background:white;
                        border-radius:10px;overflow:hidden;
                        box-shadow:0 4px 20px rgba(0,0,0,0.08)">

                            <!-- HEADER -->
                            <div style="background:#1f3c88;color:white;padding:25px;text-align:center">

                                <img src="cid:companyLogo"
                                     width="120"
                                     style="margin-bottom:10px"/>

                                <h2 style="margin:0">Raynx Systems HRMS</h2>

                                <p style="margin:5px 0 0 0;font-size:13px">
                                Leave Management Notification
                                </p>

                            </div>

                            <!-- BODY -->
                            <div style="padding:30px">

                                <p>Dear <b>%s</b>,</p>

                                <p>
                                    %s
                                    <span style="background:%s;color:white;padding:6px 12px;
                                    border-radius:6px;font-size:12px">
                                    <b>%s</b>
                                    </span>
                                    </p>

                                <h3 style="margin-top:25px;color:#333">
                                Employee Leave Details
                                </h3>

                                <table style="width:100%%;border-collapse:collapse;margin-top:10px">

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>Employee Name</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s %s</td>
                                    </tr>

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>Employee Code</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s</td>
                                    </tr>

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>Leave Type</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s</td>
                                    </tr>

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>Start Date</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s</td>
                                    </tr>

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>End Date</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s</td>
                                    </tr>

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>Total Days</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s</td>
                                    </tr>

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>Reason</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s</td>
                                    </tr>

                                    <tr>
                                        <td style="border:1px solid #eee;padding:10px"><b>Action Taken By</b></td>
                                        <td style="border:1px solid #eee;padding:10px">%s</td>
                                    </tr>

                                </table>

                                <br>

                                <!-- ACTION BUTTONS -->
                                %s

                                <p style="margin-top:20px;font-size:13px;color:#555">
                                You can also review this request in the HRMS portal.
                                </p>

                            </div>

                            <!-- FOOTER -->
                            <div style="background:#f1f3f6;padding:20px;text-align:center;font-size:12px;color:#777">

                                <img src="cid:companyLogo"
                                     width="120"
                                     style="margin-bottom:12px"/>

                                <br>

                                This is an automated email from
                                <b>Raynx Systems HRMS</b>.

                                <br><br>

                                © %s Raynx Systems Pvt Ltd. All rights reserved.

                            </div>

                        </div>

                    </div>
                    
                    """.formatted(
                    greeting,
                    messageText,
                    statusColor,
                    status,
                    emp.getFirstName(),
                    emp.getLastName(),
                    emp.getEmployeeId(),
                    leave.getLeaveType(),
                    leave.getStartDate(),
                    leave.getEndDate(),
                    leave.getDays(),
                    leave.getReason(),
                    actionBy,
                    actionButtons,
                    java.time.Year.now().getValue()
            );

            helper.setText(html, true);
            ClassPathResource logo = new ClassPathResource("static/logo/company-logo.png");
            helper.addInline("companyLogo", logo);

            mailSender.send(message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send leave email", e);
        }
    }
}
