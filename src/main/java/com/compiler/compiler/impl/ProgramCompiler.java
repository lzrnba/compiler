package com.compiler.compiler.impl;

import com.compiler.compiler.CompileContext;
import com.compiler.compiler.Compiler;
import com.compiler.compiler.CompilerVisitor;
import com.compiler.parser.ASTMain;
import com.compiler.parser.SimpleNode;

public class ProgramCompiler implements Compiler {

    @Override
    public void compile(SimpleNode node, CompileContext context, CompilerVisitor visitor) {
        ASTMain main = (ASTMain) node;
        context.setProgramName((String) main.jjtGetValue());
        context.setSubroutine(false);
        context.addInclude("<stdio.h>");
        for (int i = 0; i < node.jjtGetNumChildren(); i++) {
            visitor.visit((SimpleNode) node.jjtGetChild(i));
        }
    }
}
