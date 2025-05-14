package controller;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileReader;

/**
 * Utility class for generating PDF reports from simulation logs.
 */
public abstract class ReportToPDF {
    private static final String LOGO = ReportToPDF.class.getResource("/simple-main-logo.png").toString();
    private static final String LOG_FILE = "shodrone.simulator/simulator-service/collision_log.log";

    /**
     * Generates a PDF report from the simulation log file.
     *
     * @param pdfOutputPath the output path for the PDF file
     */
    public static void generateReport(String pdfOutputPath) {
        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, new FileOutputStream(pdfOutputPath));
            document.open();

            Image logo = Image.getInstance(LOGO);
            logo.scaleToFit(100, 50);
            logo.setAlignment(Image.ALIGN_RIGHT);
            document.add(logo);

            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("SIMULATION REPORT", titleFont);
            title.setAlignment(Element.ALIGN_LEFT);
            title.setSpacingAfter(20);
            document.add(title);

            BufferedReader br = new BufferedReader(new FileReader(LOG_FILE));
            String line;
            Font logFont = new Font(Font.FontFamily.COURIER, 12);
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    document.add(new Paragraph(line, logFont));
                }
            }
            br.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }
}
