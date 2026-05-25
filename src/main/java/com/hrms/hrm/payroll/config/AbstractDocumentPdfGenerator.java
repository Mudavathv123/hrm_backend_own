package com.hrms.hrm.payroll.config;

import com.hrms.hrm.model.Employee;
import com.hrms.hrm.service.AuditLogService;
import com.hrms.hrm.service.FileStorageService;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.ReaderProperties;
import com.itextpdf.kernel.pdf.StampingProperties;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.extgstate.PdfExtGState;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.signatures.BouncyCastleDigest;
import com.itextpdf.signatures.DigestAlgorithms;
import com.itextpdf.signatures.IExternalDigest;
import com.itextpdf.signatures.IExternalSignature;
import com.itextpdf.signatures.PdfSignatureAppearance;
import com.itextpdf.signatures.PdfSigner;
import com.itextpdf.signatures.PrivateKeySignature;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.time.format.DateTimeFormatter;

public abstract class AbstractDocumentPdfGenerator {

    protected final FileStorageService fileStorageService;
    protected final AuditLogService auditLogService;

    protected AbstractDocumentPdfGenerator(FileStorageService fileStorageService, AuditLogService auditLogService) {
        this.fileStorageService = fileStorageService;
        this.auditLogService = auditLogService;
    }

    protected void addHeader(Document document, Image logo) {
        Table table = new Table(new float[]{60, 40});
        table.setWidth(UnitValue.createPercentValue(100));
        table.setMarginBottom(10);

        Cell left = new Cell()
                .add(new Paragraph("RAYNX SYSTEMS PRIVATE LIMITED").setBold().setFontSize(16))
                .add(new Paragraph(
                        "7th Floor, 604, DSL Abacus IT Park\n" +
                                "Survey Colony, Industrial Development Area, Uppal\n" +
                                "Hyderabad, Telangana – 500039, India\n" +
                                "📞 +91 9121076252 | ✉ info@raynxsystems.in"
                ).setFontSize(10))
                .setBorder(Border.NO_BORDER);

        logo.scaleToFit(120, 60);

        Cell right = new Cell()
                .add(logo)
                .setTextAlignment(TextAlignment.RIGHT)
                .setBorder(Border.NO_BORDER);

        table.addCell(left);
        table.addCell(right);

        document.add(table);
        // add a horizontal separator
        document.add(new com.itextpdf.layout.element.LineSeparator(new com.itextpdf.kernel.pdf.canvas.draw.SolidLine(1f)).setMarginBottom(10));
    }

    protected Image generateQrCode(Employee emp) throws Exception {
        String url = "https://d26mxacz2d6zh9.cloudfront.net/api/documents/verify/" + emp.getId();

        com.google.zxing.qrcode.QRCodeWriter writer = new com.google.zxing.qrcode.QRCodeWriter();
        var bitMatrix = writer.encode(url, com.google.zxing.BarcodeFormat.QR_CODE, 150, 150);

        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(150, 150, java.awt.image.BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < 150; x++) {
            for (int y = 0; y < 150; y++) {
                image.setRGB(x, y, bitMatrix.get(x, y) ? java.awt.Color.BLACK.getRGB() : java.awt.Color.WHITE.getRGB());
            }
        }

        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "png", baos);

        return new Image(ImageDataFactory.create(baos.toByteArray()));
    }

    protected String format(java.time.LocalDate date) {
        return date != null ? date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : "";
    }

    protected Cell cell(String text) {
        return new Cell().add(new Paragraph(text)).setBorder(Border.NO_BORDER).setFontSize(10);
    }

    protected Cell borderedCell(String text) {
        return new Cell().add(new Paragraph(text))
                .setBorder(new com.itextpdf.layout.borders.SolidBorder(0.5f))
                .setPadding(5)
                .setFontSize(10);
    }

    protected Cell headerCell(String text) {
        return new Cell().add(new Paragraph(text).setBold())
                .setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY)
                .setBorder(new com.itextpdf.layout.borders.SolidBorder(0.5f))
                .setPadding(5)
                .setFontSize(10);
    }

    protected String signAndUploadPdf(String srcPath, String documentType, Employee emp) throws Exception {
        String signedPath = srcPath.replace(".pdf", "_signed.pdf");

        char[] password = "123456".toCharArray();

        InputStream is = getClass().getClassLoader().getResourceAsStream("certs/hrms-signature.p12");
        if (is == null) {
            throw new RuntimeException("P12 file not found in resources/certs");
        }

        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(is, password);

        String alias = ks.aliases().nextElement();
        java.security.PrivateKey pk = (java.security.PrivateKey) ks.getKey(alias, password);
        java.security.cert.Certificate[] chain = ks.getCertificateChain(alias);

        ReaderProperties readerProperties = new ReaderProperties().setPassword("admin@123".getBytes());
        PdfReader reader = new PdfReader(srcPath, readerProperties);
        PdfDocument pdfDoc = new PdfDocument(reader);

        int totalPages = pdfDoc.getNumberOfPages();
        pdfDoc.close();

        reader = new PdfReader(srcPath, readerProperties);
        PdfSigner signer = new PdfSigner(reader, new FileOutputStream(signedPath), new StampingProperties());

        // Signature positioned at the bottom right
        PdfDocument tempDoc = signer.getDocument();
        Rectangle pageSize = tempDoc.getPage(totalPages).getPageSize();

        float x = pageSize.getWidth() - 200;
        float y = 40;

        Rectangle rect = new Rectangle(x, y, 160, 70);

        PdfSignatureAppearance appearance = signer.getSignatureAppearance()
                .setReason("HRMS Document Verification")
                .setLocation("Hyderabad")
                .setPageRect(rect)
                .setPageNumber(totalPages)
                .setLayer2Text("Digitally signed by Raynx HR\nDate: " + java.time.LocalDate.now())
                .setReuseAppearance(false);

//        URL signUrl = getClass().getClassLoader().getResource("static/logo/signature/hr-sign.png");
//        if (signUrl != null) {
//            appearance.setSignatureGraphic(ImageDataFactory.create(signUrl));
//        }

//        appearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.GRAPHIC);
        appearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.DESCRIPTION);
        signer.setFieldName("sig");

        IExternalSignature pks = new PrivateKeySignature(pk, DigestAlgorithms.SHA256, null);
        IExternalDigest digest = new BouncyCastleDigest();

        signer.signDetached(digest, pks, chain, null, null, null, 0, PdfSigner.CryptoStandard.CADES);

        Path filePath = Paths.get(signedPath);
        MultipartFile multipartFile = new MockMultipartFile("file", filePath.getFileName().toString(), "application/pdf", Files.readAllBytes(filePath));

        String s3Key = fileStorageService.uploadFile(multipartFile, "hrms-documents");

        // Audit the action
        auditLogService.log("GENERATE", "EMPLOYEES",
                String.format("Generated and signed %s for employee ID: %s", documentType, emp.getEmployeeId()));

        Files.deleteIfExists(filePath);
        Files.deleteIfExists(Paths.get(srcPath));

        return s3Key;
    }

    protected String uploadPdfWithImageSignature(String srcPath, String documentType, Employee emp) throws Exception {
        Path filePath = Paths.get(srcPath);
        MultipartFile multipartFile = new MockMultipartFile(
                "file",
                filePath.getFileName().toString(),
                "application/pdf",
                Files.readAllBytes(filePath)
        );

        String s3Key = fileStorageService.uploadFile(multipartFile, "hrms-documents");

        auditLogService.log("GENERATE", "EMPLOYEES",
                String.format("Generated %s with image signature for employee ID: %s", documentType, emp.getEmployeeId()));

        Files.deleteIfExists(filePath);

        return s3Key;
    }

    public static class WatermarkHandler implements IEventHandler {
        private final ImageData image;

        public WatermarkHandler(ImageData image) {
            this.image = image;
        }

        public void handleEvent(Event event) {
            PdfDocumentEvent e = (PdfDocumentEvent) event;
            Rectangle pageSize = e.getPage().getPageSize();
            PdfCanvas canvas = new PdfCanvas(e.getPage().newContentStreamBefore(), e.getPage().getResources(), e.getDocument());
            Canvas canvasModel = new Canvas(canvas, pageSize);
            Image watermark = new Image(image)
                    .scaleToFit(300, 300)
                    .setFixedPosition(pageSize.getWidth() / 2 - 150, pageSize.getHeight() / 2 - 150);

            PdfExtGState gs = new PdfExtGState();
            gs.setFillOpacity(0.05f);

            canvas.saveState();
            canvas.setExtGState(gs);
            canvasModel.add(watermark);
            canvas.restoreState();
        }
    }
}
