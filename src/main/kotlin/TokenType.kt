enum class TokenType {
    // Single-character tokens
    LEFT_PAREN, RIGHT_PAREN, LEFT_BRACE, RIGHT_BRACE,
    COMMA, DOT, MINUS, PLUS, SEMICOLON, SLASH, STAR,

    // One or two character tokens
    BANG, BANG_EQUAL,
    EQUAL, EQUAL_EQUAL,
    GREATER, GREATER_EQUAL,
    LESS, LESS_EQUAL,

    // Literals
    IDENTIFIER, STRING, NUMBER,

    // Keywords
    AND, ELSE, FALSE, FUN, FOR, IF, NIL, OR,
    PRINT, RETURN, TRUE, VAR, WHILE,
    STATE, GOTO, REQUIRES, INPUT, GLOBAL,
    // Native string functions
    LEN, TRIM, TO_LOWER, TO_UPPER, STARTS_WITH, TO_NUMBER, CONTAINS,
    REPLACE, CHECKPOINT, ROLLBACK, COMMIT,
    // Runtime introspection
    TRACE,
    // Global persistence
    SAVE_GLOBALS, LOAD_GLOBALS,
    

    EOF
}