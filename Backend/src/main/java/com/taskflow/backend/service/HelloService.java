package com.taskflow.backend.service;

import org.springframework.stereotype.Service;

@Service
public class HelloService {

    public String getGreeting() {
        return "Hola desde TaskFlow";
    }
}