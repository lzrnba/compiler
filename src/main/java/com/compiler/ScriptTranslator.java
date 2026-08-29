package com.compiler;

import com.compiler.compiler.CompileContext;
import com.compiler.compiler.CompilerVisitor;
import com.compiler.parser.ParseException;
import com.compiler.parser.Parser;
import com.compiler.parser.SimpleNode;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ScriptTranslator {

    public CompileContext compile(String source) throws ParseException {
        SimpleNode root = new Parser(new StringReader(source)).Script();
        return new CompilerVisitor().compile(root);
    }

    public String assemble(CompileContext context) {
        StringBuilder sb = new StringBuilder();
        for (String include : context.getIncludes()) {
            sb.append(include).append('\n');
        }
        if (!context.getIncludes().isEmpty()) {
            sb.append('\n');
        }

        if (context.isSubroutine()) {
            sb.append("int ").append(context.getProgramName()).append('(')
                    .append(subroutineParams(context.getParams())).append(") {\n");
        } else {
            sb.append("int main(void) {\n");
        }

        for (String variable : context.getVariables()) {
            sb.append("    int ").append(variable).append(";\n");
        }
        sb.append("    int pc = 0;\n");
        sb.append("    int r;\n");
        sb.append("    while (pc >= 0) {\n");
        sb.append("        switch (pc) {\n");
        List<String> cases = context.getCases();
        for (int i = 0; i < cases.size(); i++) {
            sb.append("        case ").append(i).append(": ")
                    .append(cases.get(i)).append(" break;\n");
        }
        sb.append("        case ").append(cases.size()).append(": pc = -1; break;\n");
        sb.append("        default: pc = -1; break;\n");
        sb.append("        }\n");
        sb.append("    }\n");
        sb.append("    return 0;\n");
        sb.append("}\n");
        return sb.toString();
    }

    public Path translate(Path scriptPath) throws IOException, ParseException {
        CompileContext context = compile(Files.readString(scriptPath));
        String cCode = assemble(context);
        Path output = scriptPath.resolveSibling(context.getProgramName() + ".c");
        Files.writeString(output, cCode);
        return output;
    }

    private String subroutineParams(List<String> params) {
        if (params.isEmpty()) {
            return "void";
        }
        List<String> declarations = new ArrayList<>();
        for (String param : params) {
            declarations.add("int " + param);
        }
        return String.join(", ", declarations);
    }
}
