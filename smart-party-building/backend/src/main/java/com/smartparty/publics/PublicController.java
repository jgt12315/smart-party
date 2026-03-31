package com.smartparty.publics;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api") // Changed to /api to support /upload and /public/files
public class PublicController {
    @Value("${upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is empty"));
        }

        try {
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            
            String newFilename = UUID.randomUUID().toString() + ext;
            Path path = Paths.get(uploadPath, newFilename);
            Files.write(path, file.getBytes());

            String url = "/api/public/files/" + newFilename;
            
            return ResponseEntity.ok(Map.of(
                "name", originalFilename,
                "url", url,
                "size", file.getSize(),
                "type", file.getContentType()
            ));

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Upload failed: " + e.getMessage()));
        }
    }

    @GetMapping(value = "/public/files/{name:.+}")
    public ResponseEntity<?> file(@PathVariable("name") String name) {
        File f = new File(uploadPath, name);
        if (!f.exists()) return ResponseEntity.notFound().build();
        String lower = name.toLowerCase();
        MediaType mt = MediaType.APPLICATION_OCTET_STREAM;
        String disposition = "attachment";
        if (lower.endsWith(".png")) { mt = MediaType.IMAGE_PNG; disposition = "inline"; }
        else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) { mt = MediaType.IMAGE_JPEG; disposition = "inline"; }
        else if (lower.endsWith(".pdf")) { mt = MediaType.APPLICATION_PDF; disposition = "inline"; }
        else if (lower.endsWith(".doc")) { mt = MediaType.parseMediaType("application/msword"); }
        else if (lower.endsWith(".docx")) { mt = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"); }
        return ResponseEntity.ok()
                .contentType(mt)
                .header("Content-Disposition", disposition + "; filename=\"" + name + "\"")
                .body(new FileSystemResource(f));
    }
}
