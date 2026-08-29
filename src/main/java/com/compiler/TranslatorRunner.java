package com.compiler;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class TranslatorRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        String scriptPath = System.getProperty("script.path");
        if (scriptPath == null || scriptPath.isBlank()) {
            System.err.println("用法: 添加虚拟机选项 -Dscript.path=<脚本文件绝对路径>");
            System.exit(1);
            return;
        }

        Path path = Path.of(scriptPath);
        if (!Files.exists(path)) {
            System.err.println("脚本文件不存在: " + path);
            System.exit(1);
            return;
        }

        Path output = new ScriptTranslator().translate(path);
        System.out.println("已生成 C 文件: " + output.toAbsolutePath());
    }
}
