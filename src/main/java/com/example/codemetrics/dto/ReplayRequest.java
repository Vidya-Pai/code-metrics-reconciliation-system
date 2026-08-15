package com.example.codemetrics.dto;

import jakarta.validation.constraints.NotBlank;

public class ReplayRequest {

    @NotBlank(message = "filePath is required for replay")
    private String filePath;

    public ReplayRequest() {}

    public ReplayRequest(String filePath) { this.filePath = filePath; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}
