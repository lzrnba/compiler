package com.compiler.compiler.impl;

import com.compiler.compiler.CompileContext;
import com.compiler.compiler.Compiler;
import com.compiler.compiler.CompilerVisitor;
import com.compiler.parser.ASTExpr;
import com.compiler.parser.ASTWrite;
import com.compiler.parser.SimpleNode;

public class WriteCompiler implements Compiler {

    @Override
    public void compile(SimpleNode node, CompileContext context, CompilerVisitor visitor) {
        ASTWrite write = (ASTWrite) node;
        String expr = (String) ((ASTExpr) write.jjtGetChild(0)).jjtGetValue();
        int index = context.currentIndex();
        context.addCase("printf(\"%d\\n\", " + expr + "); pc = " + (index + 1) + ";");
    }
}
