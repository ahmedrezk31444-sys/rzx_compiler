import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java Main <source-file.rzx>");
            System.exit(1);
        }

        try {
            Path sourcePath = Paths.get(args[0]);
            String source = new String(Files.readAllBytes(sourcePath), StandardCharsets.UTF_8);

            // Stage 1: RezX source text -> tokens
            Lexer lexer = new Lexer(source);
            List<Token> tokens = lexer.scan();

            // Stage 2: tokens -> Abstract Syntax Tree
            Parser parser = new Parser(tokens);
            List<AST.Stmt> program = parser.parseProgram();

            // Stage 3: semantic validation
            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            semanticAnalyzer.analyze(program);

            // Stage 4: AST -> Java source code
            CodeGenerator codeGenerator = new CodeGenerator();
            String javaSource = codeGenerator.generate(program);

            Path outputPath = Paths.get("GeneratedProgram.java");
            Files.write(outputPath, javaSource.getBytes(StandardCharsets.UTF_8));

            System.out.println("RezX compilation successful.");
            System.out.println("Generated: " + outputPath.toAbsolutePath());
            System.out.println("Next: javac GeneratedProgram.java");
            System.out.println("Then: java GeneratedProgram");
        } catch (Exception exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        }
    }
}
