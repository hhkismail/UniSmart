package groupassignment.unismart;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.*;

public class RagEngine {

    private RagAssistant assistant;

    public RagEngine() {
        build();
    }

    /**
     * Reloads the RAG engine with updated documents from the rag_docs folder
     */
    public void reload() {
        System.out.println("🔄 Reloading RAG engine with updated documents...");
        assistant = null;
        build();
    }

    private void build() {
        System.out.println("🔧 Starting RagEngine.build()...");
        try {
            String key = ApiKeys.OPENAI_API_KEY;
            System.out.println("🔑 API Key loaded: " + (key != null ? "Yes (length: " + key.length() + ")" : "No"));

            if (key == null || key.trim().isEmpty()) {
                System.err.println("⚠️ OPENAI_API_KEY is missing! AI will not work.");
                return;
            }

            System.out.println("📡 Building ChatModel...");
            ChatModel chatModel = OpenAiChatModel.builder()
                    .apiKey(key)
                    .modelName("gpt-4o-mini")
                    .timeout(java.time.Duration.ofSeconds(60)) // 60 second timeout
                    .logRequests(true)
                    .logResponses(true)
                    .build();
            System.out.println("✅ ChatModel built successfully");

            System.out.println("📡 Building EmbeddingModel...");
            EmbeddingModel embeddingModel = OpenAiEmbeddingModel.builder()
                    .apiKey(key)
                    .modelName("text-embedding-3-small")
                    .build();
            System.out.println("✅ EmbeddingModel built successfully");

            // Robust Path Handling for "rag_docs"
            String base = System.getProperty("user.dir");
            String docsPath = base + File.separator + "src" + File.separator + "Data" + File.separator + "rag_docs";
            System.out.println("📁 Looking for documents at: " + docsPath);

            // Ensure folder exists to prevent crash
            if (!Files.exists(Path.of(docsPath))) {
                System.err.println("⚠️ Data folder not found at: " + docsPath);
                new File(docsPath).mkdirs();
                System.out.println("📁 Created directory: " + docsPath);
            }

            System.out.println("📄 Loading documents...");
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(docsPath);
            
            if (documents.isEmpty()) {
                System.err.println("⚠️ No documents found in: " + docsPath);
                System.err.println("⚠️ AI will work but without knowledge base context.");
            } else {
                System.out.println("✅ Loaded " + documents.size() + " document(s) for RAG.");
            }

            System.out.println("💾 Creating embedding store...");
            EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

            System.out.println("📥 Building ingestor...");
            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .embeddingStore(embeddingStore)
                    .embeddingModel(embeddingModel)
                    .build();

            System.out.println("📥 Ingesting documents...");
            ingestor.ingest(documents);
            System.out.println("✅ Documents ingested");

            System.out.println("🔍 Building retriever...");
            EmbeddingStoreContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                    .embeddingStore(embeddingStore)
                    .embeddingModel(embeddingModel)
                    .maxResults(5)
                    .minScore(0.70)
                    .build();
            System.out.println("✅ Retriever built");

            System.out.println("🤖 Building AI assistant...");
            assistant = AiServices.builder(RagAssistant.class)
                    .chatModel(chatModel)
                    .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                    .contentRetriever(retriever)
                    .build();
            
            System.out.println("✅ AI Engine initialized successfully. Assistant is ready!");
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize AI Engine: " + e.getMessage());
            System.err.println("❌ Exception type: " + e.getClass().getName());
            if (e.getCause() != null) {
                System.err.println("❌ Cause: " + e.getCause().getMessage());
            }
            e.printStackTrace();
            assistant = null;
        }
    }

    public String ask(String question) {
        if (assistant == null) {
            System.err.println("❌ Assistant is null - AI Engine not initialized");
            return "AI Engine is not initialized. Check console for errors (API Key or Data Folder).";
        }
        if (question == null || question.trim().isEmpty()) {
            return "Please type a question.";
        }
        
        // Use ExecutorService with timeout to prevent hanging
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<String> future = executor.submit(() -> {
            try {
                System.out.println("🤖 Calling assistant.chat() with question: " + question.substring(0, Math.min(50, question.length())));
                String response = assistant.chat(question.trim());
                System.out.println("✅ Received response from assistant (length: " + (response != null ? response.length() : 0) + ")");
                return response;
            } catch (Exception e) {
                System.err.println("❌ Error in assistant.chat(): " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        });
        
        try {
            // Wait up to 60 seconds for response
            String response = future.get(60, TimeUnit.SECONDS);
            executor.shutdown();
            return response;
        } catch (TimeoutException e) {
            System.err.println("❌ Timeout: AI response took longer than 60 seconds");
            future.cancel(true);
            executor.shutdownNow();
            return "Sorry, the request timed out. Please check your internet connection and try again.";
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            System.err.println("❌ Error during AI chat: " + (cause != null ? cause.getMessage() : e.getMessage()));
            System.err.println("❌ Exception type: " + (cause != null ? cause.getClass().getName() : e.getClass().getName()));
            if (cause != null && cause.getCause() != null) {
                System.err.println("❌ Cause: " + cause.getCause().getMessage());
            }
            e.printStackTrace();
            executor.shutdown();
            String errorMsg = cause != null ? cause.getMessage() : e.getMessage();
            return "Sorry, I encountered an error: " + errorMsg + "\n\nPlease check:\n1. Your OpenAI API key is valid\n2. You have internet connection\n3. The console for more details";
        } catch (InterruptedException e) {
            System.err.println("❌ Thread interrupted: " + e.getMessage());
            future.cancel(true);
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            return "Sorry, the request was interrupted. Please try again.";
        }
    }
}