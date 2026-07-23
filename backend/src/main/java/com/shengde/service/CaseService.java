package com.shengde.service;

import com.shengde.dto.CaseResponse;
import com.shengde.dto.CreateCaseRequest;
import com.shengde.entity.Case;
import com.shengde.entity.Material;
import com.shengde.repository.CaseRepository;
import com.shengde.repository.MaterialRepository;
import com.shengde.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CaseService {

    private static final Logger log = LoggerFactory.getLogger(CaseService.class);

    private final CaseRepository caseRepository;
    private final ProjectRepository projectRepository;
    private final MaterialRepository materialRepository;

    public Page<CaseResponse> listByProject(Long projectId, int page, int size) {
        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("项目不存在");
        }
        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        return caseRepository.findByProjectId(projectId, pr)
                .map(c -> CaseResponse.from(c, materialRepository.countByCaseId(c.getId())));
    }

    public CaseResponse get(Long id) {
        Case c = caseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("病例不存在"));
        return CaseResponse.from(c, materialRepository.countByCaseId(c.getId()));
    }

    public CaseResponse create(Long projectId, CreateCaseRequest req) {
        if (!projectRepository.existsById(projectId)) {
            throw new IllegalArgumentException("项目不存在");
        }
        Case c = new Case();
        c.setProjectId(projectId);
        c.setName(req.getName());
        c.setDescription(req.getDescription());
        c.setStatus("DRAFT");
        c = caseRepository.save(c);
        return CaseResponse.from(c, 0L);
    }

    public CaseResponse update(Long id, CreateCaseRequest req) {
        Case c = caseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("病例不存在"));
        c.setName(req.getName());
        c.setDescription(req.getDescription());
        if (req.getStatus() != null) c.setStatus(req.getStatus());
        c = caseRepository.save(c);
        return CaseResponse.from(c, materialRepository.countByCaseId(c.getId()));
    }

    public void delete(Long id) {
        if (!caseRepository.existsById(id)) {
            throw new IllegalArgumentException("病例不存在");
        }
        // Cascade: delete all materials in this case first
        List<Material> materials = materialRepository.findByCaseId(id);
        for (Material m : materials) {
            deleteMaterialFile(m);
            materialRepository.delete(m);
        }
        caseRepository.deleteById(id);
        log.info("Deleted case {} with {} materials", id, materials.size());
    }

    private void deleteMaterialFile(Material m) {
        if (m.getFilePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(m.getFilePath()));
            } catch (IOException e) {
                log.warn("Failed to delete file: {}", m.getFilePath(), e);
            }
        }
    }
}
