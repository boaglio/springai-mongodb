package com.boaglio.springai_mongodb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class DataIngestionRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataIngestionRunner.class);

    // texto.txt is hard-wrapped at ~95 columns and has no blank lines at all, so a
    // line is not a paragraph. Splitting on newlines produced ~4700 mid-sentence
    // fragments, which is why a bare chapter heading could outrank the prose that
    // actually answers the question. Chapter headings are the only real structure.
    private static final Pattern CAPITULO = Pattern.compile("^CAPÍTULO\\b.*");

    private static final String TITULO = "Dom Casmurro";

    private final RagService ragService;

    public DataIngestionRunner(RagService ragService) {
        this.ragService = ragService;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        var resource = new ClassPathResource("texto.txt");

        if (!resource.exists()) {
            log.warn("texto.txt not found in classpath — skipping ingestion");
            return;
        }

        var content = resource.getContentAsString(StandardCharsets.UTF_8);
        var capitulos = lerCapitulos(content);

        log.info("Reconstructed {} chapters from texto.txt", capitulos.size());
        ragService.ingest(capitulos);
        log.info("Ingestion complete");
    }

    /**
     * Rebuilds one Document per chapter, unwrapping the hard-wrapped lines back into
     * continuous prose so each chunk carries whole sentences. The heading is kept at
     * the top of the body as well as in the metadata, so a retrieved chunk still
     * says which chapter it came from.
     */
    private List<Document> lerCapitulos(String content) {
        var capitulos = new ArrayList<Document>();
        var capitulo = TITULO;
        var corpo = new StringBuilder();

        for (var linha : content.split("\\R")) {
            var texto = linha.trim();
            if (texto.isBlank()) {
                continue;
            }

            if (CAPITULO.matcher(texto).matches()) {
                adicionar(capitulos, capitulo, corpo);
                capitulo = texto;
                corpo.setLength(0);
            } else {
                if (corpo.length() > 0) {
                    corpo.append(' ');
                }
                corpo.append(texto);
            }
        }
        adicionar(capitulos, capitulo, corpo);

        return capitulos;
    }

    private void adicionar(List<Document> capitulos, String capitulo, StringBuilder corpo) {
        if (corpo.length() == 0) {
            return;
        }
        capitulos.add(new Document(
                capitulo + "\n\n" + corpo,
                Map.of("source", "texto.txt", "capitulo", capitulo)));
    }
}
