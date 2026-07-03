package com.testmu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class EnvLoader {
    public static void load() {
        try (Stream<String> lines = Files.lines(Paths.get(".env"))) {
            lines.filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .forEach(line -> {
                        String[] parts = line.split("=", 2);
                        if (parts.length == 2) {
                            String key = parts[0].trim();
                            String value = parts[1].trim();
                            if (!value.isEmpty()) {
                                System.setProperty(key, value);
                            }
                        }
                    });
        } catch (IOException e) {
            // .env file not found, fall back to system environment
        }
    }
}
