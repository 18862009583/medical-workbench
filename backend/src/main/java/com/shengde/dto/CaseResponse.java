package com.shengde.dto;

import com.shengde.entity.Case;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CaseResponse {
    private Long id;
    private Long projectId;
    private String name;
    private String description;
    private String status;
    private Long materialCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CaseResponse from(Case c, Long materialCount) {
        CaseResponse r = new CaseResponse();
        r.setId(c.getId());
        r.setProjectId(c.getProjectId());
        r.setName(c.getName());
        r.setDescription(c.getDescription());
        r.setStatus(c.getStatus());
        r.setMaterialCount(materialCount);
        r.setCreatedAt(c.getCreatedAt());
        r.setUpdatedAt(c.getUpdatedAt());
        return r;
    }
}
