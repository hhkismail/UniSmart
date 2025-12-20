package groupassignment.unismart;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class DocumentService {

    private ArrayList<Document> documents;

    public DocumentService(ArrayList<Document> documents) {
        if (documents == null) {
            this.documents = new ArrayList<>();
        } else {
            this.documents = documents;
        }
    }

    public ArrayList<Document> getAllDocuments() {
        return documents;
    }

    public void addDocument(Document document) {
        if (document != null) {
            documents.add(document);
        }
    }

    public Document getDocumentById(String documentId) {

        if (documentId == null) {
            return null;
        }

        for (int i = 0; i < documents.size(); i++) {
            Document d = documents.get(i);
            if (d.getDocumentId().equals(documentId)) {
                return d;
            }
        }

        return null;
    }

    public boolean deleteDocument(String documentId) {

        Document d = getDocumentById(documentId);

        if (d == null) {
            return false;
        }

        documents.remove(d);
        return true;
    }

    // ✅ REQUIRED by ChatService: finds best document based on simple keyword scoring
    public Document findBestMatch(String question) {

        if (question == null) {
            return null;
        }

        String q = question.toLowerCase().trim();
        if (q.isEmpty()) {
            return null;
        }

        Document best = null;
        int bestScore = 0;

        for (int i = 0; i < documents.size(); i++) {

            Document d = documents.get(i);

            String title = d.getTitle() == null ? "" : d.getTitle().toLowerCase();
            String desc = d.getDescription() == null ? "" : d.getDescription().toLowerCase();

            int score = 0;

            // Strong match if the whole query appears
            if (title.contains(q)) score += 6;
            if (desc.contains(q)) score += 4;

            // Keyword scoring (splits question into words)
            String[] words = q.split("\\s+");
            for (int k = 0; k < words.length; k++) {

                String w = words[k];
                if (w.length() < 3) {
                    continue;
                }

                if (title.contains(w)) score += 2;
                if (desc.contains(w)) score += 1;
            }

            if (score > bestScore) {
                bestScore = score;
                best = d;
            }
        }

        if (bestScore == 0) {
            return null;
        }

        return best;
    }

    /**
     * Loads PDF files from the uploads folder and creates Document objects for them.
     * Only adds documents that don't already exist (based on contentPath).
     * @return The number of new documents added
     */
    public int loadDocumentsFromUploadsFolder() {
        String base = System.getProperty("user.dir");
        String uploadsDir = base + File.separator + "uploads";
        File uploadsFolder = new File(uploadsDir);

        if (!uploadsFolder.exists() || !uploadsFolder.isDirectory()) {
            System.out.println("⚠️ Uploads folder not found: " + uploadsDir);
            return 0;
        }

        File[] files = uploadsFolder.listFiles((dir, name) -> 
            name.toLowerCase().endsWith(".pdf")
        );

        if (files == null || files.length == 0) {
            System.out.println("⚠️ No PDF files found in uploads folder");
            return 0;
        }

        int addedCount = 0;

        for (File pdfFile : files) {
            String fileName = pdfFile.getName();
            String contentPath = "uploads/" + fileName;

            // Check if document with this contentPath already exists
            boolean exists = false;
            for (int i = 0; i < documents.size(); i++) {
                Document d = documents.get(i);
                if (contentPath.equals(d.getContentPath())) {
                    exists = true;
                    break;
                }
            }

            if (exists) {
                System.out.println("⏭️  Skipping existing document: " + fileName);
                continue;
            }

            // Generate metadata from filename
            String title = generateTitleFromFileName(fileName);
            String category = inferCategoryFromFileName(fileName);
            String description = generateDescriptionFromFileName(fileName);

            // Generate document ID
            String documentId = "D" + String.format("%03d", documents.size() + 1);

            // Create document
            Document doc = new Document(
                documentId,
                title,
                category,
                description,
                contentPath,
                "A001", // Admin user ID
                LocalDateTime.now()
            );

            documents.add(doc);
            addedCount++;
            System.out.println("✅ Added document: " + title + " (" + fileName + ")");
        }

        System.out.println("📚 Loaded " + addedCount + " new document(s) from uploads folder");
        return addedCount;
    }

    /**
     * Generates a title from the PDF filename by removing extension and cleaning up
     */
    private String generateTitleFromFileName(String fileName) {
        // Remove .pdf extension
        String title = fileName;
        if (title.toLowerCase().endsWith(".pdf")) {
            title = title.substring(0, title.length() - 4);
        }

        // Remove duplicate indicators like "_1", "_2" at the end
        title = title.replaceAll("_\\d+$", "");

        // Replace underscores with spaces
        title = title.replace("_", " ");

        // Capitalize first letter of each word
        String[] words = title.split("\\s+");
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (i > 0) result.append(" ");
            if (words[i].length() > 0) {
                result.append(Character.toUpperCase(words[i].charAt(0)));
                if (words[i].length() > 1) {
                    result.append(words[i].substring(1));
                }
            }
        }

        return result.toString();
    }

    /**
     * Infers category from filename keywords
     */
    private String inferCategoryFromFileName(String fileName) {
        String lower = fileName.toLowerCase();

        if (lower.contains("visa")) {
            return "Administration";
        } else if (lower.contains("student") && (lower.contains("id") || lower.contains("email"))) {
            return "Student Services";
        } else if (lower.contains("lms") || lower.contains("office") || lower.contains("365") || lower.contains("email")) {
            return "Technology";
        } else if (lower.contains("ptptn") || lower.contains("fees") || lower.contains("refund")) {
            return "Financial";
        } else if (lower.contains("withdrawal") || lower.contains("deferment") || lower.contains("appeal") || lower.contains("reinstatement")) {
            return "Academic";
        } else if (lower.contains("handbook") || lower.contains("facilities") || lower.contains("campus")) {
            return "Campus Life";
        } else if (lower.contains("foundation") || lower.contains("programme") || lower.contains("intake")) {
            return "Academic";
        } else if (lower.contains("inter")) {
            return "Academic";
        } else {
            return "General";
        }
    }

    /**
     * Generates a description from the filename
     */
    private String generateDescriptionFromFileName(String fileName) {
        String lower = fileName.toLowerCase();
        String title = generateTitleFromFileName(fileName);

        if (lower.contains("visa")) {
            return "Visa information and guidelines for international students";
        } else if (lower.contains("student id")) {
            return "Information about student ID card and how to obtain it";
        } else if (lower.contains("student email")) {
            return "Guide to student email setup and usage";
        } else if (lower.contains("lms")) {
            return "Guide to Learning Management System and student email";
        } else if (lower.contains("office") && lower.contains("365")) {
            return "Office 365 self-service password reset guide";
        } else if (lower.contains("ptptn")) {
            return "PTPTN booklet with guidelines and procedures";
        } else if (lower.contains("fees") && lower.contains("refund")) {
            return "Information about fees refund procedures";
        } else if (lower.contains("withdrawal") && lower.contains("module")) {
            return "Request form for module/subject withdrawal";
        } else if (lower.contains("programme withdrawal")) {
            return "Information about programme withdrawal procedures";
        } else if (lower.contains("deferment")) {
            return "Information about deferment of studies";
        } else if (lower.contains("appeal") && lower.contains("reinstatement")) {
            return "Appeal form for reinstatement";
        } else if (lower.contains("change") && lower.contains("intake")) {
            return "Application form for change of intake";
        } else if (lower.contains("handbook") || lower.contains("facilities")) {
            return "Student handbook and campus facilities information";
        } else if (lower.contains("foundation") || lower.contains("programme")) {
            return "Foundation programme information and semester dates";
        } else if (lower.contains("inter")) {
            return "Information about inter-semester or intermediate studies";
        } else {
            return title + " document";
        }
    }
}
