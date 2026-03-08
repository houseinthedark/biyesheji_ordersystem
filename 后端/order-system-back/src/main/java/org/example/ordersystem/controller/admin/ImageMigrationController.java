package org.example.ordersystem.controller.admin;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.service.ImageMigrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/system/image-migration")
@RequireAdmin
public class ImageMigrationController {
    @Autowired
    private ImageMigrationService imageMigrationService;

    @PostMapping("/run")
    public Result<Map<String, Object>> run() {
        return Result.success(imageMigrationService.migrateAll());
    }
}
