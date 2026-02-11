package com.maya.exampreppro;

public class ExamInfo {
    private String category;
    private String name;
    private String detail;
    private String totalQuestions;
    private String lastCutoff;

    public ExamInfo() {
        // Required for Firebase
    }

    public ExamInfo(String category, String name, String detail, String totalQuestions, String lastCutoff) {
        this.category = category;
        this.name = name;
        this.detail = detail;
        this.totalQuestions = totalQuestions;
        this.lastCutoff = lastCutoff;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(String totalQuestions) { this.totalQuestions = totalQuestions; }

    public String getLastCutoff() { return lastCutoff; }
    public void setLastCutoff(String lastCutoff) { this.lastCutoff = lastCutoff; }
}
