package com.boaglio.springai_mongodb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Component
public class DataIngestionRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataIngestionRunner.class);

    private final RagService ragService;

    public DataIngestionRunner(RagService ragService) {
        this.ragService = ragService;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        var resource = new ClassPathResource("texto.txt");

        if (!resource.exists()) {
            log.warn("text.txt not found in classpath — skipping ingestion");
            return;
        }

        var content = resource.getContentAsString(StandardCharsets.UTF_8);

        // Split on blank lines so each paragraph becomes a separate Document
        List<String> chunks = Arrays.stream(content.split("\\n"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();

        log.info("Ingesting {} chunks from text.txt", chunks.size());
        ragService.ingest(chunks);
        log.info("Ingestion complete");
    }
}