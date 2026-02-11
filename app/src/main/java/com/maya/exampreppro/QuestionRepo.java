package com.maya.exampreppro;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class QuestionRepo {
    private static final String PREF_NAME = "ExamPrepPrefs";
    private static final String KEY_QUESTIONS = "questions";
    private static QuestionRepo instance;
    private List<Question> allQuestions;
    private SharedPreferences prefs;
    private Gson gson;

    private QuestionRepo(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        loadQuestions();
    }

    public static synchronized QuestionRepo getInstance(Context context) {
        if (instance == null) {
            instance = new QuestionRepo(context);
        }
        return instance;
    }

    private void loadQuestions() {
        String json = prefs.getString(KEY_QUESTIONS, null);
        Type type = new TypeToken<ArrayList<Question>>() {}.getType();
        allQuestions = gson.fromJson(json, type);
        if (allQuestions == null) {
            allQuestions = new ArrayList<>();
            // Initial dummy data if empty
            addDefaultQuestions();
        }
    }

    private void addDefaultQuestions() {
        allQuestions.add(new Question("10th", "Board Exam", "DefaultSet", "Science", "What is water?", "H2O", "CO2", "O2", "N2", 1, "H2O is water."));
        saveQuestions();
    }

    public void addQuestion(Question q) {
        allQuestions.add(q);
        saveQuestions();
    }

    private void saveQuestions() {
        String json = gson.toJson(allQuestions);
        prefs.edit().putString(KEY_QUESTIONS, json).apply();
    }

    public List<Question> getQuestions(String category, String exam, String subject) {
        List<Question> filtered = new ArrayList<>();
        for (Question q : allQuestions) {
            if (q.getCategory().equals(category) && q.getExam().equals(exam) && q.getSubject().equals(subject)) {
                filtered.add(q);
            }
        }
        return filtered;
    }
}
