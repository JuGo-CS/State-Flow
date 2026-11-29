import java.util.HashMap

// Static state graph extraction for --flow CLI flag
class StateGraph(statements: List<Statement>) {
    private val states = HashMap<String, Statement.State>()
    private val stateOrder = mutableListOf<String>()

    init {
        for (s in statements) {
            if (s is Statement.State) {
                states[s.name.lexeme] = s
                stateOrder.add(s.name.lexeme)
            }
        }
    }

    // Build static state graph from parsed states (declaration order)
    fun buildFlowGraph(): String {
        val lines = mutableListOf<String>()

        for (stateName in stateOrder) {
            val state = states[stateName]!!
            val targets = collectGotoTargets(state.body)

            if (targets.isEmpty()) {
                lines.add("$stateName -> (none)")
            } else {
                lines.add("$stateName -> ${targets.joinToString(", ")}")
            }
        }

        return lines.joinToString("\n")
    }

    // Collect unique goto targets from a state's body (in order of first appearance)
    private fun collectGotoTargets(statements: List<Statement>): List<String> {
        val targets = mutableListOf<String>()
        val seen = mutableSetOf<String>()

        fun collect(stmts: List<Statement>) {
            for (s in stmts) {
                when (s) {
                    is Statement.Goto -> {
                        val target = s.target.lexeme
                        if (!seen.contains(target)) {
                            seen.add(target)
                            targets.add(target)
                        }
                    }
                    is Statement.Block -> collect(s.statements)
                    is Statement.If -> {
                        collect(listOf(s.thenBranch))
                        s.elseBranch?.let { collect(listOf(it)) }
                    }
                    is Statement.While -> collect(listOf(s.body))
                    else -> {} // Expression, Print, Var, Global, State, Requires don't contain gotos
                }
            }
        }

        collect(statements)
        return targets
    }

    // Build Mermaid state diagram (static, no runtime counts)
    fun buildMermaidDiagram(): String {
        val lines = mutableListOf<String>()

        lines.add("stateDiagram")
        lines.add("    [*] --> START")

        for (stateName in stateOrder) {
            val state = states[stateName]!!
            val targets = collectGotoTargets(state.body)

            for (target in targets) {
                lines.add("    $stateName --> $target")
            }
        }

        lines.add("    END --> [*]")

        return lines.joinToString("\n")
    }
}