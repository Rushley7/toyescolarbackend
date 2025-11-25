package cl.toysescolar.backend.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/assets")
public class AssetsController {
    @Value("${uploads.images.dir:uploads/images}")
    private String uploadsDir;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<java.util.Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Archivo vacío"));
            }
            long max = 50L * 1024 * 1024;
            if (file.getSize() > max) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Archivo demasiado grande"));
            }
            String ct = String.valueOf(file.getContentType()).toLowerCase();
            if (!ct.equals("image/png")) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Solo se permiten imágenes PNG"));
            }
            String original = java.util.Optional.ofNullable(file.getOriginalFilename()).orElse("imagen.png");
            String safe = original.replaceAll("\\s+", "-").replaceAll("[^a-zA-Z0-9\\-_.]", "");
            if (!safe.toLowerCase().endsWith(".png")) {
                int d = safe.lastIndexOf('.');
                safe = (d > 0 ? safe.substring(0, d) : safe) + ".png";
            }
            Path dir = Paths.get(uploadsDir);
            Files.createDirectories(dir);
            Path target = dir.resolve(safe);
            int i = 1;
            while (Files.exists(target)) {
                String n = safe.substring(0, safe.lastIndexOf('.'));
                target = dir.resolve(n + "-" + i + ".png");
                i++;
            }
            Files.copy(file.getInputStream(), target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            String filename = target.getFileName().toString();
            String imageUrl = "/Images/" + filename;
            return ResponseEntity.ok(java.util.Map.of(
                    "imageUrl", imageUrl
            ));
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of("error", "No se pudo guardar el archivo"));
        }
    }
}