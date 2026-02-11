package com.maya.exampreppro;

import java.io.Serializable;

public class Question implements Serializable {
    private String category; // 10th, 12th, Graduation
    private String exam;
    private String setId;
    private String subject;
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private int correctAnswer;
    private String solution;

    public Question() {
        // Required for Firebase
    }

    public Question(String category, String exam, String setId, String subject, String question, String optionA, String optionB, String optionC, String optionD, int correctAnswer, String solution) {
        this.category = category;
        this.exam = exam;
        this.setId = setId;
        this.subject = subject;
        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.solution = solution;
    }

    public String getCategory() { return category; }
    public String getExam() { return exam; }
    public String getSetId() { return setId; }
    public String getSubject() { return subject; }
    public String getQuestion() { return question; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public int getCorrectAnswer() { return correctAnswer; }
    public String getSolution() { return solution; }

    public void setCategory(String category) { this.category = category; }
    public void setExam(String exam) { this.exam = exam; }
    public void setSetId(String setId) { this.setId = setId; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setQuestion(String question) { this.question = question; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    public void setCorrectAnswer(int correctAnswer) { this.correctAnswer = correctAnswer; }
    public void setSolution(String solution) { this.solution = solution; }
}
