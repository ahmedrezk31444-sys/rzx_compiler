import java.util.HashMap;
import java.util.List;
import java.util.Map;

class SemanticAnalyzer {
    private final Map<String, String> symbols = new HashMap<>();

    private void checkExpr(AST.Expr expr) {
        if (expr == null) return;
        switch (expr.kind) {
            case NAME:
                if (!symbols.containsKey(expr.value))
                    fail("Variable '" + expr.value + "' is not declared.");
                break;
            case UNARY:
                checkExpr(expr.right);
                String operandType = typeOf(expr.right);
                if (expr.value.equals("!") && !operandType.equals("boolean"))
                    fail("Operator '!' requires a boolean expression.");
                if (expr.value.equals("-") && !operandType.equals("number"))
                    fail("Unary '-' requires a number expression.");
                break;
            case BINARY:
                checkExpr(expr.left);
                checkExpr(expr.right);
                validateBinary(expr);
                break;
            default:
                break;
        }
    }

    private void checkStatements(List<AST.Stmt> statements) {
        for (AST.Stmt stmt : statements) {
            switch (stmt.kind) {
                case LET:
                    if (symbols.containsKey(stmt.name))
                        fail("Variable '" + stmt.name + "' is already declared.");
                    if (stmt.expr != null) {
                        checkExpr(stmt.expr);
                        requireType(stmt.declaredType, typeOf(stmt.expr),
                                "Initializer of '" + stmt.name + "'");
                    }
                    symbols.put(stmt.name, stmt.declaredType);
                    break;
                case ASSIGN:
                    if (!symbols.containsKey(stmt.name))
                        fail("Variable '" + stmt.name + "' is not declared.");
                    checkExpr(stmt.expr);
                    requireType(symbols.get(stmt.name), typeOf(stmt.expr),
                            "Assignment to '" + stmt.name + "'");
                    break;
                case PRINT:
                    checkExpr(stmt.expr);
                    break;
                case BLOCK:
                    checkStatements(stmt.body);
                    break;
                case IF:
                    checkExpr(stmt.condition);
                    requireType("boolean", typeOf(stmt.condition), "if condition");
                    checkStatements(stmt.body);
                    checkStatements(stmt.elseBody);
                    break;
                case WHILE:
                    checkExpr(stmt.condition);
                    requireType("boolean", typeOf(stmt.condition), "while condition");
                    checkStatements(stmt.body);
                    break;
                default:
                    fail("Unknown statement.");
            }
        }
    }

    private String typeOf(AST.Expr expr) {
        switch (expr.kind) {
            case NUMBER: return "number";
            case TEXT: return "text";
            case BOOLEAN: return "boolean";
            case NAME: return symbols.get(expr.value);
            case UNARY:
                return expr.value.equals("!") ? "boolean" : "number";
            case BINARY:
                String op = expr.value;
                if (op.equals("==") || op.equals("!=") || op.equals("<")
                        || op.equals("<=") || op.equals(">") || op.equals(">=")
                        || op.equals("&&") || op.equals("||")) return "boolean";
                if (op.equals("+") && "text".equals(typeOf(expr.left))
                        && "text".equals(typeOf(expr.right))) return "text";
                return "number";
            default: return "unknown";
        }
    }

    private void validateBinary(AST.Expr expr) {
        String op = expr.value;
        String left = typeOf(expr.left);
        String right = typeOf(expr.right);
        if (op.equals("+") && left.equals("text") && right.equals("text")) return;
        if (op.equals("+") || op.equals("-") || op.equals("*")
                || op.equals("/") || op.equals("%")) {
            requireType("number", left, "arithmetic operator '" + op + "'");
            requireType("number", right, "arithmetic operator '" + op + "'");
        } else if (op.equals("<") || op.equals("<=") || op.equals(">")
                || op.equals(">=")) {
            requireType("number", left, "comparison");
            requireType("number", right, "comparison");
        } else if (op.equals("&&") || op.equals("||")) {
            requireType("boolean", left, "logical operator");
            requireType("boolean", right, "logical operator");
        } else if (op.equals("==") || op.equals("!=")) {
            if (!left.equals(right)) fail("Cannot compare " + left + " with " + right + ".");
        }
    }

    private void requireType(String expected, String actual, String context) {
        if (!expected.equals(actual))
            fail(context + " expects " + expected + " but got " + actual + ".");
    }

    private void fail(String message) {
        throw new RuntimeException("[Semantic] " + message);
    }

    void analyze(List<AST.Stmt> program) {
        symbols.clear();
        checkStatements(program);
    }
}
