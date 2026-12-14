# RezX Compiler

RezX is a small educational programming language. Its compiler is written in Java and translates `.rzx` source files into Java source code.

## Requirements
- JDK 8 or later
- VS Code or another Java IDE

## Compile the compiler (PowerShell)
```powershell
javac *.java
```

## Compile a RezX source file
```powershell
java Main examples\hello.rzx
```

The compiler creates `GeneratedProgram.java`.

## Compile and run the generated Java
```powershell
javac GeneratedProgram.java
java GeneratedProgram
```

## RezX syntax
```text
make number age = 22;
make text name = "Ahmed";
make boolean active = true;

show("Welcome to RezX!");
show(name);

if (age >= 18) {
    show("Adult");
} else {
    show("Minor");
}

while (age < 25) {
    age = age + 1;
}
```

## Supported features
- `number`, `text`, and `boolean` variables
- Variable initialization and assignment
- `show(expression);`
- `if / else` blocks
- `while` loops
- Arithmetic: `+`, `-`, `*`, `/`, `%`
- Comparisons: `==`, `!=`, `<`, `<=`, `>`, `>=`
- Logical operators: `&&`, `||`, `!`
- Parenthesized expressions and `//` comments
- Lexical, syntax, and semantic error reporting

## Compiler pipeline
Source -> Lexer -> Tokens -> Parser -> AST -> Semantic Analyzer -> Code Generator -> Java source

## Project structure
- `Token.java` — token types and token data
- `Lexer.java` — source scanning
- `AST.java` — expression and statement nodes
- `Parser.java` — recursive-descent parser
- `SemanticAnalyzer.java` — declaration and type checks
- `CodeGenerator.java` — Java source generation
- `Main.java` — connects the compiler stages

## Current scope
The project intentionally stays close to the size and teaching style of the reference compiler. It does not implement a custom VM, functions, arrays, or classes.
