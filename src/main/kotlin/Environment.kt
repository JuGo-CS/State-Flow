class Environment(private val enclosing: Environment? = null) {
    private val values = HashMap<String, Any?>()
    private val globals: HashMap<String, Any?> = enclosing?.globals ?: HashMap()

    // create or overwrite a binding in THIS scope only (never looks outward)
    fun defineLocal(name: String, value: Any?) {
        values[name] = value
    }

    // true if this scope itself already has the name (does not look outward)
    fun isDefinedHere(name: String): Boolean = values.containsKey(name)

    // true if this scope or one of its enclosing local scopes has the name
    fun isDefinedInChain(name: String): Boolean =
        isDefinedHere(name) || enclosing?.isDefinedInChain(name) == true

    // read a variable, searching outward through enclosing scopes
    fun getLocal(name: Token): Any? {
        // found here
        if (values.containsKey(name.lexeme)) return values[name.lexeme]
        // not here: ask the surrounding scope
        if (enclosing != null) return enclosing.getLocal(name)
        // nowhere
        throw RuntimeError(name, "Undefined variable '${name.lexeme}'.")
    }

    // update an existing variable, searching outward. Never creates one.
    fun assignLocal(name: Token, value: Any?) {
        // found here: update it
        if (values.containsKey(name.lexeme)) {
            values[name.lexeme] = value
            return
        }
        // not here: update it in the surrounding scope
        if (enclosing != null) {
            enclosing.assignLocal(name, value)
            return
        }
        // nowhere: assignment does not create a variable
        throw RuntimeError(name, "Undefined variable '${name.lexeme}'.")
    }

    // get all variables defined in THIS scope (not enclosing scopes)
    fun getDefinedInThisScope(): Map<String, Any?> = values.toMap()

    // get all globals (the store is shared by every scope)
    fun getDefinedGlobals(): Map<String, Any?> = globals.toMap()

    fun defineGlobal(name: String, value: Any?) {
        globals[name] = value
    }

    fun isGlobalDefined(name: String): Boolean = globals.containsKey(name)

    fun getGlobal(name: Token): Any? {
        if (globals.containsKey(name.lexeme)) return globals[name.lexeme]
        throw RuntimeError(name, "Undefined variable '${name.lexeme}'.")
    }

    fun assignGlobal(name: Token, value: Any?) {
        if (!globals.containsKey(name.lexeme)) {
            throw RuntimeError(name, "Undefined variable '${name.lexeme}'.")
        }
        globals[name.lexeme] = value
    }

    fun saveGlobals(): Map<String, Any?> = HashMap(globals)

    fun loadGlobals(snapshot: Map<String, Any?>) {
        globals.clear()
        globals.putAll(snapshot)
    }
}