package groupassignment.unismart;

import java.io.File;
import java.util.ArrayList;

/**
 * Utility class to convert existing PDF documents to RAG documents
 * Run this to process all existing PDFs in the documents list
 */
public class ConvertExistingPdfs {

    public static void main(String[] args) {
        System.out.println("🔄 Starting conversion of existing PDFs to RAG documents...\n");
        
        // Load documents
        FileDataStore dataStore = new FileDataStore("data");
        ArrayList<Document> documents = dataStore.loadDocuments();
        
        if (documents.isEmpty()) {
            System.out.println("⚠️ No documents found in data/documents.txt");
            return;
        }
        
        System.out.println("📚 Found " + documents.size() + " document(s) to process\n");
        
        int successCount = 0;
        int failCount = 0;
        
        for (Document doc : documents) {
            String contentPath = doc.getContentPath();
            
            // Skip if not a PDF
            if (contentPath == null || !contentPath.toLowerCase().endsWith(".pdf")) {
                System.out.println("⏭️  Skipping non-PDF: " + doc.getTitle() + " (" + contentPath + ")");
                continue;
            }
            
            System.out.println("📄 Processing: " + doc.getTitle());
            System.out.println("   Path: " + contentPath);
            
            // Resolve file path
            File pdfFile = new File(contentPath);
            if (!pdfFile.isAbsolute()) {
                pdfFile = new File(System.getProperty("user.dir"), contentPath);
            }
            
            if (!pdfFile.exists()) {
                System.err.println("   ❌ File not found: " + pdfFile.getAbsolutePath());
                failCount++;
                continue;
            }
            
            // Extract and save to RAG
            String ragPath = PdfExtractionService.extractAndSaveToRag(pdfFile, doc.getTitle());
            
            if (ragPath != null) {
                System.out.println("   ✅ Successfully converted to RAG document");
                successCount++;
            } else {
                System.err.println("   ❌ Failed to extract text from PDF");
                failCount++;
            }
            System.out.println();
        }
        
        System.out.println("═══════════════════════════════════════");
        System.out.println("✅ Conversion complete!");
        System.out.println("   Success: " + successCount);
        System.out.println("   Failed: " + failCount);
        System.out.println("═══════════════════════════════════════");
        System.out.println("\n💡 The RAG engine will pick up these documents on next query.");
    }
}

