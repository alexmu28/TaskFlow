package org.example;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String name;
    private List<Project> projects = new ArrayList<>();

    public User(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addProject(Project project) {
        projects.add(project);
    }

    public int getTotalProjects() {
        return projects.size();
    }
}