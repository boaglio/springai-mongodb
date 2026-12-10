package com.boaglio.springai_mongodb;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Accepts {@code idioma=pt} as well as {@code idioma=PT}. Spring's default enum
 * binding is case-sensitive, so the lowercase form people actually type in a URL
 * would otherwise come back as a 400. An unknown value is still rejected.
 */
@Component
public class IdiomaConverter implements Converter<String, Idioma> {

    @Override
    public Idioma convert(String source) {
        var valor = source.trim();
        return valor.isEmpty() ? Idioma.PT : Idioma.valueOf(valor.toUpperCase(Locale.ROOT));
    }
}
