package com.hrms.hrm.payroll.config;

import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.model.User;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.UserRepository;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.service.FileStorageService;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Component
public class ExperienceLetterPdfGenerator extends AbstractDocumentPdfGenerator {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public ExperienceLetterPdfGenerator(FileStorageService fileStorageService, AuditLogService auditLogService,
                                        EmployeeRepository employeeRepository, UserRepository userRepository) {
        super(fileStorageService, auditLogService);
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    public String generateExperienceLetter(UUID employeeId) throws Exception {

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (emp.getResignationDate() == null) {
            throw new IllegalStateException("Employee has not resigned");
        }

        String fileName = "experience_" + emp.getEmployeeId() + ".pdf";
        Path path = Paths.get("uploads/experience", fileName);
        Files.createDirectories(path.getParent());

        // Password Protection
        String dob = emp.getDateOfBirth() != null
                ? emp.getDateOfBirth().format(DateTimeFormatter.ofPattern("ddMMyyyy"))
                : "00000000";

        String employeePassword = emp.getFirstName().toLowerCase() + dob;
        String adminPassword = "admin@123";

        WriterProperties props = new WriterProperties()
                .setStandardEncryption(
                        employeePassword.getBytes(),
                        adminPassword.getBytes(),
                        EncryptionConstants.ALLOW_PRINTING,
                        EncryptionConstants.ENCRYPTION_AES_256
                );

        PdfWriter writer = new PdfWriter(path.toString(), props);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        document.setMargins(40, 40, 40, 40);

        // WATERMARK
        ImageData watermark = ImageDataFactory.create(
                getClass().getClassLoader().getResource("static/logo/company-logo.png"));
        pdf.addEventHandler(PdfDocumentEvent.START_PAGE, new WatermarkHandler(watermark));

        // HEADER (LOGO + COMPANY)
        URL url = getClass().getClassLoader().getResource("static/logo/company-logo.png");
        if (url == null) {
            throw new RuntimeException("Logo not found in resources");
        }

        Image logo = new Image(ImageDataFactory.create(url));
        addHeader(document, logo);

        String refNo = "REF: RAYNX/HR/" + java.time.Year.now().getValue() + "/" + emp.getEmployeeId().toString().substring(0, emp.getEmployeeId().toString().length()).toUpperCase();

        document.add(new Paragraph(refNo)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.RIGHT));

        // TITLE
        document.add(new Paragraph("EXPERIENCE LETTER")
                .setBold()
                .setFontSize(16)
                .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph("\n"));

        // BODY
        addExperienceContent(document, emp);

        document.add(new Paragraph("\n"));

        // QR CODE AREA
        Table footerTable = new Table(new float[]{70, 30});
        footerTable.setWidth(UnitValue.createPercentValue(100));
        
        footerTable.addCell(new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)); // Empty left
        
        Cell qrCell = new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
        Image qrImage = generateQrCode(emp);
        qrImage.setWidth(100);
        qrCell.add(qrImage);
        qrCell.add(new Paragraph("Scan to verify").setFontSize(8).setTextAlignment(TextAlignment.LEFT));
        footerTable.addCell(qrCell);

//        addDigitalSignature(document);
        
        document.add(footerTable);


        // Space for digital signature (placed at absolute coordinates in signAndUploadPdf)
        document.add(new Paragraph("\n\n\n\n"));

        document.close();

        return signAndUploadPdf(path.toString(), "Experience Letter", emp);
    }

    private void addExperienceContent(Document document, Employee emp) {
        String salutation = salutation(emp);
        String employeeName = employeeName(emp);
        String positionTitle = positionTitle(emp);
        String lastWorkingDay = format(emp.getResignationDate());
        String serviceDuration = serviceDuration(emp);

//        document.add(new Paragraph("Date: " + format(java.time.LocalDate.now()))
//                .setTextAlignment(TextAlignment.RIGHT));
//        document.add(new Paragraph("\n"));

        // TO SECTION
        document.add(new Paragraph("To,"));
        document.add(new Paragraph(salutation + " " + employeeName));
        document.add(new Paragraph("Employee ID: " + emp.getEmployeeId()));

        document.add(new Paragraph("\n"));

        // SUBJECT
        document.add(new Paragraph("Subject: Experience Letter").setBold());

        document.add(new Paragraph("\n"));

        // GREETING
        document.add(new Paragraph("Dear " + salutation + " " + employeeName + ","));

        document.add(new Paragraph("\n"));

        // MAIN CONTENT
        document.add(new Paragraph(
                "This is to certify that " + salutation + " " + employeeName
                        + " was employed with Raynx Systems Private Limited as "
                        + article(positionTitle) + " " + positionTitle + " from "
                        + format(emp.getJoiningDate()) + " to " + lastWorkingDay
                        + ", completing a service tenure of " + serviceDuration + "."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph(
                "During the tenure, " + employeeName
                        + " performed the assigned responsibilities with professionalism, discipline, and commitment. "
                        + "The employee worked collaboratively with internal teams and contributed to the organization's objectives."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph(
                "The employee's conduct and performance during the period of employment were found to be satisfactory."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        // SERVICE DETAILS TABLE
        document.add(new Paragraph("Service Details").setBold());

        Table table = new Table(new float[]{50, 50});
        table.setWidth(UnitValue.createPercentValue(100));
        table.setKeepTogether(true);

        table.addCell(headerCell("Particulars"));
        table.addCell(headerCell("Details"));

        table.addCell(borderedCell("Employee Name"));
        table.addCell(borderedCell(employeeName));

        table.addCell(borderedCell("Employee ID"));
        table.addCell(borderedCell(emp.getEmployeeId().toString()));

        table.addCell(borderedCell("Designation"));
        table.addCell(borderedCell(positionTitle));

        table.addCell(borderedCell("Date of Joining"));
        table.addCell(borderedCell(format(emp.getJoiningDate())));

        table.addCell(borderedCell("Last Working Day"));
        table.addCell(borderedCell(lastWorkingDay));

        table.addCell(borderedCell("Service Duration"));
        table.addCell(borderedCell(serviceDuration));

        document.add(table);

        document.add(new Paragraph("\n"));

        // CLOSING
        document.add(new Paragraph(
                "We appreciate the contributions made to the organization and wish " + employeeName
                        + " every success in future endeavors."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n\n")); // Space for sign
        document.add(new Paragraph("Authorised Signatory").setBold().setFontSize(10)).setTextAlignment(TextAlignment.RIGHT);
    }

    private String employeeName(Employee emp) {
        return ((emp.getFirstName() == null ? "" : emp.getFirstName()) + " "
                + (emp.getLastName() == null ? "" : emp.getLastName())).trim();
    }

    private String salutation(Employee emp) {
        if (emp.getGender() == null) {
            return "Mr./Ms.";
        }
        String gender = emp.getGender().trim().toLowerCase(Locale.ROOT);
        if ("female".equals(gender) || "f".equals(gender)) {
            return "Ms.";
        }
        if ("male".equals(gender) || "m".equals(gender)) {
            return "Mr.";
        }
        return "Mr./Ms.";
    }

    private String positionTitle(Employee emp) {
        String designation = emp.getDesignation() == null || emp.getDesignation().isBlank()
                ? "Employee"
                : emp.getDesignation().trim();

        return userRepository.findByEmployee(emp)
                .map(User::getRole)
                .map(role -> switch (role) {
                    case ROLE_HR -> "HR - " + designation;
                    case ROLE_MANAGER -> "Manager - " + designation;
                    case ROLE_TEAM_LEADER -> "Team Leader - " + designation;
                    default -> designation;
                })
                .orElse(designation);
    }

    private String article(String text) {
        if (text == null || text.isBlank()) {
            return "a";
        }
        if (text.trim().toUpperCase(Locale.ROOT).startsWith("HR")) {
            return "an";
        }
        char first = Character.toLowerCase(text.trim().charAt(0));
        return "aeiou".indexOf(first) >= 0 ? "an" : "a";
    }

    private String serviceDuration(Employee emp) {
        if (emp.getJoiningDate() == null || emp.getResignationDate() == null) {
            return "N/A";
        }

        Period period = Period.between(emp.getJoiningDate(), emp.getResignationDate().plusDays(1));
        StringBuilder duration = new StringBuilder();
        appendDurationPart(duration, period.getYears(), "year");
        appendDurationPart(duration, period.getMonths(), "month");
        appendDurationPart(duration, period.getDays(), "day");
        return duration.length() == 0 ? "1 day" : duration.toString();
    }

    private void appendDurationPart(StringBuilder builder, int value, String unit) {
        if (value <= 0) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(", ");
        }
        builder.append(value).append(" ").append(unit);
        if (value > 1) {
            builder.append("s");
        }
    }

    private void addDigitalSignature(Document document) {

        document.add(new Paragraph("\n"));


        Table table = new Table(new float[]{70, 30});
        table.setWidth(UnitValue.createPercentValue(100));


        Cell left = new Cell()
                .add(new Paragraph(""))
                .setBorder(Border.NO_BORDER);

        Cell right = new Cell()
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.RIGHT);

        right.add(new Paragraph("For Raynx Systems Private Limited")
                .setBold()
                .setFontSize(10));

        try {
            var stream = getClass().getClassLoader()
                    .getResourceAsStream("static/logo/signature/hr-sign.png");

            if (stream != null) {
                Image sign = new Image(ImageDataFactory.create(stream.readAllBytes()))
                        .scaleToFit(120, 60)
                        .setHorizontalAlignment(HorizontalAlignment.RIGHT);

                right.add(sign);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        right.add(new Paragraph("(Digitally Signed)")
                .setItalic()
                .setFontSize(9));

        right.add(new Paragraph("Ambati Thirupathi")
                .setBold()
                .setFontSize(10));

        right.add(new Paragraph("HR Manager")
                .setFontSize(10));

        table.addCell(left);
        table.addCell(right);

        document.add(table);
    }
}
