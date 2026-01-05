package com.example.demo.controller;

import com.example.demo.entity.Service;
import com.example.demo.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(origins = "http://localhost:3000")
public class Servicecontroller {

    @Autowired
    private ServiceRepository serviceRepository;

    private final String UPLOAD_DIR = "uploads";

    @GetMapping
    public List<Service> getAllServices() {
        return serviceRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Service> addService(
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("image") MultipartFile imageFile) throws IOException {

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

        String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
        Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

        Service service = new Service();
        service.setName(name);
        service.setCategory(category);
        service.setImageName(fileName);
        serviceRepository.save(service);

        return ResponseEntity.ok(service);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) throws IOException {
        Service service = serviceRepository.findById(id).orElseThrow();
        Path filePath = Paths.get(UPLOAD_DIR).resolve(service.getImageName());
        Files.deleteIfExists(filePath);
        serviceRepository.delete(service);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Service> updateService(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) throws IOException {

        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found with id: " + id));

        service.setName(name);
        service.setCategory(category);

        if (imageFile != null && !imageFile.isEmpty()) {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

            // Delete old image
            Path oldFile = uploadPath.resolve(service.getImageName());
            if (Files.exists(oldFile)) Files.delete(oldFile);

            // Save new image
            String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            service.setImageName(fileName);
        }

        serviceRepository.save(service);
        return ResponseEntity.ok(service);
    }
}
