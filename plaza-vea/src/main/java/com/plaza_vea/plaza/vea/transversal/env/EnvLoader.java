package com.plaza_vea.plaza.vea.transversal.env;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga el archivo .env del directorio de trabajo como propiedades del sistema.
 *
 * <p>Reglas:
 * <ul>
 *   <li>Nunca pisa una variable ya definida en el entorno: el entorno gana.</li>
 *   <li>Si no existe .env, no falla: la aplicacion arranca con lo que ya tenga el entorno.</li>
 *   <li>Soporta {@code export KEY=VALUE}, comentarios con {@code #} y valores entre comillas.</li>
 * </ul>
 *
 * <p>Las contrasenas viven unicamente en .env (ignorado por Git). Este codigo solo las
 * mueve al entorno de la JVM: no las imprime ni las guarda en otro sitio.
 */
public final class EnvLoader {

    private EnvLoader() {
    }

    public static void load() {
        for (Path candidate : candidates()) {
            if (Files.isRegularFile(candidate)) {
                apply(candidate);
                return;
            }
        }
    }

    private static Path[] candidates() {
        return new Path[] {
            Paths.get(".env"),
            Paths.get("plaza-vea", ".env"),
            Paths.get("..", ".env")
        };
    }

    private static void apply(Path file) {
        Map<String, String> parsed = new HashMap<>();
        try {
            for (String raw : Files.readAllLines(file)) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("export ")) {
                    line = line.substring(7).trim();
                }
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String value = stripQuotes(line.substring(eq + 1).trim());
                if (!key.isEmpty()) {
                    parsed.put(key, value);
                }
            }
        } catch (IOException e) {
            // Sin .env no hay nada que cargar: se arranca con el entorno actual.
            return;
        }

        parsed.forEach((key, value) -> {
            if (System.getProperty(key) == null && getenv(key) == null) {
                System.setProperty(key, value);
            }
        });
    }

    private static String getenv(String key) {
        try {
            return System.getenv(key);
        } catch (SecurityException e) {
            return null;
        }
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
