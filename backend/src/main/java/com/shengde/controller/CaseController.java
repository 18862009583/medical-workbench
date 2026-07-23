package com.shengde.controller;

import com.shengde.common.Result;
import com.shengde.dto.CaseResponse;
import com.shengde.dto.CreateCaseRequest;
import com.shengde.service.CaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CaseController {

    private final CaseService caseService;

    @GetMapping("/api/v1/projects/{projectId}/cases")
    public Result<Page<CaseResponse>> list(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(caseService.listByProject(projectId, page, size));
    }

    @PostMapping("/api/v1/projects/{projectId}/cases")
    public Result<CaseResponse> create(@PathVariable Long projectId, @RequestBody CreateCaseRequest req) {
        return Result.ok(caseService.create(projectId, req));
    }

    @GetMapping("/api/v1/cases/{id}")
    public Result<CaseResponse> get(@PathVariable Long id) {
        return Result.ok(caseService.get(id));
    }

    @PutMapping("/api/v1/cases/{id}")
    public Result<CaseResponse> update(@PathVariable Long id, @RequestBody CreateCaseRequest req) {
        return Result.ok(caseService.update(id, req));
    }

    @DeleteMapping("/api/v1/cases/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        caseService.delete(id);
        return Result.ok();
    }
}
