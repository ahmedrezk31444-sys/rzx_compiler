# RezX Compiler — Technical Guide

## 1. Project goal
RezX is an educational language with its own syntax. The compiler is implemented in Java and translates RezX source code into Java source code. The project follows the same staged compiler organization as the supplied reference, while keeping RezX keywords and syntax.

## 2. Compilation pipeline
1. **Lexer**: reads characters and creates an ordered `List<Token>`.
2. **Parser**: reads tokens and creates an AST represented by `List<AST.Stmt>`.
3. **SemanticAnalyzer**: checks declarations, variable use, expression types, assignments, and conditions.
4. **CodeGenerator**: converts the checked AST into a complete Java class.
5. **Java toolchain**: `javac` compiles the generated source; `java` runs it.

## 3. RezX syntax

### Variables
```text
make number score = 95.5;
make text student = "Ahmed";
make boolean passed = true;
```

### Output
```text
show("Hello from RezX!");
show(score);
```

### If / else
```text
if (score >= 50) {
    show("Passed");
} else {
    show("Failed");
}
```

### While
```text
make number i = 1;
while (i <= 5) {
    show(i);
    i = i + 1;
}
```

### Comments
```text
// This is a RezX comment
```

## 4. Expression precedence
The parser separates additive expressions from multiplicative expressions:
- `*`, `/`, `%` are parsed in `parseTerm()`.
- `+`, `-` are parsed in `parseExpression()`.
- Unary `!` and `-` are parsed in `parseFactor()`.
- Comparisons and logical operators are handled in the expression continuation.

The code generator adds parentheses around generated binary expressions to preserve AST grouping.

## 5. Semantic rules
- A variable must be declared before it is used.
- A variable cannot be declared more than once.
- An initializer and assignment must match the declared type.
- Arithmetic operators require numbers, except `+` also joins two text values.
- Comparison operators require numbers, except equality operators compare values of the same type.
- Logical operators require booleans.
- `if` and `while` conditions must be boolean.

## 6. Build and run (Windows PowerShell)
```powershell
javac *.java
java Main examples\hello.rzx
javac GeneratedProgram.java
java GeneratedProgram
```

## 7. Design boundary
The project uses Java as its target language. It does not build a custom bytecode format or virtual machine. This keeps the implementation small and explainable for a compiler course project.
