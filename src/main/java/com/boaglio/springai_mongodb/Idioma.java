package com.boaglio.springai_mongodb;

/**
 * Language of the generated answer. Portuguese is the default: the corpus is in
 * Portuguese, and a small model left to its own devices tends to drift into the
 * language of its instructions.
 */
public enum Idioma {

    PT("Responda sempre em português do Brasil, mesmo que a pergunta esteja em outro idioma."),
    EN("Always answer in English, even if the question or the context is in another language.");

    private final String instrucao;

    Idioma(String instrucao) {
        this.instrucao = instrucao;
    }

    public String instrucao() {
        return this.instrucao;
    }
}
