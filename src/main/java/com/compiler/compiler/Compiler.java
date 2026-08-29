package com.compiler.compiler;

import com.compiler.parser.SimpleNode;

public interface Compiler {

    void compile(SimpleNode node, CompileContext context, CompilerVisitor visitor);
}
