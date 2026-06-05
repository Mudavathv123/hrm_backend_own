package com.hrms.hrm.payroll.config;

import com.hrms.hrm.error.LogoNotFoundException;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Employee;
import com.hrms.hrm.payroll.model.EmployeeBankDetails;
import com.hrms.hrm.payroll.model.Payroll;
import com.hrms.hrm.payroll.model.PayrollDeduction;
import com.hrms.hrm.payroll.model.SalaryStructure;
import com.hrms.hrm.repository.EmployeeRepository;
<<<<<<< HEAD
import com.hrms.hrm.service.FileStorageService;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFontFactory;
<<<<<<< HEAD
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.kernel.pdf.extgstate.PdfExtGState;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
=======
import com.itextpdf.kernel.pdf.*;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class MonthlyPayslipPdfGenerator {

        private final EmployeeRepository employeeRepository;

<<<<<<< HEAD
        private final FileStorageService fileStorageService;

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        private final NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

        // ================= MAIN METHOD =================
        public String generatePayslip(
                        Payroll payroll,
                        SalaryStructure salary,
<<<<<<< HEAD
                        List<PayrollDeduction> deductions,
                        BigDecimal basicYtd,
                        BigDecimal hraYtd,
                        BigDecimal allowanceYtd) throws Exception {
=======
                        List<PayrollDeduction> deductions) throws Exception {
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                String fileName = "payslip_" + payroll.getEmployeeId() + "_"
                                + payroll.getMonth() + "_" + payroll.getYear() + ".pdf";

                Path path = Paths.get("uploads/payslips", fileName);
                Files.createDirectories(path.getParent());

<<<<<<< HEAD
                Employee emp = employeeRepository.findById(payroll.getEmployeeId())
                                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

                String monthName = java.time.Month
                        .of(payroll.getMonth())
                        .getDisplayName(
                                java.time.format.TextStyle.SHORT,
                                Locale.ENGLISH);

                String empIdPart = emp.getEmployeeId().length() > 10
                        ? emp.getEmployeeId().substring(0, 10)
                        : emp.getEmployeeId();

                String payslipId = "PS-" + payroll.getYear() + "-" + monthName.toUpperCase()
                        + "-" + empIdPart;

                String dob = emp.getDateOfBirth() != null
                        ? emp.getDateOfBirth().format(DateTimeFormatter.ofPattern("ddMMyyyy"))
                        : "00000000";

                String employeePassword = emp.getFirstName().toLowerCase() + dob;


                String adminPassword = "raynxsystems@123";

                WriterProperties writerProperties = new WriterProperties()
                                .setStandardEncryption(
                                                employeePassword.getBytes(),
                                                adminPassword.getBytes(),
                                                EncryptionConstants.ALLOW_PRINTING,
                                                EncryptionConstants.ENCRYPTION_AES_256);

                PdfWriter writer = new PdfWriter(path.toString(), writerProperties);

=======
                PdfWriter writer = new PdfWriter(path.toString());
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                PdfDocument pdf = new PdfDocument(writer);
                Document document = new Document(pdf);
                document.setMargins(25, 25, 35, 25);

                pdf.addEventHandler(PdfDocumentEvent.END_PAGE, new FooterHandler());

<<<<<<< HEAD
                Image logo = loadLogo();

                URL logoUrl = getClass().getClassLoader()
                        .getResource("static/logo/company-logo.png");

                if (logoUrl == null) {
                        throw new LogoNotFoundException("Watermark logo not found");
                }

                ImageData watermarkData = ImageDataFactory.create(logoUrl);

                pdf.addEventHandler(
                        PdfDocumentEvent.START_PAGE,
                        new WatermarkHandler(watermarkData)
                );

                addHeader(document, logo);
                addPaySummary(document, emp, payroll, payslipId);
                addBankSection(document, emp);
                addSalarySection(
                        document,
                        payroll,
                        salary,
                        deductions,
                        basicYtd,
                        hraYtd,
                        allowanceYtd
                );
=======
                Employee emp = employeeRepository.findById(payroll.getEmployeeId())
                                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

                Image logo = loadLogo();

                addHeader(document, logo);
                addPaySummary(document, emp, payroll);
                addBankSection(document, emp);
                addSalarySection(document, payroll, salary, deductions);
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                document.close();
                return path.toString();
        }

        // ================= HEADER =================

        private void addHeader(Document document, Image logo) {

                Table table = new Table(new float[] { 60, 10, 30 });
                table.setWidth(UnitValue.createPercentValue(100));

                Paragraph companyName = new Paragraph("Raynx Systems Private Limited")
                                .setBold()
                                .setFontSize(18)
                                .setTextAlignment(TextAlignment.LEFT)
                                .setMargin(0)
                                .setMultipliedLeading(1);

                Paragraph location = new Paragraph("Telangana, India")
                                .setFontSize(10)
                                .setFontColor(ColorConstants.GRAY)
                                .setMargin(0);

                Cell companyCell = new Cell()
                                .add(companyName)
                                .add(location)
                                .setBorder(Border.NO_BORDER)
                                .setVerticalAlignment(VerticalAlignment.MIDDLE);

                Cell spaceCell = new Cell()
                                .setBorder(Border.NO_BORDER);

                logo.scaleToFit(130, 60);

                Cell logoCell = new Cell()
                                .add(logo)
                                .setBorder(Border.NO_BORDER)
                                .setTextAlignment(TextAlignment.RIGHT)
                                .setVerticalAlignment(VerticalAlignment.MIDDLE);

                table.addCell(companyCell);
                table.addCell(spaceCell);
                table.addCell(logoCell);

                document.add(table);

                document.add(new Paragraph("\n"));

                document.add(new Paragraph("MONTHLY PAYSLIP")
                                .setBold()
                                .setFontSize(14)
                                .setTextAlignment(TextAlignment.CENTER));

                document.add(new LineSeparator(new SolidLine()));
                document.add(new Paragraph("\n"));
<<<<<<< HEAD
                document.add(
                        new Paragraph("Generated on : " +
                                java.time.LocalDateTime.now()
                                        .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")))
                                .setFontSize(8)
                                .setTextAlignment(TextAlignment.RIGHT)
                );
        }

        // ================= PAY SUMMARY =================
        private void addPaySummary(Document document, Employee emp, Payroll payroll, String payslipId) {
=======
        }

        // ================= PAY SUMMARY =================
        private void addPaySummary(Document document, Employee emp, Payroll payroll) {
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                document.add(new Paragraph("PAY SUMMARY")
                                .setBold()
                                .setFontSize(10));

                Table table = new Table(new float[] { 25, 25, 25, 25 });
                table.setWidth(UnitValue.createPercentValue(100));

                table.addCell(info("Employee Name", emp.getFirstName() + " " + emp.getLastName()));
                table.addCell(info("Employee ID", emp.getEmployeeId()));

                table.addCell(info("Designation", emp.getDesignation()));
<<<<<<< HEAD
                String monthName = java.time.Month
                        .of(payroll.getMonth())
                        .getDisplayName(
                                java.time.format.TextStyle.SHORT,
                                java.util.Locale.ENGLISH);

                table.addCell(info("Pay Period", monthName + " " + payroll.getYear()));
=======
                table.addCell(info("Pay Period", payroll.getMonth() + " " + payroll.getYear()));
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                table.addCell(info("Date of Joining",
                                emp.getJoiningDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
                table.addCell(info("Paid Days", String.valueOf(payroll.getPaidDays())));

                table.addCell(info("UAN", payroll.getUanNumber() == null ? "-" : payroll.getUanNumber()));
<<<<<<< HEAD
                table.addCell(info("LOP Days",
                        String.valueOf(payroll.getLopDays())));
                table.addCell(info("Payslip ID", payslipId));
=======
                // table.addCell(info("LOP Days",
                // String.valueOf(payroll.getUnpaidLeaveDays())));
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                document.add(table);
                document.add(space());
        }

        // ================= BANK DETAILS =================
        private void addBankSection(Document document, Employee emp) {

                EmployeeBankDetails bank = emp.getBankDetails();
                if (bank == null)
                        return;

                document.add(new Paragraph("BANK DETAILS")
                                .setBold().setFontSize(10));

                Table table = new Table(new float[] { 25, 25, 25, 25 });
                table.setWidth(UnitValue.createPercentValue(100));

                table.addCell(info("Bank Name", bank.getBankName()));
                table.addCell(info("Account No", bank.getAccountNumber()));
                table.addCell(info("IFSC Code", bank.getIfscCode()));
                table.addCell(info("Branch", bank.getBranch()));

                document.add(table);
                document.add(space());
        }

        // ================= SALARY DETAILS =================
        private void addSalarySection(
                        Document document,
                        Payroll payroll,
                        SalaryStructure salary,
<<<<<<< HEAD
                        List<PayrollDeduction> deductions,
                        BigDecimal basicYtd,
                        BigDecimal hraYtd,
                        BigDecimal allowanceYtd) {
=======
                        List<PayrollDeduction> deductions) {
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                Table table = new Table(new float[] { 30, 15, 15, 25, 15 });
                table.setWidth(UnitValue.createPercentValue(100));

                table.addHeaderCell(header("EARNINGS"));
                table.addHeaderCell(header("AMOUNT"));
                table.addHeaderCell(header("YTD"));
                table.addHeaderCell(header("DEDUCTIONS"));
                table.addHeaderCell(header("AMOUNT"));

                BigDecimal totalEarnings = BigDecimal.ZERO;
                BigDecimal totalDeductions = BigDecimal.ZERO;

                totalEarnings = addEarningRow(table, "Basic",
<<<<<<< HEAD
                        payroll.getBasicSalary(), basicYtd, totalEarnings);

                totalEarnings = addEarningRow(table, "House Rent Allowance",
                        payroll.getHra(), hraYtd, totalEarnings);

                totalEarnings = addEarningRow(table, "Fixed Allowance",
                        payroll.getAllowance(), allowanceYtd, totalEarnings);
                if (deductions != null) {
                        for (PayrollDeduction d : deductions) {

                                if (d.getAmount() == null)
                                        continue;

                                totalDeductions = totalDeductions.add(d.getAmount());

                                table.addCell(value(""));
                                table.addCell(value(""));
                                table.addCell(value(""));
                                table.addCell(value(formatDeductionType(d.getDeductionType(), payroll)));
                                table.addCell(value(currency.format(d.getAmount())));
                        }
=======
                                payroll.getBasicSalary(), payroll.getBasicSalary(), totalEarnings);

                totalEarnings = addEarningRow(table, "House Rent Allowance",
                                payroll.getHra(), payroll.getHra(), totalEarnings);

                totalEarnings = addEarningRow(table, "Fixed Allowance",
                                payroll.getAllowance(), payroll.getAllowance(), totalEarnings);

                for (PayrollDeduction d : deductions) {

                        totalDeductions = totalDeductions.add(d.getAmount());

                        if ("LOSS_OF_PAY".equals(d.getDeductionType())) {
                                continue;
                        }

                        table.addCell(value(""));
                        table.addCell(value(""));
                        table.addCell(value(""));
                        table.addCell(value(d.getDeductionType()));
                        table.addCell(value(currency.format(d.getAmount())));
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                }

                table.addCell(totalCell("Gross Earnings"));
                table.addCell(totalCell(currency.format(totalEarnings)));
                table.addCell(totalCell(""));
                table.addCell(totalCell("Total Deductions"));
                table.addCell(totalCell(currency.format(totalDeductions)));

                document.add(table);

                document.add(new LineSeparator(new SolidLine()));

                BigDecimal netPay = payroll.getNetSalary();

<<<<<<< HEAD
                Div netBox = new Div()
                        .setBorder(new SolidBorder(1))
                        .setPadding(10)
                        .setTextAlignment(TextAlignment.RIGHT);

                netBox.add(new Paragraph("Total Net Payable")
                        .setFontSize(9));

                netBox.add(new Paragraph(currency.format(netPay))
                        .setBold()
                        .setFontSize(14));

                document.add(netBox);
=======
                document.add(new Paragraph("Total Net Payable : " +
                                currency.format(netPay))
                                .setBold()
                                .setFontSize(11)
                                .setTextAlignment(TextAlignment.RIGHT));
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                document.add(new Paragraph("(" +
                                amountInWords(netPay) + ")")
                                .setFontSize(9)
                                .setTextAlignment(TextAlignment.RIGHT));

                addNoteAndDeclaration(document);

        }

<<<<<<< HEAD
        private String formatDeductionType(String type, Payroll payroll) {
                if (type == null)
                        return "-";

                if ("LOSS_OF_PAY".equals(type)) {
                        return "Loss Of Pay (" + payroll.getLopDays() + " Days)";
                }

                return type.replace("_", " ");
        }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        // ================= HELPERS =================
        private Image loadLogo() throws Exception {
                URL url = getClass().getClassLoader()
                                .getResource("static/logo/company-logo.png");
                if (url == null)
                        throw new LogoNotFoundException("Logo not found");
                ImageData data = ImageDataFactory.create(url);
                return new Image(data).scaleToFit(100, 50);
        }

        private Cell info(String label, String value) {
                Paragraph p = new Paragraph()
                                .add(new Text(label + " : ").setBold())
                                .add(value)
                                .setFontSize(9);

                return new Cell()
                                .add(p)
                                .setBorder(Border.NO_BORDER);
        }

        private Cell header(String text) {
                return new Cell()
                                .add(new Paragraph(text).setBold().setFontSize(9))
                                .setTextAlignment(TextAlignment.CENTER);
        }

        private Cell value(String text) {
                return new Cell().add(new Paragraph(text).setFontSize(9));
        }

        private Cell totalCell(String text) {
                return new Cell()
                                .add(new Paragraph(text).setBold().setFontSize(9));
        }

        private Paragraph space() {
                return new Paragraph("\n");
        }

        private BigDecimal addEarningRow(
                        Table table,
                        String label,
                        BigDecimal amount,
                        BigDecimal ytd,
                        BigDecimal total) {

                if (amount == null)
                        amount = BigDecimal.ZERO;
                if (ytd == null)
                        ytd = BigDecimal.ZERO;

                table.addCell(value(label));
                table.addCell(value(currency.format(amount)));
                table.addCell(value(currency.format(ytd)));
                table.addCell(value(""));
                table.addCell(value(""));

                return total.add(amount);
        }

        private String amountInWords(BigDecimal amount) {
                return currency.format(amount).replace("₹", "Indian Rupee ")
                                + " Only";
        }

        // ================= FOOTER =================
        static class FooterHandler implements IEventHandler {
<<<<<<< HEAD

                @Override
                public void handleEvent(Event event) {

                        PdfDocumentEvent e = (PdfDocumentEvent) event;
                        PdfDocument pdf = e.getDocument();
                        PdfPage page = e.getPage();
                        Rectangle pageSize = page.getPageSize();

                        PdfCanvas canvas = new PdfCanvas(page);

                        try {

                                canvas.beginText();
                                canvas.setFontAndSize(PdfFontFactory.createFont(), 8);

                                canvas.moveText(40, 30);
                                canvas.showText("Raynx Systems Pvt Ltd");

                                // System generated message
                                canvas.moveText(0, -10);
                                canvas.setFillColor(ColorConstants.GRAY);
                                canvas.showText("This is a system generated document. No signature required.");

                                // Page number
                                canvas.moveText(380, 10);
                                canvas.setFillColor(ColorConstants.BLACK);
                                canvas.showText("Page " + pdf.getPageNumber(page));

                                canvas.endText();

=======
                @Override
                public void handleEvent(Event event) {
                        PdfDocumentEvent e = (PdfDocumentEvent) event;
                        PdfCanvas canvas = new PdfCanvas(e.getPage());
                        try {
                                canvas.beginText();
                                canvas.setFontAndSize(PdfFontFactory.createFont(), 9);
                                canvas.moveText(520, 20);
                                canvas.showText("Page " +
                                                e.getDocument().getPageNumber(e.getPage()));
                                canvas.endText();
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
                        } catch (Exception ignored) {
                        }
                }
        }

<<<<<<< HEAD

        static class WatermarkHandler implements IEventHandler {

                private final ImageData logo;

                public WatermarkHandler(ImageData logo) {
                        this.logo = logo;
                }

                @Override
                public void handleEvent(Event event) {

                        PdfDocumentEvent docEvent = (PdfDocumentEvent) event;
                        PdfDocument pdf = docEvent.getDocument();
                        PdfPage page = docEvent.getPage();

                        Rectangle pageSize = page.getPageSize();

                        PdfCanvas canvas = new PdfCanvas(
                                page.newContentStreamBefore(),
                                page.getResources(),
                                pdf);

                        float x = pageSize.getWidth() / 2;
                        float y = pageSize.getHeight() / 2;

                        Canvas canvasModel = new Canvas(canvas, pageSize);

                        Image watermark = new Image(logo)
                                .scaleToFit(300, 300)
                                .setFixedPosition(x - 150, y - 150);

                        PdfExtGState gs = new PdfExtGState();
                        gs.setFillOpacity(0.06f); // transparency

                        canvas.saveState();
                        canvas.setExtGState(gs);

                        canvasModel.add(watermark);

                        canvas.restoreState();
                }
        }

=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        private void addNoteAndDeclaration(Document document) {

                document.add(space());

                // Note
                document.add(new Paragraph("Note:")
                                .setBold()
                                .setFontSize(9));

                document.add(new Paragraph(
                                "**Total Net Payable = (Gross Earnings - Total Deductions)")
                                .setFontSize(8)
                                .setFontColor(com.itextpdf.kernel.colors.ColorConstants.GRAY));

                document.add(space());

<<<<<<< HEAD
//                // Prepared / Checked / Authorised
//                Table signTable = new Table(new float[] { 33, 33, 34 });
//                signTable.setWidth(UnitValue.createPercentValue(100));
//
//                signTable.addCell(signatureCell("Prepared By:"));
//                signTable.addCell(signatureCell("Checked By:"));
//                signTable.addCell(signatureCell("Authorised By:"));
//
//                document.add(signTable);
//                document.add(space());
=======
                // Prepared / Checked / Authorised
                Table signTable = new Table(new float[] { 33, 33, 34 });
                signTable.setWidth(UnitValue.createPercentValue(100));

                signTable.addCell(signatureCell("Prepared By:"));
                signTable.addCell(signatureCell("Checked By:"));
                signTable.addCell(signatureCell("Authorised By:"));

                document.add(signTable);
                document.add(space());
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817

                // Declaration
                document.add(new Paragraph("Declaration By the Receiver")
                                .setBold()
                                .setFontSize(9));

                document.add(new Paragraph(
                                "I, the undersigned, hereby confirm that the above amount has been "
                                                + "paid to me as per the salary structure applicable for this pay period. "
                                                + "I acknowledge that the payment details mentioned above are correct "
                                                + "to the best of my knowledge.")
                                .setFontSize(9)
                                .setTextAlignment(TextAlignment.JUSTIFIED));

                document.add(space());

                // Employee Signature
                Table empSign = new Table(new float[] { 70, 30 });
                empSign.setWidth(UnitValue.createPercentValue(100));

                empSign.addCell(new Cell()
                                .setBorder(Border.NO_BORDER));

                empSign.addCell(new Cell()
                                .add(new Paragraph("Employee's Signature:")
                                                .setFontSize(9))
                                .setBorder(Border.NO_BORDER));

                document.add(empSign);
        }

<<<<<<< HEAD
//        private Cell signatureCell(String text) {
//                return new Cell()
//                                .add(new Paragraph(text).setFontSize(9))
//                                .setMinHeight(40)
//                                .setBorderTop(new com.itextpdf.layout.borders.SolidBorder(0.5f))
//                                .setBorderLeft(Border.NO_BORDER)
//                                .setBorderRight(Border.NO_BORDER)
//                                .setBorderBottom(Border.NO_BORDER);
//        }



}

=======
        private Cell signatureCell(String text) {
                return new Cell()
                                .add(new Paragraph(text).setFontSize(9))
                                .setMinHeight(40)
                                .setBorderTop(new com.itextpdf.layout.borders.SolidBorder(0.5f))
                                .setBorderLeft(Border.NO_BORDER)
                                .setBorderRight(Border.NO_BORDER)
                                .setBorderBottom(Border.NO_BORDER);
        }

}
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
