package com.shengde.controller;

import com.shengde.common.Result;
import com.shengde.dto.MaterialResponse;
import com.shengde.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Paths;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping("/api/v1/cases/{caseId}/materials")
    public Result<Page<MaterialResponse>> list(
            @PathVariable Long caseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        return Result.ok(materialService.listByCase(caseId, type, status, page, size));
    }

    @PostMapping(value = "/api/v1/cases/{caseId}/materials/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<List<MaterialResponse>> upload(
            @PathVariable Long caseId,
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String source) {
        return Result.ok(materialService.upload(caseId, files, name, source));
    }

    @GetMapping("/api/v1/materials/{id}")
    public Result<MaterialResponse> get(@PathVariable Long id) {
        return Result.ok(materialService.get(id));
    }

    @PutMapping("/api/v1/materials/{id}")
    public Result<MaterialResponse> update(@PathVariable Long id, @RequestBody MaterialService.UpdateRequest req) {
        return Result.ok(materialService.update(id, req.getTags(), req.getNotes(), req.getReviewConclusion(), req.getStatus()));
    }

    @DeleteMapping("/api/v1/materials/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        materialService.delete(id);
        return Result.ok();
    }

    @GetMapping("/api/v1/materials/{id}/file")
    public ResponseEntity<Resource> getFile(@PathVariable Long id) {
        MaterialResponse mat = materialService.get(id);
        String filePath = mat.getFilePath();
        if (filePath == null) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(Paths.get(filePath));
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        String contentType = switch (mat.getType()) {
            case "STL" -> "application/sla";
            case "DICOM" -> "application/dicom";
            default -> "application/octet-stream";
        };
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + mat.getName() + "\"")
                .body(resource);
    }
}
