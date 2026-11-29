internal class NativeFunction(
    val arity: Int,
    val run: (List<Any?>, Token, NativeRuntime) -> Any?
)

internal class NativeRuntime(private val environment: Environment) {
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
}

internal object Natives {
    val functions: Map<TokenType, NativeFunction> = mapOf(
        TokenType.CONTAINS to NativeFunction(2) { args, at, _ ->
            val text = args[0]
            val piece = args[1]
            if (text !is String || piece !is String) {
                throw RuntimeError(at, "contains expects two strings.")
            }
            if (piece.isEmpty()) throw RuntimeError(at, "contains needs a non-empty piece of text.")
            text.contains(piece)
        },
        TokenType.REPLACE to NativeFunction(3) { args, at, _ ->
            val text = args[0]
            val from = args[1]
            val to = args[2]
            if (text !is String || from !is String || to !is String) {
                throw RuntimeError(at, "replace expects three strings.")
            }
            if (from.isEmpty()) throw RuntimeError(at, "replace needs a non-empty piece of text to find.")
            text.replaceFirst(from, to)
        },
        TokenType.CHECKPOINT to NativeFunction(0) { _, at, runtime ->
            runtime.checkpoint(at)
            null
        },
        TokenType.ROLLBACK to NativeFunction(0) { _, at, runtime ->
            runtime.rollback(at)
            null
        },
        TokenType.COMMIT to NativeFunction(0) { _, at, runtime ->
            runtime.commit(at)
            null
        },
    )
}
