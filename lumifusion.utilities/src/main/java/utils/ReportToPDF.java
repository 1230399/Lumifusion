package utils;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Utility class for generating PDF reports from string content.
 */
public abstract class ReportToPDF {
    private static final String LOGO_PATH = "/logo-for-report.png";

    // Simple colors - black and white
    private static final BaseColor HEADER_COLOR = BaseColor.BLACK;
    private static final BaseColor TEXT_COLOR = BaseColor.BLACK;
    private static final BaseColor ACCENT_COLOR = BaseColor.BLACK;

    /**
     * Generates a PDF report from string content.
     *
     * @param content       the content to be included in the PDF
     * @param pdfOutputPath the output path for the PDF file
     * @param reportTitle   the title of the report (optional, default: "REPORT")
     */
    public static void generateReport(String content, String pdfOutputPath, String reportTitle) {
        if (reportTitle == null || reportTitle.trim().isEmpty()) {
            reportTitle = "REPORT";
        }

        Document document = new Document(PageSize.A4, 50, 50, 50, 50); // margins: left, right, top, bottom

        try {
            PdfWriter.getInstance(document, new FileOutputStream(pdfOutputPath));
            document.open();

            // Adicionar logo se existir
            addLogo(document);

            // Adicionar cabeçalho
            addHeader(document, reportTitle);

            // Adicionar data de geração
            addGenerationDate(document);

            // Adicionar linha separadora
            addSeparatorLine(document);

            // Adicionar conteúdo
            addContent(document, content);

            // Adicionar rodapé
            addFooter(document);

        } catch (Exception e) {
            System.err.println("Error generating PDF: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    /**
     * Overloaded method with default title.
     */
    public static void generateReport(String content, String pdfOutputPath) {
        generateReport(content, pdfOutputPath, "REPORT");
    }

    /**
     * Adds logo to the document if available.
     */
    private static void addLogo(Document document) {
        try {
            if (ReportToPDF.class.getResourceAsStream(LOGO_PATH) != null) {
                Image logo = Image.getInstance(Objects.requireNonNull(ReportToPDF.class.getResource(LOGO_PATH)).toString());
                logo.scaleToFit(80, 40);
                logo.setAlignment(Image.ALIGN_RIGHT);
                document.add(logo);
                document.add(new Paragraph(" ")); // space after logo
            }
        } catch (Exception e) {
            // Logo not found or error loading - continue without logo
            System.out.println("Logo not found or error loading: " + e.getMessage());
        }
    }

    /**
     * Adds header with title to the document.
     */
    private static void addHeader(Document document, String reportTitle) throws DocumentException {
        try {
            // Try to create Arial font
            BaseFont arialFont = BaseFont.createFont("Arial", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            Font titleFont = new Font(arialFont, 20, Font.BOLD, HEADER_COLOR);

            Paragraph title = new Paragraph(reportTitle, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(3);
            document.add(title);

        } catch (Exception e) {
            // Fallback to Helvetica if Arial is not available
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, HEADER_COLOR);
            Paragraph title = new Paragraph(reportTitle, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(3);
            document.add(title);
        }
    }

    /**
     * Adds generation date to the document.
     */
    private static void addGenerationDate(Document document) throws DocumentException {
        try {
            BaseFont arialFont = BaseFont.createFont("Arial", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            Font dateFont = new Font(arialFont, 8, Font.ITALIC, TEXT_COLOR);

            String currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"));
            Paragraph dateParagraph = new Paragraph("Generated on: " + currentDate, dateFont);
            dateParagraph.setAlignment(Element.ALIGN_CENTER);
            dateParagraph.setSpacingAfter(20);
            document.add(dateParagraph);

        } catch (Exception e) {
            // Fallback to Helvetica
            Font dateFont = new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, TEXT_COLOR);
            String currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss"));
            Paragraph dateParagraph = new Paragraph("Generated on: " + currentDate, dateFont);
            dateParagraph.setAlignment(Element.ALIGN_CENTER);
            dateParagraph.setSpacingAfter(20);
            document.add(dateParagraph);
        }
    }

    /**
     * Adds a separator line to the document.
     */
    private static void addSeparatorLine(Document document) throws DocumentException {
        Paragraph separator = new Paragraph("_".repeat(74));
        separator.setAlignment(Element.ALIGN_CENTER);
        separator.setSpacingAfter(20);
        separator.getFont().setColor(ACCENT_COLOR);
        document.add(separator);
    }

    /**
     * Adds content to the document with proper formatting.
     */
    private static void addContent(Document document, String content) throws DocumentException {
        if (content == null || content.trim().isEmpty()) {
            content = "No content provided.";
        }

        try {
            BaseFont arialFont = BaseFont.createFont("Arial", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            Font contentFont = new Font(arialFont, 11, Font.NORMAL, TEXT_COLOR);

            // Dividir conteúdo em linhas para melhor formatação
            String[] lines = content.split("\n");

            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    // Adicionar espaço para linhas vazias
                    document.add(new Paragraph(" ", contentFont));
                } else {
                    Paragraph paragraph = new Paragraph(line.trim(), contentFont);
                    paragraph.setAlignment(Element.ALIGN_JUSTIFIED);
                    paragraph.setSpacingAfter(0);
                    paragraph.setFirstLineIndent(0);
                    document.add(paragraph);
                }
            }

        } catch (Exception e) {
            // Fallback to Helvetica
            Font contentFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, TEXT_COLOR);

            String[] lines = content.split("\n");
            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    document.add(new Paragraph(" ", contentFont));
                } else {
                    Paragraph paragraph = new Paragraph(line.trim(), contentFont);
                    paragraph.setAlignment(Element.ALIGN_JUSTIFIED);
                    paragraph.setSpacingAfter(0);
                    document.add(paragraph);
                }
            }
        }
    }

    /**
     * Adds footer to the document.
     */
    private static void addFooter(Document document) throws DocumentException {
        try {
            BaseFont arialFont = BaseFont.createFont("Arial", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            Font footerFont = new Font(arialFont, 5, Font.ITALIC, BaseColor.GRAY);

            // Add space before footer
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            Paragraph footer = new Paragraph("Document generated automatically", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

        } catch (Exception e) {
            // Fallback para Helvetica
            Font footerFont = new Font(Font.FontFamily.HELVETICA, 5, Font.ITALIC, BaseColor.GRAY);

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            Paragraph footer = new Paragraph("Document generated automatically", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);
        }
    }

    /*
    public static void main(String[] args) {
        String conteudo = "Principais Alterações:\n" +
                "1. Recebe conteúdo como string\n" +
                "\n" +
                "Método principal agora aceita String content em vez de ler um arquivo estático\n" +
                "Método sobrecarregado com título opcional\n" +
                "\n" +
                "2. Fonte Arial\n" +
                "\n" +
                "Implementada fonte Arial com fallback para Helvetica\n" +
                "Usa BaseFont.createFont() para melhor controle da tipografia\n" +
                "\n" +
                "3. Formatação melhorada\n" +
                "\n" +
                "Margens: 50 pontos em todos os lados\n" +
                "Cores personalizadas: Header azul escuro, texto cinza escuro, detalhes azuis\n" +
                "Espaçamento: Adequado entre elementos\n" +
                "Alinhamento: Justificado para o conteúdo principal\n" +
                "\n" +
                "4. Estrutura completa do documento\n" +
                "\n" +
                "Logo: Carregado condicionalmente (se existir)\n" +
                "Cabeçalho: Título centralizado e destacado\n" +
                "Data: Timestamp de geração\n" +
                "Linha separadora: Visual elegante\n" +
                "Conteúdo: Formatado com quebras de linha respeitadas\n" +
                "Rodapé: Nota discreta sobre geração automática\n" +
                "\n" +
                "5. Tratamento de erros robusto\n" +
                "\n" +
                "Try-catch em cada seção\n" +
                "Fallbacks para fontes não disponíveis\n" +
                "Validação de conteúdo vazio";
        ReportToPDF.generateReport(conteudo, "relatorio.pdf", "RELATÓRIO DE SIMULAÇÃO");
        ReportToPDF.generateReport(conteudo, "relatorio.pdf");
    }
     */
}