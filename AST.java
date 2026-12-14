import java.util.List;

class AST {
    enum ExprKind { NUMBER, TEXT, BOOLEAN, NAME, UNARY, BINARY }
    enum StmtKind { LET, ASSIGN, PRINT, IF, WHILE, BLOCK }

    static class Expr {
        final ExprKind kind;
        final String value;
        final Expr left;
        final Expr right;

        private Expr(ExprKind kind, String value, Expr left, Expr right) {
            this.kind = kind;
            this.value = value;
            this.left = left;
            this.right = right;
        }

        static Expr number(String value) { return new Expr(ExprKind.NUMBER, value, null, null); }
        static Expr text(String value) { return new Expr(ExprKind.TEXT, value, null, null); }
        static Expr bool(String value) { return new Expr(ExprKind.BOOLEAN, value, null, null); }
        static Expr name(String value) { return new Expr(ExprKind.NAME, value, null, null); }
        static Expr unary(String operator, Expr right) {
            return new Expr(ExprKind.UNARY, operator, null, right);
        }
        static Expr binary(String operator, Expr left, Expr right) {
            return new Expr(ExprKind.BINARY, operator, left, right);
        }
    }

    static class Stmt {
        final StmtKind kind;
        final String name;
        final String declaredType;
        final Expr expr;
        final Expr condition;
        final List<Stmt> body;
        final List<Stmt> elseBody;

        private Stmt(StmtKind kind, String name, String declaredType, Expr expr,
                     Expr condition, List<Stmt> body, List<Stmt> elseBody) {
            this.kind = kind;
            this.name = name;
            this.declaredType = declaredType;
            this.expr = expr;
            this.condition = condition;
            this.body = body;
            this.elseBody = elseBody;
        }

        static Stmt let(String type, String name, Expr expr) {
            return new Stmt(StmtKind.LET, name, type, expr, null, null, null);
        }
        static Stmt assign(String name, Expr expr) {
            return new Stmt(StmtKind.ASSIGN, name, null, expr, null, null, null);
        }
        static Stmt print(Expr expr) {
            return new Stmt(StmtKind.PRINT, null, null, expr, null, null, null);
        }
        static Stmt ifStmt(Expr condition, List<Stmt> body, List<Stmt> elseBody) {
            return new Stmt(StmtKind.IF, null, null, null, condition, body, elseBody);
        }
        static Stmt whileStmt(Expr condition, List<Stmt> body) {
            return new Stmt(StmtKind.WHILE, null, null, null, condition, body, null);
        }
        static Stmt block(List<Stmt> body) {
            return new Stmt(StmtKind.BLOCK, null, null, null, null, body, null);
        }
    }
}
