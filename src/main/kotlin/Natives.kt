internal class NativeFunction(
    val arity: Int,
    val run: (List<Any?>, Token) -> Any?
)

internal object Natives {
    val functions: Map<TokenType, NativeFunction> = mapOf(
        TokenType.CONTAINS to NativeFunction(2) { args, at ->
            val text = args[0]
            val piece = args[1]
            if (text !is String || piece !is String) {
                throw RuntimeError(at, "contains expects two strings.")
            }
            if (piece.isEmpty()) throw RuntimeError(at, "contains needs a non-empty piece of text.")
            text.contains(piece)
        },
        TokenType.REPLACE to NativeFunction(3) { args, at ->
            val text = args[0]
            val from = args[1]
            val to = args[2]
            if (text !is String || from !is String || to !is String) {
                throw RuntimeError(at, "replace expects three strings.")
            }
            if (from.isEmpty()) throw RuntimeError(at, "replace needs a non-empty piece of text to find.")
            text.replaceFirst(from, to)
        }
    )
}
