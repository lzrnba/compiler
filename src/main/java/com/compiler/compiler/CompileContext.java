package com.compiler.compiler;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CompileContext {
    private final List<String> includes = new ArrayList<>();
    private final List<String> cases = new ArrayList<>();
    private final List<String> params = new ArrayList<>();
    private final Set<String> variables = new LinkedHashSet<>();
    private String programName;
    private boolean subroutine;

    public void addInclude(String target) {
        includes.add("#include " + target);
    }

    public int addCase(String body) {
        int index = cases.size();
        cases.add(body);
        return index;
    }

    public int currentIndex() {
        return cases.size();
    }

    public void addVariable(String name) {
        if (!params.contains(name)) {
            variables.add(name);
        }
    }

    public List<String> getIncludes() {
        return includes;
    }

    public List<String> getCases() {
        return cases;
    }

    public List<String> getParams() {
        return params;
    }

    public Set<String> getVariables() {
        return variables;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public boolean isSubroutine() {
        return subroutine;
    }

    public void setSubroutine(boolean subroutine) {
        this.subroutine = subroutine;
    }
}
