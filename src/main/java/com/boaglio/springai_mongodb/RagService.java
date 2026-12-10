package com.boaglio.springai_mongodb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    private final int TOP_K = 5;
    private final double SIMILARITY_THRESHOLD=0.7;

    // Chapters run from a couple of lines to several pages, so they are split into
    // passages small enough to stay on topic but large enough to hold whole
    // sentences. The overlap keeps an answer from being cut in half at a boundary.
    private final TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(400)
            .withChunkOverlap(80)
            .build();

    public RagService(VectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder.build();
    }

    public void ingest(List<Document> documents) {
        var chunks = splitter.apply(documents);
        log.info("Split {} chapters into {} chunks", documents.size(), chunks.size());
        vectorStore.add(chunks);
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

    public String ask(String question, Idioma idioma) {
        var context = search(question).stream()
            .map(Document::getText)
            .collect(Collectors.joining("\n---\n"));

        return chatClient.prompt()
            .system("Use only the context below to answer. " + idioma.instrucao()
                    + "\n\nContext:\n" + context)
            .user(question)
            .call()
            .content();
    }

    public String askSemQuery(String question, Idioma idioma) {

        return chatClient.prompt()
                .system(idioma.instrucao())
                .user(question)
                .call()
                .content();
    }

}
