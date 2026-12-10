package com.boaglio.springai_mongodb;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class QueryAPI {

    private final RagService ragService;

    public QueryAPI(RagService ragService) {
        this.ragService = ragService;
    }


    @GetMapping("/api/ollama-responde")
    public String ollama(
            @Schema(example = "olhos de ressaca") @RequestParam String pergunta,
            @Schema(description = "Idioma da resposta") @RequestParam(defaultValue = "PT") Idioma idioma
    ) {

        return ragService.askSemQuery(pergunta, idioma);

    }

    @GetMapping("/api/machado-de-assis-responde")
    public String machadoDeAssis(
            @Schema(example = "olhos de ressaca") @RequestParam String pergunta,
            @Schema(description = "Idioma da resposta") @RequestParam(defaultValue = "PT") Idioma idioma
    ) {

        return ragService.ask(pergunta, idioma);

    }

    @GetMapping("/api/debug/machado-de-assis-responde")
    public List<Document> debug(
            @Schema(example = "olhos de ressaca")  @RequestParam String pergunta
    ) {

        return ragService.search(pergunta);

    }

}
