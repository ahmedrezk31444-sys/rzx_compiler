import java.util.ArrayList;
import java.util.List;

class Parser {
    private final List<Token> tokens;
    private int position = 0;

    Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private Token current() { return tokens.get(position); }
    private Token lookAhead() {
        int next = Math.min(position + 1, tokens.size() - 1);
        return tokens.get(next);
    }

    private boolean match(TokenType type) {
        if (current().type != type) return false;
        if (current().type != TokenType.EOF) position++;
        return true;
    }

    private Token consume(TokenType type, String message) {
        if (current().type == type) {
            Token token = current();
            if (type != TokenType.EOF) position++;
            return token;
        }
        throw error(message);
    }

    private RuntimeException error(String message) {
        Token token = current();
        return new RuntimeException("[Parser] " + message + " (line "
                + token.line + ", column " + token.column + ")");
    }

    List<AST.Stmt> parseProgram() {
        List<AST.Stmt> statements = new ArrayList<>();
        while (current().type != TokenType.EOF) statements.add(parseStatement());
        return statements;
    }

    private List<AST.Stmt> parseBlock(boolean stopAtElse) {
        consume(TokenType.LEFT_BRACE, "Expected '{' to start block.");
        List<AST.Stmt> statements = new ArrayList<>();
        while (current().type != TokenType.RIGHT_BRACE
                && current().type != TokenType.EOF
                && !(stopAtElse && current().type == TokenType.ELSE)) {
            statements.add(parseStatement());
        }
        consume(TokenType.RIGHT_BRACE, "Expected '}' after block.");
        return statements;
    }

    private AST.Stmt parseStatement() {
        if (match(TokenType.MAKE)) return parseDeclaration();
        if (match(TokenType.SHOW)) return parsePrint();
        if (match(TokenType.IF)) return parseIf();
        if (match(TokenType.WHILE)) return parseWhile();
        if (current().type == TokenType.LEFT_BRACE) return AST.Stmt.block(parseBlock(false));
        if (current().type == TokenType.IDENTIFIER && lookAhead().type == TokenType.ASSIGN)
            return parseAssignment();
        throw error("Expected a RezX statement.");
    }

    private AST.Stmt parseDeclaration() {
        String type;
        if (match(TokenType.NUMBER_TYPE)) type = "number";
        else if (match(TokenType.TEXT_TYPE)) type = "text";
        else if (match(TokenType.BOOLEAN_TYPE)) type = "boolean";
        else throw error("Expected type: number, text, or boolean.");
        String name = consume(TokenType.IDENTIFIER, "Expected variable name.").text;
        AST.Expr initializer = null;
        if (match(TokenType.ASSIGN)) initializer = parseExpression();
        consume(TokenType.SEMICOLON, "Expected ';' after declaration.");
        return AST.Stmt.let(type, name, initializer);
    }

    private AST.Stmt parsePrint() {
        consume(TokenType.LEFT_PAREN, "Expected '(' after show.");
        AST.Expr expr = parseExpression();
        consume(TokenType.RIGHT_PAREN, "Expected ')' after expression.");
        consume(TokenType.SEMICOLON, "Expected ';' after show statement.");
        return AST.Stmt.print(expr);
    }

    private AST.Stmt parseAssignment() {
        String name = consume(TokenType.IDENTIFIER, "Expected variable name.").text;
        consume(TokenType.ASSIGN, "Expected '=' in assignment.");
        AST.Expr expr = parseExpression();
        consume(TokenType.SEMICOLON, "Expected ';' after assignment.");
        return AST.Stmt.assign(name, expr);
    }

    private AST.Stmt parseIf() {
        consume(TokenType.LEFT_PAREN, "Expected '(' after if.");
        AST.Expr condition = parseCondition();
        consume(TokenType.RIGHT_PAREN, "Expected ')' after condition.");
        List<AST.Stmt> body = parseBlock(false);
        List<AST.Stmt> elseBody = new ArrayList<>();
        if (match(TokenType.ELSE)) elseBody = parseBlock(false);
        return AST.Stmt.ifStmt(condition, body, elseBody);
    }

    private AST.Stmt parseWhile() {
        consume(TokenType.LEFT_PAREN, "Expected '(' after while.");
        AST.Expr condition = parseCondition();
        consume(TokenType.RIGHT_PAREN, "Expected ')' after condition.");
        return AST.Stmt.whileStmt(condition, parseBlock(false));
    }

    private AST.Expr parseCondition() { return parseExpression(); }

    private AST.Expr parseOr() {
        AST.Expr expr = parseAnd();
        while (match(TokenType.OR)) {
            String operator = tokens.get(position - 1).text;
            expr = AST.Expr.binary(operator, expr, parseAnd());
        }
        return expr;
    }

    private AST.Expr parseAnd() {
        AST.Expr expr = parseEquality();
        while (match(TokenType.AND)) {
            String operator = tokens.get(position - 1).text;
            expr = AST.Expr.binary(operator, expr, parseEquality());
        }
        return expr;
    }

    private AST.Expr parseEquality() {
        AST.Expr expr = parseComparison();
        while (match(TokenType.EQUAL) || match(TokenType.NOT_EQUAL)) {
            String operator = tokens.get(position - 1).text;
            expr = AST.Expr.binary(operator, expr, parseComparison());
        }
        return expr;
    }

    private AST.Expr parseComparison() {
        AST.Expr expr = parseAdditive();
        while (match(TokenType.LESS) || match(TokenType.LESS_EQUAL)
                || match(TokenType.GREATER) || match(TokenType.GREATER_EQUAL)) {
            String operator = tokens.get(position - 1).text;
            expr = AST.Expr.binary(operator, expr, parseExpression());
        }
        return expr;
    }

    private AST.Expr parseExpression() { return parseOr(); }

    private AST.Expr parseAdditive() {
        AST.Expr expr = parseTerm();
        while (match(TokenType.PLUS) || match(TokenType.MINUS)) {
            String operator = tokens.get(position - 1).text;
            expr = AST.Expr.binary(operator, expr, parseTerm());
        }
        return expr;
    }

    private AST.Expr parseTerm() {
        AST.Expr expr = parseFactor();
        while (match(TokenType.STAR) || match(TokenType.SLASH) || match(TokenType.PERCENT)) {
            String operator = tokens.get(position - 1).text;
            expr = AST.Expr.binary(operator, expr, parseFactor());
        }
        return expr;
    }

    private AST.Expr parseFactor() {
        if (match(TokenType.NOT) || match(TokenType.MINUS)) {
            String operator = tokens.get(position - 1).text;
            return AST.Expr.unary(operator, parseFactor());
        }
        if (match(TokenType.NUMBER)) return AST.Expr.number(tokens.get(position - 1).text);
        if (match(TokenType.STRING)) return AST.Expr.text(tokens.get(position - 1).text);
        if (match(TokenType.TRUE) || match(TokenType.FALSE))
            return AST.Expr.bool(tokens.get(position - 1).text);
        if (match(TokenType.IDENTIFIER)) return AST.Expr.name(tokens.get(position - 1).text);
        if (match(TokenType.LEFT_PAREN)) {
            AST.Expr expr = parseExpression();
            consume(TokenType.RIGHT_PAREN, "Expected ')' after expression.");
            return expr;
        }
        throw error("Expected a number, text, boolean, variable, or parenthesized expression.");
    }

    private AST.Expr parseLogical() {
        AST.Expr expr = parseExpression();
        while (match(TokenType.EQUAL) || match(TokenType.NOT_EQUAL)
                || match(TokenType.LESS) || match(TokenType.LESS_EQUAL)
                || match(TokenType.GREATER) || match(TokenType.GREATER_EQUAL)
                || match(TokenType.AND) || match(TokenType.OR)) {
            String operator = tokens.get(position - 1).text;
            expr = AST.Expr.binary(operator, expr, parseExpression());
        }
        return expr;
    }
}
