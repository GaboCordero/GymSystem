package com.gymsystem.gymsystem.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class StorageConfig {

    @Value("${firebase.json.path}")
    private String jsonPath;

    @Value("${firebase.json.file}")
    private String jsonFile;

    @Bean
    @Lazy
    public Storage storage() throws IOException {

        Path ruta = Path.of(jsonPath, jsonFile);

        if (!Files.isRegularFile(ruta)) {
            ruta = Path.of("src", "main", "resources",
                    jsonPath, jsonFile);
        }

        try (InputStream inputStream = Files.newInputStream(ruta)) {

            GoogleCredentials credentials
                    = GoogleCredentials.fromStream(inputStream);

            return StorageOptions.newBuilder()
                    .setCredentials(credentials)
                    .build()
                    .getService();
        }
    }
}
