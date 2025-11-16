# RAG Spring Boot Demo

This project is a ready-to-run Spring Boot example demonstrating a local RAG setup:
- Python SentenceTransformers embedding service at http://localhost:5005/embed
- PostgreSQL + pgvector
- Ollama (llama3) for generation at http://localhost:11434

How to run:
1. Ensure PostgreSQL `ragdb` exists and `vector` extension is enabled.
2. Create table:
   CREATE TABLE documents (id SERIAL PRIMARY KEY, document_name TEXT, chunk_index INTEGER, content TEXT, embedding VECTOR(384));
3. Start Python embed service (see embed_service.py from previous steps).
4. Start Ollama: `ollama serve` and ensure llama3 model is pulled.
5. Build & run:
   mvn clean package -DskipTests
   java -jar target/rag-ai-service-1.0.0.jar
6. Upload a file:
   curl -F "file=@/path/to/doc.txt" http://localhost:8080/upload
7. Ask:
   curl -X POST http://localhost:8080/ask -H "Content-Type: application/json" -d '{"query":"..."}'

