# CLAUDE.md — 项目开发参考（编译器项目）

## 项目概述
- 项目类型：弱类型脚本测试语言 → C 的转译器（source-to-source compiler），Java 实现
- 语言 / 运行环境：Java 21（Temurin LTS）
- 构建工具：Maven 3.9 + SpringBoot 3.3（应用以 `-Dscript.path=<脚本绝对路径>` 启动，CommandLineRunner 触发翻译）
- 前端：JavaCC 5.0 + JJTree（`org.codehaus.mojo:javacc-maven-plugin:2.6` 的 `jjtree-javacc` 目标），语法文件在 `src/main/javacc/script.jjt`
- 流水线：词法分析(Token 流) → 语法分析(JJTree AST) → 从根节点 DFS 遍历 → CompilerFactory 按关键字取解析类(实现 Compiler 接口) → 结果写入 CompileContext → 组装成 PC 分派循环(状态机) C 代码
- 脚本结构：`PRO str ... END`（主程序 → `str.c`）；`SUBR str(a,b..) ... END`（子程序 → `str.c`，参数可选）
- 关键字 token：`PRO` / `SUBR` / `END` / `call` / `write`（均定义在 .jjt 中）
- 当前范围：`call` 返回值按相对偏移更新 `pc`（`pc += r`）驱动运行时控制流；变量为函数局部 + 传参；SUBR 内部 `if/return/比较` 语法待定

## 代码规范

### 命名规范（Java 惯例）
- 包名：全小写、点分隔，如 `com.example.compiler.lexer`
- 类 / 接口 / 枚举 / record：PascalCase（如 `Lexer`、`TokenType`、`AstNode`）
- 方法 / 字段 / 局部变量：camelCase（如 `nextToken()`、`currentLine`）
- 常量：UPPER_SNAKE_CASE（如 `MAX_DEPTH`）
- 缩写词仅首字母大写：`XmlParser`、`getUrl()`
- 布尔命名用 `is/has/can` 前缀，避免否定式：`isEmpty()` 而非 `isNotEmpty()`

### 设计原则：高内聚、低耦合
- 单一职责：每个类/方法只做一件事，且只有一个变化的原因。
- 依赖倒置：面向接口编程，模块依赖抽象而非具体实现。
- 编译器各阶段（lexer / parser / semantic / ir / optimizer / codegen）彼此解耦，通过稳定的接口通信。
- 避免共享可变状态；数据在各阶段之间以不可变的中间表示（IR / AST）传递。
- 使用工厂方法或依赖注入创建对象，避免在内部直接 `new` 具体实现类。

### 其他工程规范（业界通用）
- SOLID：单一职责、开闭、里氏替换、接口隔离、依赖倒置。
- 方法保持短小（约 10–20 行内），一个方法一个抽象层次。
- 方法参数尽量 ≤ 4 个，过多时封装成对象。
- 避免魔法数字与魔法字符串，用命名常量。
- 优先不可变对象（`final` 字段、不可变集合）。
- 异常处理：不空 `catch`、不吞异常；异常信息要能定位问题；资源用 try-with-resources 关闭。
- 集合用接口声明（`List` / `Map` / `Set`），泛型不使用原始类型。
- 尽量避免返回 `null`，在合适的边界使用 `Optional`。
- 测试：JUnit 5，测试命名用 `Given_When_Then` 或 `方法名_场景_期望`；核心模块要有单元测试。
- 注释：公共 API 用 Javadoc；行内注释只解释「为什么」，不解释「做了什么」。
- 提交：小而聚焦，一个提交只做一件事。

## 日志约定
- 每次实质行动后，在 `logs/` 目录下生成一份日志文件。
- 文件命名：`YYYYMMDD_HHMMSS_<动作简述>.log`（如 `20260829_143000_create_lexer.log`）。
- 每条日志必须包含以下字段：
  - **需求描述**：本次行动要达成的目标/需求。
  - **涉及范围**：修改/新建/删除的文件或目录清单，及关键改动点。
  - **上下文**：相关背景、约束、决策依据，便于日后回溯。
