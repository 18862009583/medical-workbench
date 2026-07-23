package com.shengde.dto;

import com.shengde.entity.Material;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MaterialResponse {
    private Long id;
    private Long caseId;
    private String type;
    private String name;
    private String filePath;
    private Long fileSize;
    private String source;
    private String status;
    private String tags;
    private String notes;
    private String reviewConclusion;
    private String metadataJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MaterialResponse from(Material m) {
        MaterialResponse r = new MaterialResponse();
        r.setId(m.getId());
        r.setCaseId(m.getCaseId());
        r.setType(m.getType().name());
        r.setName(m.getName());
        r.setFilePath(m.getFilePath());
        r.setFileSize(m.getFileSize());
        r.setSource(m.getSource());
        r.setStatus(m.getStatus().name());
        r.setTags(m.getTags());
        r.setNotes(m.getNotes());
        r.setReviewConclusion(m.getReviewConclusion());
        r.setMetadataJson(m.getMetadataJson());
        r.setCreatedAt(m.getCreatedAt());
        r.setUpdatedAt(m.getUpdatedAt());
        return r;
    }
}
