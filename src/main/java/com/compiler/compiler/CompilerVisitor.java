package com.compiler.compiler;

import com.compiler.parser.ASTAssignment;
import com.compiler.parser.ASTCall;
import com.compiler.parser.ASTExpr;
import com.compiler.parser.ASTIdentifier;
import com.compiler.parser.ASTMain;
import com.compiler.parser.ASTSub;
import com.compiler.parser.ASTWrite;
import com.compiler.parser.SimpleNode;

public class CompilerVisitor {
    private final CompilerFactory factory = new CompilerFactory();
    private final CompileContext context = new CompileContext();

    public CompileContext compile(SimpleNode root) {
        visit(root);
        return context;
    }

    public void visit(SimpleNode node) {
        String keyword = keywordOf(node);
        Compiler compiler = factory.getCompiler(keyword);
        if (compiler != null) {
            compiler.compile(node, context, this);
            return;
        }
        if (node instanceof ASTAssignment) {
            compileAssignment((ASTAssignment) node);
            return;
        }
        for (int i = 0; i < node.jjtGetNumChildren(); i++) {
            visit((SimpleNode) node.jjtGetChild(i));
        }
    }

    private String keywordOf(SimpleNode node) {
        if (node instanceof ASTMain) {
            return "PRO";
        }
        if (node instanceof ASTSub) {
            return "SUBR";
        }
        if (node instanceof ASTCall) {
            return "CALL";
        }
        if (node instanceof ASTWrite) {
            return "WRITE";
        }
        return null;
    }

    private void compileAssignment(ASTAssignment node) {
        String name = (String) ((ASTIdentifier) node.jjtGetChild(0)).jjtGetValue();
        String expr = (String) ((ASTExpr) node.jjtGetChild(1)).jjtGetValue();
        int index = context.currentIndex();
        context.addVariable(name);
        context.addCase(name + " = " + expr + "; pc = " + (index + 1) + ";");
    }
}
