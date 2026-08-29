package com.compiler.compiler.impl;

import com.compiler.compiler.CompileContext;
import com.compiler.compiler.Compiler;
import com.compiler.compiler.CompilerVisitor;
import com.compiler.parser.ASTCall;
import com.compiler.parser.ASTExpr;
import com.compiler.parser.ASTIdentifier;
import com.compiler.parser.SimpleNode;

public class CallCompiler implements Compiler {

    @Override
    public void compile(SimpleNode node, CompileContext context, CompilerVisitor visitor) {
        ASTCall call = (ASTCall) node;
        String name = (String) ((ASTIdentifier) call.jjtGetChild(0)).jjtGetValue();
        StringBuilder args = new StringBuilder();
        for (int i = 1; i < call.jjtGetNumChildren(); i++) {
            if (args.length() > 0) {
                args.append(", ");
            }
            args.append(((ASTExpr) call.jjtGetChild(i)).jjtGetValue());
        }
        int index = context.currentIndex();
        context.addInclude("\"" + name + ".c\"");
        context.addCase("r = " + name + "(" + args + "); pc = " + index + " + r;");
    }
}
