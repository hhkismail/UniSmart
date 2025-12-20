module groupassignment.unismart {
    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // LangChain4j Standard Module Names
    requires langchain4j;
    requires langchain4j.core;
    requires langchain4j.open.ai;
    requires langchain4j.easy.rag;

    // Utilities
    requires java.net.http;
    requires java.sql;
    requires org.slf4j;
    requires org.apache.logging.log4j;
    requires com.fasterxml.jackson.core; // needed if assistant is null
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.annotation;
    requires org.apache.pdfbox; // PDF text extraction

    // Exports/Opens
    opens groupassignment.unismart to javafx.fxml, javafx.graphics, com.fasterxml.jackson.databind;
    exports groupassignment.unismart;
}