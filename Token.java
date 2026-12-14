enum TokenType {
    IDENTIFIER, NUMBER, STRING,
    MAKE, NUMBER_TYPE, TEXT_TYPE, BOOLEAN_TYPE,
    SHOW, IF, ELSE, WHILE, TRUE, FALSE,
    PLUS, MINUS, STAR, SLASH, PERCENT,
    ASSIGN, EQUAL, NOT_EQUAL, LESS, LESS_EQUAL, GREATER, GREATER_EQUAL,
    AND, OR, NOT,
    LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE, SEMICOLON,
    EOF
}

class Token {
    final TokenType type;
    final String text;
    final int line;
    final int column;

    Token(TokenType type, String text, int line, int column) {
        this.type = type;
        this.text = text;
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString() {
        return type + "('" + text + "')@" + line + ":" + column;
    }
}
