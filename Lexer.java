import java.util.ArrayList;
import java.util.List;

class Lexer {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private int start = 0;
    private int cursor = 0;
    private int line = 1;
    private int column = 1;
    private int tokenLine = 1;
    private int tokenColumn = 1;

    Lexer(String source) {
        this.source = source;
    }

    private char current() {
        return cursor >= source.length() ? '\0' : source.charAt(cursor);
    }

    private char peek() {
        return cursor + 1 >= source.length() ? '\0' : source.charAt(cursor + 1);
    }

    private char advance() {
        char c = current();
        if (c == '\0') return c;
        cursor++;
        if (c == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
        return c;
    }

    private boolean match(char expected) {
        if (current() != expected) return false;
        advance();
        return true;
    }

    private void add(TokenType type) {
        tokens.add(new Token(type, source.substring(start, cursor), tokenLine, tokenColumn));
    }

    private void error(String message) {
        throw new RuntimeException("[Lexer] " + message
                + " (line " + tokenLine + ", column " + tokenColumn + ")");
    }

    List<Token> scan() {
        while (current() != '\0') {
            start = cursor;
            tokenLine = line;
            tokenColumn = column;
            scanToken();
        }
        tokens.add(new Token(TokenType.EOF, "", line, column));
        return tokens;
    }

    private void scanToken() {
        char c = advance();
        switch (c) {
            case ' ': case '\r': case '\t': case '\n':
                break;
            case '(': add(TokenType.LEFT_PAREN); break;
            case ')': add(TokenType.RIGHT_PAREN); break;
            case '{': add(TokenType.LEFT_BRACE); break;
            case '}': add(TokenType.RIGHT_BRACE); break;
            case ';': add(TokenType.SEMICOLON); break;
            case '+': add(TokenType.PLUS); break;
            case '-': add(TokenType.MINUS); break;
            case '*': add(TokenType.STAR); break;
            case '%': add(TokenType.PERCENT); break;
            case '!': add(match('=') ? TokenType.NOT_EQUAL : TokenType.NOT); break;
            case '=': add(match('=') ? TokenType.EQUAL : TokenType.ASSIGN); break;
            case '<': add(match('=') ? TokenType.LESS_EQUAL : TokenType.LESS); break;
            case '>': add(match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER); break;
            case '&':
                if (match('&')) add(TokenType.AND);
                else error("Expected '&' after '&'.");
                break;
            case '|':
                if (match('|')) add(TokenType.OR);
                else error("Expected '|' after '|'.");
                break;
            case '/':
                if (match('/')) {
                    while (current() != '\n' && current() != '\0') advance();
                } else add(TokenType.SLASH);
                break;
            case '"': scanString(); break;
            default:
                if (isDigit(c)) scanNumber();
                else if (isAlpha(c)) scanIdentifier();
                else error("Unexpected character '" + c + "'.");
        }
    }

    private void scanString() {
        StringBuilder value = new StringBuilder();
        while (current() != '"' && current() != '\0') {
            char c = advance();
            if (c == '\\') {
                if (current() == '\0') error("Unterminated escape sequence.");
                char escaped = advance();
                switch (escaped) {
                    case 'n': value.append('\n'); break;
                    case 't': value.append('\t'); break;
                    case '"': value.append('"'); break;
                    case '\\': value.append('\\'); break;
                    default: error("Unsupported escape sequence '\\\\" + escaped + "'.");
                }
            } else {
                value.append(c);
            }
        }
        if (current() == '\0') error("Unterminated string.");
        advance();
        tokens.add(new Token(TokenType.STRING, value.toString(), tokenLine, tokenColumn));
    }

    private void scanNumber() {
        while (isDigit(current())) advance();
        if (current() == '.' && isDigit(peek())) {
            advance();
            while (isDigit(current())) advance();
        }
        add(TokenType.NUMBER);
    }

    private void scanIdentifier() {
        while (isAlphaNumeric(current())) advance();
        String word = source.substring(start, cursor);
        TokenType type;
        switch (word) {
            case "make": type = TokenType.MAKE; break;
            case "number": type = TokenType.NUMBER_TYPE; break;
            case "text": type = TokenType.TEXT_TYPE; break;
            case "boolean": type = TokenType.BOOLEAN_TYPE; break;
            case "show": type = TokenType.SHOW; break;
            case "if": type = TokenType.IF; break;
            case "else": type = TokenType.ELSE; break;
            case "while": type = TokenType.WHILE; break;
            case "true": type = TokenType.TRUE; break;
            case "false": type = TokenType.FALSE; break;
            default: type = TokenType.IDENTIFIER;
        }
        add(type);
    }

    private boolean isDigit(char c) { return c >= '0' && c <= '9'; }
    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }
    private boolean isAlphaNumeric(char c) { return isAlpha(c) || isDigit(c); }
}
