# UniSmart — AI-Powered University Assistant

> Built by a team of 5 at Taylor's University | Advanced Programming Module | 2025

UniSmart is a full-stack desktop application that gives university students intelligent, verified access to university information through an AI chat assistant and document management system. Students can ask questions and receive answers grounded in real uploaded university documents, with source citations shown for every response.

---

## Features

**Student Portal**
- AI Chat Assistant powered by Retrieval-Augmented Generation (RAG) — answers questions based on real university documents with source citations
- Document browser — search, view, and download university PDFs
- Blog system — read and post community content
- Quick access buttons for common queries (Visa Requirements, IT & LMS, Campus Facilities)
- Account settings and personal profile management

**Admin Portal**
- Dashboard with live analytics — active users over time, student vs active student comparison, blog contributor distribution
- Document management — upload, edit, and delete university documents
- Blog moderation — view and remove posts
- Role-based access control separating student and admin functionality

---

## Tech Stack

| Technology | Purpose |
|------------|---------|
| Java JDK 17 | Core application language |
| JavaFX + FXML | Desktop GUI and scene management |
| LangChain4j | RAG pipeline and AI integration |
| Vector Store | Document embedding and semantic search |
| Ollama / OpenAI API | Large language model backend |
| IntelliJ IDEA + Maven | Development environment and build tool |
| Scene Builder | Visual FXML layout design |

---

## Architecture

UniSmart follows an MVC (Model-View-Controller) architecture with a dedicated service layer:

```
View Layer       →  JavaFX UI, FXML screens, AI Chat interface, Admin Panel
Controller Layer →  Query Controller, Search Controller, Admin Controller
Model Layer      →  AI Engine (LangChain4j + RAG), Knowledge Base, Local Storage
```

This separation ensures UI, business logic, and data handling remain fully independent and maintainable.

---

## How the RAG AI Works

1. Admin uploads university PDF documents through the admin panel
2. Documents are chunked and converted into vector embeddings stored in a local vector store
3. When a student asks a question, the system retrieves the most relevant document chunks
4. The LLM generates a response grounded only in those retrieved chunks
5. The source document is displayed alongside the answer so students can verify the information

This approach prevents hallucination — the AI only answers based on what is actually in the uploaded documents.

---

## Getting Started

### Prerequisites

- Java JDK 17
- IntelliJ IDEA
- JavaFX configured in IntelliJ
- Internet connection (for AI features)
- OpenAI API key or local Ollama setup

### Setup

1. Clone the repository
```bash
git clone https://github.com/hhkismail/UniSmart.git
```

2. Open the project in IntelliJ IDEA

3. Copy the example config file and add your API key
```bash
cp src/main/resources/config.properties.example src/main/resources/config.properties
```

4. Add your OpenAI API key to `config.properties`
```
OPENAI_API_KEY=your_openai_api_key_here
```

5. Run the `UniSmartApp` main class from IntelliJ

### Demo Credentials

| Role | Credential | Value |
|------|-----------|-------|
| Student | ID | 03100 |
| Student | Password | pass3100 |
| Admin | Email | hammas@test.com |
| Admin | Password | 1234 |

---

## My Contributions

This was a group project with 5 members. My personal contributions included:

- RAG AI chat system — building the pipeline that connects user queries to document retrieval and LLM response generation
- AI source citation panel — displaying the source document alongside every AI response to prevent hallucination
- MVC architecture design and service layer structure
- Integration of LangChain4j with the JavaFX frontend
- Admin dashboard analytics and document management system

---

## Team

Built by a team of 5 students in Section 6, Taylor's University:
- Ismail Hakeem
- Osama Suliman Khaled
- Ajwad Kodakkadan
- Hammas Abdullah Nasser Dawman
- Fong Zi Yong Dominic

---

## Module

ITS66704 Advanced Programming — Taylor's University, September 2025
