package com.example.file;

import com.example.file.service.FilesStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
@RequiredArgsConstructor
public class FileServiceApplication implements CommandLineRunner {

    private final FilesStorageService storageService;

    public static void main(String[] args) {
        SpringApplication.run(FileServiceApplication.class, args);
    }

    @Override
    public void run(String... args) {
        storageService.init();
    }
}


