package com.compiler;

import com.compiler.compiler.CompileContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScriptTranslatorTest {

    private final ScriptTranslator translator = new ScriptTranslator();

    @Test
    void translatesMainProgramToStateMachine() throws Exception {
        String source = "PRO demo\n"
                + "E = 1\n"
                + "E = E + 1\n"
                + "call sub2\n"
                + "E = E + 1\n"
                + "E = E + 1\n"
                + "write E\n"
                + "END\n";

        CompileContext context = translator.compile(source);
        String cCode = translator.assemble(context);

        assertEquals("demo", context.getProgramName());
        String expected = "#include <stdio.h>\n"
                + "#include \"sub2.c\"\n"
                + "\n"
                + "int main(void) {\n"
                + "    int E;\n"
                + "    int pc = 0;\n"
                + "    int r;\n"
                + "    while (pc >= 0) {\n"
                + "        switch (pc) {\n"
                + "        case 0: E = 1; pc = 1; break;\n"
                + "        case 1: E = (E + 1); pc = 2; break;\n"
                + "        case 2: r = sub2(); pc = 2 + r; break;\n"
                + "        case 3: E = (E + 1); pc = 4; break;\n"
                + "        case 4: E = (E + 1); pc = 5; break;\n"
                + "        case 5: printf(\"%d\\n\", E); pc = 6; break;\n"
                + "        case 6: pc = -1; break;\n"
                + "        default: pc = -1; break;\n"
                + "        }\n"
                + "    }\n"
                + "    return 0;\n"
                + "}\n";
        assertEquals(expected, cCode);
    }

    @Test
    void translatesSubroutineToStateMachine() throws Exception {
        String source = "SUBR sub2(a, b)\nE = a + b\nEND\n";

        CompileContext context = translator.compile(source);
        String cCode = translator.assemble(context);

        assertTrue(context.isSubroutine());
        assertEquals("sub2", context.getProgramName());
        String expected = "#include <stdio.h>\n"
                + "\n"
                + "int sub2(int a, int b) {\n"
                + "    int E;\n"
                + "    int pc = 0;\n"
                + "    int r;\n"
                + "    while (pc >= 0) {\n"
                + "        switch (pc) {\n"
                + "        case 0: E = (a + b); pc = 1; break;\n"
                + "        case 1: pc = -1; break;\n"
                + "        default: pc = -1; break;\n"
                + "        }\n"
                + "    }\n"
                + "    return 0;\n"
                + "}\n";
        assertEquals(expected, cCode);
    }
}
