package com.shengde.controller;

import com.shengde.common.Result;
import com.shengde.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class StatsController {

    private final ProjectRepository projectRepo;
    private final CaseRepository caseRepo;
    private final MaterialRepository materialRepo;

    @GetMapping("/api/v1/stats")
    public Result<Map<String, Long>> stats() {
        return Result.ok(Map.of(
                "projects", projectRepo.count(),
                "cases", caseRepo.count(),
                "materials", materialRepo.count()
        ));
    }
}
