package com.example.file.controller;

import com.example.file.message.ResponseMessage;
import com.example.file.model.FileInfo;
import com.example.file.service.FilesStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@CrossOrigin("*")
public class FilesController {

    private final FilesStorageService storageService;

    @PostMapping("/upload")
    public ResponseEntity<ResponseMessage> upload(@RequestParam("file") MultipartFile file) {
        try {
            storageService.save(file);
            return ResponseEntity.ok(new ResponseMessage(
                    "Uploaded: " + file.getOriginalFilename()));
        } catch (Exception e) {
            return ResponseEntity.status(417)
                    .body(new ResponseMessage("Upload failed: " + e.getMessage()));
        }
    }

    @GetMapping("/files")
    public List<FileInfo> listFiles() {
        return storageService.loadAll()
                .map(path -> new FileInfo(
                        path.getFileName().toString(),
                        MvcUriComponentsBuilder.fromMethodName(
                                FilesController.class,
                                "getFile",
                                path.getFileName().toString()
                        ).build().toString()
                ))
                .collect(Collectors.toList());
    }

    @GetMapping("/files/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        Resource file = storageService.load(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(file);
    }

    @DeleteMapping("/files/{filename}")
    public ResponseEntity<ResponseMessage> delete(@PathVariable String filename) {
        if (storageService.delete(filename)) {
            return ResponseEntity.ok(new ResponseMessage("Deleted: " + filename));
        }
        return ResponseEntity.status(404)
                .body(new ResponseMessage("File not found"));
    }
}
