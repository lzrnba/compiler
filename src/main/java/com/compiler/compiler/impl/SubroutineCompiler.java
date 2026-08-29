package com.compiler.compiler.impl;

import com.compiler.compiler.CompileContext;
import com.compiler.compiler.Compiler;
import com.compiler.compiler.CompilerVisitor;
import com.compiler.parser.ASTIdentifier;
import com.compiler.parser.ASTParams;
import com.compiler.parser.ASTSub;
import com.compiler.parser.SimpleNode;

import java.util.ArrayList;
import java.util.List;

public class SubroutineCompiler implements Compiler {

    @Override
    public void compile(SimpleNode node, CompileContext context, CompilerVisitor visitor) {
        ASTSub sub = (ASTSub) node;
        context.setProgramName((String) sub.jjtGetValue());
        context.setSubroutine(true);
        context.addInclude("<stdio.h>");
        for (int i = 0; i < node.jjtGetNumChildren(); i++) {
            SimpleNode child = (SimpleNode) node.jjtGetChild(i);
            if (child instanceof ASTParams) {
                context.getParams().addAll(extractParams((ASTParams) child));
            } else {
                visitor.visit(child);
            }
        }
    }

    private List<String> extractParams(ASTParams params) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < params.jjtGetNumChildren(); i++) {
            names.add((String) ((ASTIdentifier) params.jjtGetChild(i)).jjtGetValue());
        }
        return names;
    }
}
