package com.maya.exampreppro;

import java.io.Serializable;
import java.util.List;

public class Exam implements Serializable {
    private String name;
    private String category; // 10th, 12th, Graduation

    public Exam(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
}
