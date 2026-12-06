package com.example.javaschoolwork.agent.trace;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AgentTrace {

    public static final String KEY = "trace";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final List<Step> steps = Collections.synchronizedList(new ArrayList<>());

    public void add(String tool, String input, String output, long costMs) {
        steps.add(new Step(tool, input, output, costMs));
    }

    public List<Step> getSteps() {
        return new ArrayList<>(steps);
    }

    public int size() {
        return steps.size();
    }

    public boolean isEmpty() {
        return steps.isEmpty();
    }

    public String toJson() {
        try {
            return MAPPER.writeValueAsString(new ArrayList<>(steps));
        } catch (Exception e) {
            return "[]";
        }
    }

    public record Step(String tool, String input, String output, long costMs) {
    }
}
