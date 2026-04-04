package com.boaglio.springai_mongodb;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    private final int TOP_K = 5;
    private final double SIMILARITY_THRESHOLD=0.7;


    public RagService(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
    }

    public void ingest(List<String> texts) {
        var docs = texts.stream()
            .map(t -> new Document(t, Map.of("source", "manual")))
            .toList();
        vectorStore.add(docs);
    }

    public List<Document> search(String query) {
        return vectorStore.similaritySearch(
            SearchRequest.builder()
                .query(query)
                .topK(TOP_K)
                .similarityThreshold(SIMILARITY_THRESHOLD)
                .build()
        );
    }

    public String ask(String question) {
        var context = search(question).stream()
            .map(Document::getText)
            .collect(Collectors.joining("\n---\n"));

        return chatClient.prompt()
            .system("Use only the context below to answer.\n\nContext:\n" + context)
            .user(question)
            .call()
            .content();
    }

    public String askSemQuery(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

}