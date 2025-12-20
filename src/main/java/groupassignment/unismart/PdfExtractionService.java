package groupassignment.unismart;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PdfExtractionService {

    /**
     * Extracts text from a PDF file and saves it to the RAG documents folder
     * @param pdfFile The PDF file to extract text from
     * @param documentTitle The title of the document (used for filename)
     * @return The path to the extracted text file, or null if extraction failed
     */
    public static String extractAndSaveToRag(File pdfFile, String documentTitle) {
        if (pdfFile == null || !pdfFile.exists() || !pdfFile.getName().toLowerCase().endsWith(".pdf")) {
            System.err.println("❌ Invalid PDF file: " + (pdfFile != null ? pdfFile.getAbsolutePath() : "null"));
            return null;
        }

        try {
            System.out.println("📄 Extracting text from PDF: " + pdfFile.getName());
            
            // Extract text from PDF
            String extractedText = extractTextFromPdf(pdfFile);
            
            if (extractedText == null || extractedText.trim().isEmpty()) {
                System.err.println("⚠️ No text extracted from PDF: " + pdfFile.getName());
                return null;
            }

            // Create rag_docs directory if it doesn't exist
            String base = System.getProperty("user.dir");
            String ragDocsPath = base + File.separator + "src" + File.separator + "Data" + File.separator + "rag_docs";
            Path ragDocsDir = Paths.get(ragDocsPath);
            
            if (!Files.exists(ragDocsDir)) {
                Files.createDirectories(ragDocsDir);
                System.out.println("📁 Created RAG docs directory: " + ragDocsPath);
            }

            // Create safe filename from document title
            String safeFileName = makeSafeFileName(documentTitle) + ".txt";
            File outputFile = new File(ragDocsDir.toFile(), safeFileName);
            
            // Write extracted text to file
            try (FileWriter writer = new FileWriter(outputFile)) {
                writer.write(extractedText);
            }
            
            System.out.println("✅ Extracted text saved to: " + outputFile.getAbsolutePath());
            System.out.println("📊 Extracted " + extractedText.length() + " characters");
            
            return outputFile.getAbsolutePath();
            
        } catch (Exception e) {
            System.err.println("❌ Error extracting PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Extracts text content from a PDF file
     * @param pdfFile The PDF file to extract from
     * @return The extracted text, or null if extraction failed
     */
    private static String extractTextFromPdf(File pdfFile) {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(document.getNumberOfPages());
            
            String text = stripper.getText(document);
            return text;
            
        } catch (IOException e) {
            System.err.println("❌ Error reading PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Creates a safe filename from a document title
     * @param title The document title
     * @return A safe filename without special characters
     */
    private static String makeSafeFileName(String title) {
        if (title == null || title.trim().isEmpty()) {
            return "document_" + System.currentTimeMillis();
        }
        // Replace invalid filename characters with underscores
        return title.replaceAll("[\\\\/:*?\"<>|\\s]+", "_")
                   .replaceAll("_{2,}", "_")  // Replace multiple underscores with single
                   .replaceAll("^_|_$", "");  // Remove leading/trailing underscores
    }

    /**
     * Deletes the RAG document file associated with a document
     * @param documentTitle The title of the document
     */
    public static void deleteRagDocument(String documentTitle) {
        try {
            String base = System.getProperty("user.dir");
            String ragDocsPath = base + File.separator + "src" + File.separator + "Data" + File.separator + "rag_docs";
            String safeFileName = makeSafeFileName(documentTitle) + ".txt";
            File ragFile = new File(ragDocsPath, safeFileName);
            
            if (ragFile.exists()) {
                Files.delete(ragFile.toPath());
                System.out.println("🗑️ Deleted RAG document: " + ragFile.getName());
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error deleting RAG document: " + e.getMessage());
        }
    }
}

