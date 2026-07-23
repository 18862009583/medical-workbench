package com.shengde.service;

import com.shengde.dto.MaterialResponse;
import com.shengde.entity.Material;
import com.shengde.entity.MaterialStatus;
import com.shengde.entity.MaterialType;
import com.shengde.repository.CaseRepository;
import com.shengde.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private static final Logger log = LoggerFactory.getLogger(MaterialService.class);

    private final MaterialRepository materialRepository;
    private final CaseRepository caseRepository;

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    private static final Map<String, MaterialType> EXT_TO_TYPE = Map.of(
            "jpg", MaterialType.IMAGE, "jpeg", MaterialType.IMAGE, "png", MaterialType.IMAGE, "gif", MaterialType.IMAGE,
            "dcm", MaterialType.DICOM,
            "stl", MaterialType.STL, "obj", MaterialType.STL, "glb", MaterialType.STL, "gltf", MaterialType.STL
    );

    public Page<MaterialResponse> listByCase(Long caseId, String type, String status, int page, int size) {
        MaterialType mt = (type != null && !type.isBlank()) ? MaterialType.valueOf(type) : null;
        MaterialStatus ms = (status != null && !status.isBlank()) ? MaterialStatus.valueOf(status) : null;
        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return materialRepository.findByCaseIdWithFilters(caseId, mt, ms, pr)
                .map(MaterialResponse::from);
    }

    public MaterialResponse get(Long id) {
        Material m = materialRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("素材不存在"));
        return MaterialResponse.from(m);
    }

    public List<MaterialResponse> upload(Long caseId, List<MultipartFile> files, String name, String source) {
        if (!caseRepository.existsById(caseId)) {
            throw new IllegalArgumentException("病例不存在");
        }

        List<MaterialResponse> results = new ArrayList<>();
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("无法创建上传目录: " + uploadPath, e);
        }

        for (MultipartFile file : files) {
            String originalName = file.getOriginalFilename();
            String ext = getExtension(originalName);
            MaterialType type = EXT_TO_TYPE.getOrDefault(ext.toLowerCase(), MaterialType.IMAGE);

            String storedName = UUID.randomUUID() + "." + ext;
            Path targetPath = uploadPath.resolve(storedName);

            try {
                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                Material errorMat = createErrorMaterial(caseId, originalName, type, source, "文件保存失败: " + e.getMessage());
                materialRepository.save(errorMat);
                results.add(MaterialResponse.from(errorMat));
                continue;
            }

            Material m = new Material();
            m.setCaseId(caseId);
            m.setType(type);
            m.setName(name != null && !name.isBlank() ? name : originalName);
            m.setFilePath(targetPath.toString());
            m.setFileSize(file.getSize());
            m.setSource(source);
            m.setStatus(MaterialStatus.AVAILABLE);
            m = materialRepository.save(m);
            results.add(MaterialResponse.from(m));
        }
        return results;
    }

    public MaterialResponse update(Long id, String tags, String notes, String reviewConclusion, String status) {
        Material m = materialRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("素材不存在"));
        if (tags != null) m.setTags(tags);
        if (notes != null) m.setNotes(notes);
        if (reviewConclusion != null) m.setReviewConclusion(reviewConclusion);
        if (status != null) m.setStatus(MaterialStatus.valueOf(status));
        m = materialRepository.save(m);
        return MaterialResponse.from(m);
    }

    public void delete(Long id) {
        Material m = materialRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("素材不存在"));
        try {
            if (m.getFilePath() != null) {
                Files.deleteIfExists(Paths.get(m.getFilePath()));
            }
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", m.getFilePath(), e);
        }
        materialRepository.deleteById(id);
    }

    private Material createErrorMaterial(Long caseId, String name, MaterialType type, String source, String errorMsg) {
        Material m = new Material();
        m.setCaseId(caseId);
        m.setType(type);
        m.setName(name);
        m.setSource(source);
        m.setStatus(MaterialStatus.ERROR);
        m.setNotes(errorMsg);
        return m;
    }

    private String getExtension(String filename) {
        if (filename == null) return "bin";
        int i = filename.lastIndexOf('.');
        return i >= 0 ? filename.substring(i + 1) : "bin";
    }

    @lombok.Data
    public static class UpdateRequest {
        private String tags;
        private String notes;
        private String reviewConclusion;
        private String status;
    }
}
