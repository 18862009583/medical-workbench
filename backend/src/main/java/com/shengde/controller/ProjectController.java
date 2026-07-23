package com.shengde.controller;

import com.shengde.common.Result;
import com.shengde.dto.CreateProjectRequest;
import com.shengde.dto.ProjectResponse;
import com.shengde.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public Result<Page<ProjectResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.ok(projectService.list(page, size, keyword));
    }

    @GetMapping("/{id}")
    public Result<ProjectResponse> get(@PathVariable Long id) {
        return Result.ok(projectService.get(id));
    }

    @PostMapping
    public Result<ProjectResponse> create(@RequestBody CreateProjectRequest req) {
        return Result.ok(projectService.create(req));
    }

    @PutMapping("/{id}")
    public Result<ProjectResponse> update(@PathVariable Long id, @RequestBody CreateProjectRequest req) {
        return Result.ok(projectService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return Result.ok();
    }
}
