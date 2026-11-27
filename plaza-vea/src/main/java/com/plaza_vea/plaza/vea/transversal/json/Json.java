package com.plaza_vea.plaza.vea.transversal.json;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Lectura de las columnas {@code jsonb} (atributos, imagenes).
 *
 * <p>Usa Jackson, que ya viene en el classpath de spring-boot-starter-webmvc:
 * no es una dependencia nueva. Nunca escribe en la base.
 */
public final class Json {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Json() {
    }

    /** JSON mal formado o nulo -> mapa vacio, para no tumbar una lectura. */
    public static Map<String, Object> mapa(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            JsonNode nodo = MAPPER.readTree(json);
            if (!nodo.isObject()) {
                return Map.of();
            }
            Map<String, Object> resultado = new java.util.LinkedHashMap<>();
            nodo.fieldNames().forEachRemaining(campo ->
                    resultado.put(campo, valorLegible(nodo.get(campo))));
            return resultado;
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }

    /**
     * Imagenes como lista de URLs, preservando el orden del array.
     *
     <p>Soporta los dos formatos que existen en la base:
     {@code [{"url":"...","orden":1}]} y {@code ["..."]}.
     */
    public static List<String> urlsDeImagenes(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            JsonNode nodo = MAPPER.readTree(json);
            if (!nodo.isArray()) {
                return List.of();
            }
            List<String> urls = new ArrayList<>();
            for (JsonNode item : nodo) {
                if (item.isTextual()) {
                    urls.add(item.asText());
                } else if (item.isObject() && item.has("url")) {
                    urls.add(item.get("url").asText());
                }
            }
            return urls;
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    private static Object valorLegible(JsonNode nodo) {
        if (nodo.isTextual()) {
            return nodo.asText();
        }
        if (nodo.isNumber()) {
            return nodo.numberValue();
        }
        if (nodo.isBoolean()) {
            return nodo.asBoolean();
        }
        if (nodo.isNull()) {
            return null;
        }
        return nodo.toString();
    }
}
