package groupassignment.unismart;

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
}
