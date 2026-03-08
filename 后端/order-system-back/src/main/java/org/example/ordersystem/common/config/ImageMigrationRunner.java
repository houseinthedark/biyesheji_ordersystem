package org.example.ordersystem.common.config;

import org.example.ordersystem.service.ImageMigrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ImageMigrationRunner implements CommandLineRunner {
    @Value("${app.image-migration.auto-run:false}")
    private boolean autoRun;

    @Autowired
    private ImageMigrationService imageMigrationService;

    @Override
    public void run(String... args) {
        if (!autoRun) return;
        imageMigrationService.migrateAll();
    }
}
