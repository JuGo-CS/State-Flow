internal class NativeFunction(
    val arity: Int,
    val run: (List<Any?>, Token, NativeRuntime) -> Any?
)

internal class NativeRuntime(
    private val environment: Environment,
    private val interpreter: Interpreter
) {
    private var checkpoint: Map<String, Any?>? = null

    fun checkpoint(at: Token) {
        if (checkpoint != null) {
            throw RuntimeError(at, "Cannot create a checkpoint while another checkpoint is active.")
        }
        checkpoint = environment.saveGlobals()
    }

    fun rollback(at: Token) {
        val savedGlobals = checkpoint
            ?: throw RuntimeError(at, "Cannot rollback without an active checkpoint.")
        environment.loadGlobals(savedGlobals)
        checkpoint = null
    }

    fun commit(at: Token) {
        if (checkpoint == null) {
            throw RuntimeError(at, "Cannot commit without an active checkpoint.")
        }
        checkpoint = null
    }

    fun getDefinedGlobals(): Map<String, Any?> = environment.getDefinedGlobals()

    fun isGlobalDefined(name: String): Boolean = environment.isGlobalDefined(name)

    fun assignGlobal(name: String, value: Any?) {
        environment.assignGlobal(Token(TokenType.IDENTIFIER, name, null, 0), value)
    }

    fun trace(): String = interpreter.stateTrace()

    fun saveGlobals(at: Token, filename: String) = interpreter.saveGlobals(at, filename, this)

    fun loadGlobals(at: Token, filename: String): Boolean = interpreter.loadGlobals(at, filename, this)
}

internal object Natives {
    private val decimalNumberPattern = Regex("[+-]?[0-9]+(?:\\.[0-9]+)?")

    val functions: Map<TokenType, NativeFunction> = mapOf(
        TokenType.CONTAINS to NativeFunction(2, ::contains),
        TokenType.REPLACE to NativeFunction(3, ::replace),
        TokenType.CHECKPOINT to NativeFunction(0, ::checkpoint),
        TokenType.ROLLBACK to NativeFunction(0, ::rollback),
        TokenType.COMMIT to NativeFunction(0, ::commit),
        TokenType.LEN to NativeFunction(1, ::len),
        TokenType.TRIM to NativeFunction(1, ::trim),
        TokenType.TO_LOWER to NativeFunction(1, ::toLower),
        TokenType.TO_UPPER to NativeFunction(1, ::toUpper),
        TokenType.STARTS_WITH to NativeFunction(2, ::startsWith),
        TokenType.TO_NUMBER to NativeFunction(1, ::toNumber),
        TokenType.TRACE to NativeFunction(0, ::trace),
        TokenType.SAVE_GLOBALS to NativeFunction(1, ::saveGlobals),
        TokenType.LOAD_GLOBALS to NativeFunction(1, ::loadGlobals),
    )

    private fun contains(args: List<Any?>, at: Token, runtime: NativeRuntime): Boolean {
        val text = checkString(at, args[0], "contains", "first")
        val piece = checkString(at, args[1], "contains", "second")
        if (piece.isEmpty()) throw RuntimeError(at, "contains needs a non-empty piece of text.")
        return text.contains(piece)
    }

    private fun replace(args: List<Any?>, at: Token, runtime: NativeRuntime): String {
        val text = args[0]
        val from = args[1]
        val to = args[2]
        if (text !is String || from !is String || to !is String) {
            throw RuntimeError(at, "replace expects three strings.")
        }
        if (from.isEmpty()) throw RuntimeError(at, "replace needs a non-empty piece of text to find.")
        return text.replaceFirst(from, to)
    }

    private fun checkpoint(args: List<Any?>, at: Token, runtime: NativeRuntime): Any? {
        runtime.checkpoint(at)
        return null
    }

    private fun rollback(args: List<Any?>, at: Token, runtime: NativeRuntime): Any? {
        runtime.rollback(at)
        return null
    }

    private fun commit(args: List<Any?>, at: Token, runtime: NativeRuntime): Any? {
        runtime.commit(at)
        return null
    }

    private fun len(args: List<Any?>, at: Token, runtime: NativeRuntime): Double =
        checkString(at, args[0], "len").length.toDouble()

    private fun trim(args: List<Any?>, at: Token, runtime: NativeRuntime): String =
        checkString(at, args[0], "trim").trim()

    private fun toLower(args: List<Any?>, at: Token, runtime: NativeRuntime): String =
        checkString(at, args[0], "toLower").lowercase()

    private fun toUpper(args: List<Any?>, at: Token, runtime: NativeRuntime): String =
        checkString(at, args[0], "toUpper").uppercase()

    private fun startsWith(args: List<Any?>, at: Token, runtime: NativeRuntime): Boolean {
        val text = checkString(at, args[0], "startsWith", "first")
        val prefix = checkString(at, args[1], "startsWith", "second")
        return text.startsWith(prefix)
    }

    private fun toNumber(args: List<Any?>, at: Token, runtime: NativeRuntime): Double {
        val text = checkString(at, args[0], "toNumber").trim()
        val number = if (decimalNumberPattern.matches(text)) text.toDoubleOrNull() else null
        return number?.takeIf { it.isFinite() }
            ?: throw RuntimeError(at, "Function 'toNumber' cannot convert '$text' to a number.")
    }

    private fun trace(args: List<Any?>, at: Token, runtime: NativeRuntime): String =
        runtime.trace()

    private fun saveGlobals(args: List<Any?>, at: Token, runtime: NativeRuntime): Any? {
        val filename = checkString(at, args[0], "saveGlobals")
        runtime.saveGlobals(at, filename)
        return null
    }

    private fun loadGlobals(args: List<Any?>, at: Token, runtime: NativeRuntime): Boolean {
        val filename = checkString(at, args[0], "loadGlobals")
        return runtime.loadGlobals(at, filename)
    }

    private fun checkString(at: Token, arg: Any?, functionName: String, position: String = "only"): String {
        if (arg !is String) {
            throw RuntimeError(at, "Function '$functionName' expects a string as its $position argument, got ${typeName(arg)}.")
        }
        return arg
    }

    private fun typeName(value: Any?): String = when (value) {
        null -> "nil"
        is Boolean -> "boolean"
        is Double -> "number"
        is String -> "string"
        else -> "unknown"
    }
}
