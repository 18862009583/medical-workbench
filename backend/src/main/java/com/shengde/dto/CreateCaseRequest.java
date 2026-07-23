package com.shengde.dto;

import lombok.Data;

@Data
public class CreateCaseRequest {
    private String name;
    private String description;
    private String status;
}
