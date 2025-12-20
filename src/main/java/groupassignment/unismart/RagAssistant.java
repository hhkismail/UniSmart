package groupassignment.unismart;

import dev.langchain4j.service.SystemMessage;

public interface RagAssistant {

    @SystemMessage("""
            You are UniSmart AI assistant.
            Use ONLY the provided knowledge base context to answer.
            If the answer is not in the knowledge base, say you don't know and suggest checking Documents.
            Keep answers clear and helpful for university students.
            """)
    String chat(String message);
}
