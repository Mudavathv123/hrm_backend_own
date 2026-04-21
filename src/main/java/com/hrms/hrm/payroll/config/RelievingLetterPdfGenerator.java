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
import com.itextpdf.layout.properties.*;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class RelievingLetterPdfGenerator extends AbstractDocumentPdfGenerator {

    private final EmployeeRepository employeeRepository;

    public RelievingLetterPdfGenerator(FileStorageService fileStorageService, 
                                       AuditLogService auditLogService, 
                                       EmployeeRepository employeeRepository) {
        super(fileStorageService, auditLogService);
        this.employeeRepository = employeeRepository;
    }

    public String generateRelievingLetter(UUID employeeId) throws Exception {

        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        String fileName = "relieving_" + emp.getEmployeeId() + ".pdf";
        Path path = Paths.get("uploads/relieving", fileName);
        Files.createDirectories(path.getParent());

        // PASSWORD PROTECTION
        String dob = emp.getDateOfBirth() != null
                ? emp.getDateOfBirth().format(DateTimeFormatter.ofPattern("ddMMyyyy"))
                : "00000000";

        String userPassword = emp.getFirstName().toLowerCase() + dob;
        String adminPassword = "admin@123";

        WriterProperties props = new WriterProperties()
                .setStandardEncryption(
                        userPassword.getBytes(),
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

        // HEADER
        URL url = getClass().getClassLoader().getResource("static/logo/company-logo.png");
        if (url == null) {
            throw new RuntimeException("Logo not found in resources");
        }
        Image logo = new Image(ImageDataFactory.create(url));
        addHeader(document, logo);

        // REF NUMBER
        String refNo = "REF: RAYNX/HR/" + java.time.Year.now().getValue() + "/"
                + emp.getEmployeeId().toString().substring(0, emp.getEmployeeId().toString().length()).toUpperCase();

        document.add(new Paragraph(refNo)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.RIGHT));

        // TITLE
        document.add(new Paragraph("RELIEVING LETTER")
                .setBold()
                .setFontSize(16)
                .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph("\n"));

        // CONTENT
        addRelievingContent(document, emp);

        document.add(new Paragraph("\n"));

        // QR CODE AREA (Right aligned area for QR and Signature)
        Table footerTable = new Table(new float[]{70, 30});
        footerTable.setWidth(UnitValue.createPercentValue(100));
        
        footerTable.addCell(new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)); // Empty left
        
        Cell qrCell = new Cell().setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
        Image qr = generateQrCode(emp);
        qr.setWidth(100);
        qrCell.add(qr);
        qrCell.add(new Paragraph("Scan to verify").setFontSize(8).setTextAlignment(TextAlignment.LEFT));
        footerTable.addCell(qrCell);

        addDigitalSignature(document);

        document.add(footerTable);

        // Space for digital signature
        document.add(new Paragraph("\n\n\n\n"));

        document.close();
        
        return signAndUploadPdf(path.toString(), "Relieving Letter", emp);
    }

    private void addRelievingContent(Document document, Employee emp) {
        String prefix = "Mr. "; // Can be dynamic based on gender if available

        document.add(new Paragraph("Date: " + format(java.time.LocalDate.now()))
                .setTextAlignment(TextAlignment.RIGHT));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph("To,"));
        document.add(new Paragraph(prefix + emp.getFirstName() + " " + emp.getLastName()));
        document.add(new Paragraph("Employee ID: " + emp.getEmployeeId()));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph("Subject: Relieving Letter").setBold());

        document.add(new Paragraph("\n"));

        document.add(new Paragraph("Dear " + prefix + emp.getFirstName() + ","));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph(
                "This is to acknowledge that we have accepted your resignation dated "
                        + format(emp.getResignationDate()) +
                        " from the position of " + emp.getDesignation() +
                        " at Raynx Systems Private Limited."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        document.add(new Paragraph(
                "We hereby confirm that you have been relieved of your duties effective from "
                        + format(emp.getResignationDate()) + "."
        ).setTextAlignment(TextAlignment.JUSTIFIED));

        document.add(new Paragraph("\n"));

        // SERVICE DETAILS TABLE
        document.add(new Paragraph("Service Details").setBold());
        
        Table table = new Table(new float[]{40, 60});
        table.setWidth(UnitValue.createPercentValue(100));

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

        table.addCell(borderedCell("Relieving Date"));
        table.addCell(borderedCell(format(emp.getResignationDate())));

        document.add(table);

        document.add(new Paragraph("\n"));

        document.add(new Paragraph(
                "We thank you for your contributions and wish you success in your future endeavors."
        ));
        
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
