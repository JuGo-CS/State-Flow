open class Parser(private val tokens: List<Token>) {
    private var current = 0

    var hadError = false
        protected set

    protected class ParseError : RuntimeException()

    // lab 2 entry point
    fun parse(): Program {
        val expressions = mutableListOf<Expr>()
        while (!isAtEnd()) {
            try {
                expressions.add(expression())
                consume(TokenType.SEMICOLON, "Expect ';' after expression.")
            } catch (error: ParseError) {
                synchronize()   // consume a token
            }
        }
        return Program(expressions)
    }

    protected fun expression(): Expr = assignment()

    private fun assignment(): Expr {
        val expr = logicalOr()

        if (match(TokenType.EQUAL)) {
            val equals = previous()
            val value = assignment()   // recursive, so a = b = c is right-associative
            if (expr is Expr.Variable) {
                return Expr.Assign(expr.name, value)
            }
            error(equals, "Invalid assignment target.")   // reported, not thrown
        }

        return expr
    }

    private fun logicalOr(): Expr {
        var expr = logicalAnd()
        while (match(TokenType.OR)) {
            val operator = previous()
            val right = logicalAnd()
            expr = Expr.Logical(expr, operator, right)
        }
        return expr
    }

    private fun logicalAnd(): Expr {
        var expr = equality()
        while (match(TokenType.AND)) {
            val operator = previous()
            val right = equality()
            expr = Expr.Logical(expr, operator, right)
        }
        return expr
    }

    private fun equality(): Expr {
        var expr = comparison()
        while (match(TokenType.BANG_EQUAL, TokenType.EQUAL_EQUAL)) {
            val operator = previous()
            val right = comparison()
            expr = Expr.Binary(expr, operator, right)
        }
        return expr
    }

    private fun comparison(): Expr {
        var expr = term()
        while (match(
                TokenType.GREATER, TokenType.GREATER_EQUAL,
                TokenType.LESS, TokenType.LESS_EQUAL
            )
        ) {
            val operator = previous()
            val right = term()
            expr = Expr.Binary(expr, operator, right)
        }
        return expr
    }

    private fun term(): Expr {
        var expr = factor()
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            val operator = previous()
            val right = factor()
            expr = Expr.Binary(expr, operator, right)
        }
        return expr
    }

    private fun factor(): Expr {
        var expr = unary()
        while (match(TokenType.SLASH, TokenType.STAR)) {
            val operator = previous()
            val right = unary()
            expr = Expr.Binary(expr, operator, right)
        }
        return expr
    }

    private fun unary(): Expr {
        if (match(TokenType.BANG, TokenType.MINUS)) {
            val operator = previous()
            val right = unary()
            return Expr.Unary(operator, right)
        }
        return primary()
    }

    private fun primary(): Expr {
        if (match(TokenType.FALSE)) return Expr.Literal(false)
        if (match(TokenType.TRUE)) return Expr.Literal(true)
        if (match(TokenType.NIL)) return Expr.Literal(null)

        if (match(TokenType.NUMBER, TokenType.STRING)) {
            return Expr.Literal(previous().literal)
        }

        if (match(TokenType.IDENTIFIER)) {
            return Expr.Variable(previous())
        }

        if (match(TokenType.INPUT)) {
            val keyword = previous()
            consume(TokenType.LEFT_PAREN, "Expect '(' after 'input'.")
            var prompt: Expr? = null
            if (!check(TokenType.RIGHT_PAREN)) {
                prompt = expression()
            }
            consume(TokenType.RIGHT_PAREN, "Expect ')' after input prompt.")
            return Expr.Input(keyword, prompt)
        }

        // Native string functions: len, trim, toLower, toUpper, startsWith, contains
        // Runtime introspection: trace
        // Global persistence
        if (match(
                TokenType.LEN, TokenType.TRIM, TokenType.TO_LOWER, TokenType.TO_UPPER,
                TokenType.STARTS_WITH, TokenType.CONTAINS,
                TokenType.TRACE,
                TokenType.SAVE_GLOBALS, TokenType.LOAD_GLOBALS
            )
        ) {
            val keyword = previous()
            consume(TokenType.LEFT_PAREN, "Expect '(' after '${keyword.lexeme}'.")
            val arguments = mutableListOf<Expr>()
            if (!check(TokenType.RIGHT_PAREN)) {
                do {
                    if (arguments.size >= 255) {
                        throw error(peek(), "Can't have more than 255 arguments.")
                    }
                    arguments.add(expression())
                } while (match(TokenType.COMMA))
            }
            consume(TokenType.RIGHT_PAREN, "Expect ')' after arguments.")
            return Expr.Call(keyword, arguments)
        }

        if (match(TokenType.LEFT_PAREN)) {
            val expr = expression()
            consume(TokenType.RIGHT_PAREN, "Expect ')' after expression.")
            return Expr.Grouping(expr)
        }

        throw error(peek(), "Expect expression.")
    }

    // helpers (protected so StatementParser can use them)

    protected fun peek(): Token = tokens[current]

    protected fun previous(): Token = tokens[current - 1]

    protected fun isAtEnd(): Boolean = peek().type == TokenType.EOF

    protected fun advance(): Token {
        if (!isAtEnd()) current++
        return previous()
    }

    protected fun check(type: TokenType): Boolean {
        if (isAtEnd()) return false
        return peek().type == type
    }

    protected fun match(vararg types: TokenType): Boolean {
        for (type in types) {
            if (check(type)) {
                advance()
                return true
            }
        }
        return false
    }

    protected fun consume(type: TokenType, message: String): Token {
        if (check(type)) return advance()
        throw error(peek(), message)
    }

    protected fun error(token: Token, message: String): ParseError {
        hadError = true
        if (token.type == TokenType.EOF) {
            System.err.println("[line ${token.line}] Error at end: $message")
        } else {
            System.err.println("[line ${token.line}] Error at '${token.lexeme}': $message")
        }
        return ParseError()
    }

    protected fun synchronize() {
        advance()
        while (!isAtEnd()) {
            if (previous().type == TokenType.SEMICOLON) return
            when (peek().type) {
                TokenType.STATE, TokenType.GLOBAL, TokenType.FUN, TokenType.VAR,
                TokenType.FOR, TokenType.IF, TokenType.WHILE, TokenType.PRINT,
                TokenType.RETURN, TokenType.GOTO, TokenType.REQUIRES -> return

                else -> {}
            }
            advance()
        }
    }
}