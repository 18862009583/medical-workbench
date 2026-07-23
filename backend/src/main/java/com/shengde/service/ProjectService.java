package com.shengde.service;

import com.shengde.dto.CreateProjectRequest;
import com.shengde.dto.ProjectResponse;
import com.shengde.entity.Case;
import com.shengde.entity.Project;
import com.shengde.repository.CaseRepository;
import com.shengde.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projectRepository;
    private final CaseRepository caseRepository;
    private final CaseService caseService;

    public Page<ProjectResponse> list(int page, int size, String keyword) {
        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Project> projects = (keyword != null && !keyword.isBlank())
                ? projectRepository.search(keyword, pr)
                : projectRepository.findAll(pr);
        return projects.map(this::toResponse);
    }

    public ProjectResponse get(Long id) {
        Project p = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("项目不存在"));
        return toResponse(p);
    }

    public ProjectResponse create(CreateProjectRequest req) {
        Project p = new Project();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setStatus("ACTIVE");
        p = projectRepository.save(p);
        return toResponse(p);
    }

    public ProjectResponse update(Long id, CreateProjectRequest req) {
        Project p = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("项目不存在"));
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p = projectRepository.save(p);
        return toResponse(p);
    }

    public void delete(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new IllegalArgumentException("项目不存在");
        }
        // Cascade: delete all cases (which will cascade-delete their materials)
        List<Case> cases = caseRepository.findByProjectId(id);
        for (Case c : cases) {
            caseService.delete(c.getId());
        }
        projectRepository.deleteById(id);
        log.info("Deleted project {} with {} cases", id, cases.size());
    }

    private ProjectResponse toResponse(Project p) {
        long count = caseRepository.countByProjectId(p.getId());
        return ProjectResponse.from(p, count);
    }
}
