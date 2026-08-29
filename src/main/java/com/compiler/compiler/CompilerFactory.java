package com.compiler.compiler;

import com.compiler.compiler.impl.CallCompiler;
import com.compiler.compiler.impl.ProgramCompiler;
import com.compiler.compiler.impl.SubroutineCompiler;
import com.compiler.compiler.impl.WriteCompiler;

import java.util.HashMap;
import java.util.Map;

public class CompilerFactory {
    private final Map<String, Compiler> compilers = new HashMap<>();

    public CompilerFactory() {
        compilers.put("PRO", new ProgramCompiler());
        compilers.put("SUBR", new SubroutineCompiler());
        compilers.put("CALL", new CallCompiler());
        compilers.put("WRITE", new WriteCompiler());
    }

    public Compiler getCompiler(String keyword) {
        return compilers.get(keyword);
    }
}
