package com.hrms.hrm.payroll.config;

import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.repository.EmployeeRepository;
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
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class ExperienceLetterPdfGenerator extends AbstractDocumentPdfGenerator {

    private final EmployeeRepository employeeRepository;

    public ExperienceLetterPdfGenerator(FileStorageService fileStorageService, AuditLogService auditLogService, EmployeeRepository employeeRepository) {
        super(fileStorageService, auditLogService);
        this.employeeRepository = employeeRepository;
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

        addDigitalSignature(document);
        
        document.add(footerTable);


        // Space for digital signature (placed at absolute coordinates in signAndUploadPdf)
        document.add(new Paragraph("\n\n\n\n"));

        document.close();

        return signAndUploadPdf(path.toString(), "Experience Letter", emp);
    }

    private void addExperienceContent(Document document, Employee emp) {
        String prefix = "Mr. "; // Can be dynamic

        document.add(new Paragraph("Date: " + format(java.time.LocalDate.now()))
                .setTextAlignment(TextAlignment.RIGHT));

        document.add(new Paragraph("\n"));

        // TO SECTION
        document.add(new Paragraph("To,"));
        document.add(new Paragraph(prefix + emp.getFirstName() + " " + emp.getLastName()));
        document.add(new Paragraph("Employee ID: " + emp.getEmployeeId()));

        document.add(new Paragraph("\n"));

        // SUBJECT
        document.add(new Paragraph("Subject: Experience Letter").setBold());

        document.add(new Paragraph("\n"));

        // GREETING
        document.add(new Paragraph("Dear " + prefix + emp.getFirstName() + " " + emp.getLastName() + ","));

        document.add(new Paragraph("\n"));

        // MAIN CONTENT
        document.add(new Paragraph(
                "This is to certify that " + prefix + emp.getFirstName() + " " + emp.getLastName() +
                        " was employed with Raynx Systems Private Limited as an " +
                        emp.getDesignation() + " from " +
                        format(emp.getJoiningDate()) + " to " +
                        format(emp.getResignationDate()) + "."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph(
                "During his tenure with us, he was responsible for developing and maintaining backend applications, " +
                        "writing efficient and scalable code, and collaborating with cross-functional teams to deliver high-quality software solutions."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph(
                "He has demonstrated good technical skills, a positive attitude, and a willingness to learn and adapt to new challenges. " +
                        "His overall performance during his tenure was found to be satisfactory."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        // SERVICE DETAILS TABLE
        document.add(new Paragraph("Service Details").setBold());

        Table table = new Table(new float[]{50, 50});
        table.setWidth(UnitValue.createPercentValue(100));
        document.add(new AreaBreak());
        table.setKeepTogether(true);

        table.addCell(headerCell("Particulars"));
        table.addCell(headerCell("Details"));

        table.addCell(borderedCell("Employee Name"));
        table.addCell(borderedCell(emp.getFirstName() + " " + emp.getLastName()));

        table.addCell(borderedCell("Employee ID"));
        table.addCell(borderedCell(emp.getEmployeeId().toString()));

        table.addCell(borderedCell("Designation"));
        table.addCell(borderedCell(emp.getDesignation()));

        table.addCell(borderedCell("Date of Joining"));
        table.addCell(borderedCell(format(emp.getJoiningDate())));

        table.addCell(borderedCell("Date of Leaving"));
        table.addCell(borderedCell(format(emp.getResignationDate())));

        document.add(table);

        document.add(new Paragraph("\n"));

        // CLOSING
        document.add(new Paragraph(
                "We appreciate his contributions to the organization and wish him all the best in his future endeavors."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\nFor Raynx Systems Private Limited").setBold().setFontSize(10));
        document.add(new Paragraph("\n\n")); // Space for sign
        document.add(new Paragraph("Authorised Signatory").setBold().setFontSize(10));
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