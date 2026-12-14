import java.util.List;

class CodeGenerator {
    private String indent(int depth) {
        StringBuilder padding = new StringBuilder();
        for (int i = 0; i < depth; i++) padding.append("    ");
        return padding.toString();
    }

    private String expression(AST.Expr expr) {
        switch (expr.kind) {
            case NUMBER: case BOOLEAN: case NAME:
                return expr.value;
            case TEXT:
                return "\"" + escape(expr.value) + "\"";
            case UNARY:
                return "(" + expr.value + expression(expr.right) + ")";
            case BINARY:
                return "(" + expression(expr.left) + " " + expr.value + " "
                        + expression(expr.right) + ")";
            default:
                throw new IllegalStateException("Unknown expression kind: " + expr.kind);
        }
    }

    private void statements(List<AST.Stmt> list, StringBuilder out, int depth) {
        for (AST.Stmt stmt : list) {
            String pad = indent(depth);
            switch (stmt.kind) {
                case LET:
                    out.append(pad).append(javaType(stmt.declaredType)).append(" ")
                            .append(stmt.name);
                    if (stmt.expr != null) out.append(" = ").append(expression(stmt.expr));
                    else out.append(" = ").append(defaultValue(stmt.declaredType));
                    out.append(";\n");
                    break;
                case ASSIGN:
                    out.append(pad).append(stmt.name).append(" = ")
                            .append(expression(stmt.expr)).append(";\n");
                    break;
                case PRINT:
                    out.append(pad).append("System.out.println(")
                            .append(expression(stmt.expr)).append(");\n");
                    break;
                case BLOCK:
                    out.append(pad).append("{\n");
                    statements(stmt.body, out, depth + 1);
                    out.append(pad).append("}\n");
                    break;
                case IF:
                    out.append(pad).append("if (").append(expression(stmt.condition)).append(") {\n");
                    statements(stmt.body, out, depth + 1);
                    out.append(pad).append("}");
                    if (stmt.elseBody != null && !stmt.elseBody.isEmpty()) {
                        out.append(" else {\n");
                        statements(stmt.elseBody, out, depth + 1);
                        out.append(pad).append("}");
                    }
                    out.append("\n");
                    break;
                case WHILE:
                    out.append(pad).append("while (").append(expression(stmt.condition)).append(") {\n");
                    statements(stmt.body, out, depth + 1);
                    out.append(pad).append("}\n");
                    break;
                default:
                    throw new IllegalStateException("Unknown statement kind: " + stmt.kind);
            }
        }
    }

    private String javaType(String type) {
        if (type.equals("number")) return "double";
        if (type.equals("text")) return "String";
        return "boolean";
    }

    private String defaultValue(String type) {
        if (type.equals("number")) return "0";
        if (type.equals("text")) return "\"\"";
        return "false";
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\t", "\\t");
    }

    String generate(List<AST.Stmt> program) {
        StringBuilder out = new StringBuilder();
        out.append("class GeneratedProgram {\n");
        out.append("    public static void main(String[] args) {\n");
        statements(program, out, 2);
        out.append("    }\n");
        out.append("}\n");
        return out.toString();
    }
}
