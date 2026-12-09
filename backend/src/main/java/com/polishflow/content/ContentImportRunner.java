package com.polishflow.content;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Runs the import once when the application has started (after Flyway has
 * created the tables). Can be switched off with CONTENT_IMPORT_ON_STARTUP=false.
 */
@Component
@ConditionalOnProperty(name = "app.content.import-on-startup", havingValue = "true")
public class ContentImportRunner implements ApplicationRunner {

    private final ContentImporter contentImporter;

    public ContentImportRunner(ContentImporter contentImporter) {
        this.contentImporter = contentImporter;
    }

    @Override
    public void run(ApplicationArguments args) {
        contentImporter.importContent();
    }
}
