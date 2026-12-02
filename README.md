# State Flow

## Creators

- Leona Mae Q. Blancaflor / [github-leoleom](https://github.com/leoleom)
- Kenneth G. Mondejar / [github-JuGo-CS](https://github.com/JuGo-CS)


## Overview

StateFlow is an imperative, dynamically typed language designed for programs that naturally operate through different stages or states. Its main idea is to make the current execution state of a program and the transitions between states explicit through `state` and `goto` constructs. The current implementation supports variables, scoped blocks, state parameters, requirements, conditionals, loops, short-circuit logical operators, and output. Variables and state arguments do not require declared types. StateFlow is intended for programs such as transaction workflows, menu-driven programs, and other programs where execution naturally moves between different stages.

## Host language and build

- Host language: Kotlin
- Version metadata: 2.0.20
- Build: `./build.sh`
- Requires a JDK and Python 3 (the test harness is a Python script). Run `./build.sh` once before using `./run`.

## Running it

| Command | What it does |
|---|---|
| `./run <file>` | Executes a state-flow program with statements and control flow. |
| `./run --tokenize <file>` | Scans the source file and prints its token stream. |
| `./run --parse <file>` | Parses the file and prints one tree per `;`-terminated expression, in prefix parenthesized form. |
| `./run --eval <file>` | Parses the file, then evaluates each expression in order and prints its value, one per line. A lexical or syntax error rejects the whole file before anything runs (exit 65). A runtime error stops evaluation (exit 70). |
| `./run` | Starts the REPL: reads one line of input at a time, evaluates it and prints each expression's value (same output as `--eval`, applied per line). Each expression must end with `;`, e.g. `1 + 2;`. A syntax or runtime error prints its message and returns the prompt. Variables persist across lines. |

Any other combination of arguments prints a usage line to stderr and exits with code 64.

## Exit codes
- 0 - A successful scan, parse, or evaluation exits with code 0.
- 64 - Incorrect command-line usage, such as an unknown flag or the wrong number of arguments.
- 65 - The file was read successfully, but scanning, parsing, or static state-flow checking found an error. Rejected programs do not execute.
- 66 - The program could not read the file, such as when the file does not exist or cannot be opened.
- 70 - The file scanned and parsed successfully, but evaluation failed with a runtime error (for example, `-"hi"` or `1 / 0`).

Runtime errors are reported after evaluation has started, in this format:

```
[line 2] Runtime error: Operand must be a number.
```

The line is the line of the operator (or variable name) that failed. The messages are:

- `Operand must be a number.` (unary `-`)
- `Operands must be numbers.` (`-`, `*`, `/`, `<`, `<=`, `>`, `>=`)
- `Operands must be two numbers or at least one string.` (`+`)
- `Division by zero.`
- `Undefined variable 'x'.`

Static errors (lexical, syntax, or state-flow checks) reject the whole file before anything runs, with empty stdout. A runtime error is different: values printed before the failing operation stay printed, execution stops, and the exit code is 70. In the REPL a runtime error prints its message and returns the prompt.

## File extension

StateFlow source files use the `.sf` extension.

## Lexical structure

### Keywords
The following words are reserved and cannot be used as identifiers.

| Keyword | Purpose |
| :--- | :--- |
| **state** | Declares a program state. |
| **goto** | Transitions execution to another state. |
| **requires** | Declares a condition that must hold when a state is entered; if it does not, the program stops with a runtime error. |
| **var** | Declares a variable. |
| **global** | Declares a variable as used in multiple states. |
| **if** | Executes a statement when its condition is truthy. |
| **else** | Selects the alternative branch of an `if`. |
| **while** | Repeats a statement while its condition is truthy. |
| **for** | Runs an initializer, condition, increment, and loop body. |
| **print** | Outputs a value. |
| **input** | Reads a line of input, optionally displaying a prompt. |
| **true** | Boolean literal representing true. |
| **false** | Boolean literal representing false. |
| **nil** | Represents the absence of a value. |
| **and** | Short-circuit logical AND. |
| **or** | Short-circuit logical OR. |
| **contains** | Returns whether one string contains another; called as `contains(text, piece)`. |
| **replace** | Replaces the first matching substring; called as `replace(text, from, to)`. |
| **len** | Returns the length of a string; called as `len(text)`. |
| **trim** | Returns the string with leading and trailing whitespace removed; `trim(text)`. |
| **toLower** | Returns the string in lowercase; `toLower(text)`. |
| **toUpper** | Returns the string in uppercase; `toUpper(text)`. |
| **startsWith** | Returns whether a string begins with a prefix; `startsWith(text, prefix)`. |
| **toNumber** | Converts a trimmed decimal number string to a number; `toNumber(text)`. |
| **trace** | Returns the states visited so far, joined by `" -> "`; `trace()`. |
| **saveGlobals** | Writes all globals to a file; `saveGlobals(filename)`. |
| **loadGlobals** | Reads globals back from a file, returning whether it existed; `loadGlobals(filename)`. |
| **checkpoint** | Saves the current global values for a transaction, replacing the previous checkpoint if one is active. |
| **rollback** | Restores global values saved by `checkpoint()`. |
| **commit** | Keeps global changes and clears the active checkpoint. |

### Operators

| Operator | Category | Operands | Associativity | Precedence |
|---|---|---|---|---|
| `!` | logical | unary | right | 7 (tightest, with grouping/literals) |
| `-` | arithmetic | unary (negation) | right | 7 |
| `*` | arithmetic | binary | left | 6 |
| `/` | arithmetic | binary | left | 6 |
| `+` | arithmetic | binary | left | 5 |
| `-` | arithmetic | binary | left | 5 |
| `>` | comparison | binary | left | 4 |
| `>=` | comparison | binary | left | 4 |
| `<` | comparison | binary | left | 4 |
| `<=` | comparison | binary | left | 4 |
| `!=` | equality | binary | left | 3 |
| `==` | equality | binary | left | 3 |
| `and` | logical | binary | left | 2 |
| `or` | logical | binary | left | 1 |
| `=` | assignment | binary | right | 0 (loosest) |

Precedence numbers follow the grammar below: level 0 (`assignment`) is the loosest, then `or`, `and`, equality, comparison, arithmetic, and unary. Lower numbers are looser.

### Literals

| Kind | Syntax | Produces |
|---|---|---|
| Number | `42`, `3.14` | A numeric literal (double-precision). No leading-dot decimals (`.42` scans as DOT then NUMBER), no trailing-dot folding (`42.` scans as NUMBER then DOT), no underscore separators, and no unary-minus folding (`-5` scans as MINUS then NUMBER). |
| String | `"hello"` | A string literal. Supports `\n`, `\t`, `\\`, `\"` escapes and legal multi-line strings. An unrecognized escape sequence is a lexical error. Empty string `""` is legal. |
| Boolean | `true`, `false` | A boolean literal |
| Nil | `nil` | A nil value |


### Identifiers

- Start characters: (A-Z, a-z) and underscore (_)
- Continue characters: Letters, digits (0-9), and underscore (_)
- Case-sensitive: Yes
- Identifiers cannot be reserved keywords.
- Executable files must contain a state named START, which serves as the program's entry point.
- Executable files must contain a state named END, which serves as the program's end state.
- START and END are reserved state names and cannot be redefined.
- Every state except END must explicitly specify a transition using goto <state>.
- A goto statement must reference an existing state.

### Comments

- Line comments: `//`
- Block comments: Not supported
- Nesting: Not supported
- [Harness note: comment_prefix in tests/*/manifest.json is set to the
  token above.]

## Whitespace and termination

- Whitespace significant: No
- Statement terminator: `;`
- Block delimiters: `{` and `}`
- Grouping delimiters: `(` and `)`

## Token output format


Each token prints as one line with four fields:

```
Token(type=VAR, lexeme=var, literal=null, line=1)
```

| Field | Meaning |
|---|---|
| `type` | The token's category, such as `VAR`, `IDENTIFIER`, `NUMBER` or `PLUS`. |
| `lexeme` | The exact source text the token was scanned from. For strings it includes the surrounding quotes and unprocessed escapes, e.g. `"hi\n"`. The `EOF` token has an empty lexeme. |
| `literal` | The token's value, or `null` if it has none. `NUMBER` tokens carry a Kotlin `Double` (`42` is `42.0`). `STRING` tokens carry the string contents without quotes, with escapes resolved. Every other token, including `true`, `false` and `nil`, has `null`. |
| `line` | The line number the token ends on, counting from 1. A string that spans several lines reports the line of its closing quote. |

## Grammar

```
program    -> ( globalDecl | stateDecl )* EOF
globalDecl -> "global" IDENTIFIER ( "=" expression )? ";"
stateDecl  -> "state" IDENTIFIER ( "(" parameters? ")" )? "{" stateItem* "}"
parameters -> IDENTIFIER ( "," IDENTIFIER )*
stateItem  -> varDecl | statement
varDecl    -> "var" IDENTIFIER ( "=" expression )? ";"
statement  -> printStmt | expressionStmt | block | gotoStmt | requiresStmt
           | ifStmt | whileStmt | forStmt
printStmt  -> "print" expression ";"
expressionStmt -> expression ";"
block      -> "{" stateItem* "}"
gotoStmt   -> "goto" IDENTIFIER ( "(" arguments? ")" )? ";"
arguments  -> expression ( "," expression )*
requiresStmt -> "requires" expression ";"
ifStmt     -> "if" "(" expression ")" statement ( "else" statement )?
whileStmt  -> "while" "(" expression ")" statement
forStmt    -> "for" "(" ( varDecl | expressionStmt | ";" )
              expression? ";" expression? ")" statement
expression -> assignment
assignment -> IDENTIFIER "=" assignment | logicOr
logicOr    -> logicAnd ( "or" logicAnd )*
logicAnd   -> equality ( "and" equality )*
equality   -> comparison ( ( "!=" | "==" ) comparison )*
comparison -> term ( ( ">" | ">=" | "<" | "<=" ) term )*
term       -> factor ( ( "-" | "+" ) factor )*
factor     -> unary ( ( "/" | "*" ) unary )*
unary      -> ( "!" | "-" ) unary | primary
primary    -> NUMBER | STRING | IDENTIFIER | "true" | "false" | "nil" | "(" expression ")"
```

The normal `./run <file>` path accepts top-level `global` and `state` declarations. A state body accepts local `var` declarations and the statements shown in the grammar. `for` is desugared to a scoped block and `while` loop. `requires` must appear directly at the beginning of a state body, before other statements. The checker requires exactly one `START` and `END`, checks state transitions and their argument counts, and rejects `goto` in `END`.

`./run --parse` and `./run --eval` use the same expression grammar: each expression is terminated by `;`. The `assignment` rule is right-recursive, so `a = b = c` means `a = (b = c)`. The left side of `=` must be a plain identifier; otherwise parsing reports `Invalid assignment target.` `and` binds more tightly than `or`. The REPL accepts local `var` declarations and supported statements/expressions, but not file-level `global` or `state` declarations.

## Parse output format

```
(+ 1.0 (* 2.0 3.0))
```

- Groupings print as: `(group <expr>)`
- Numbers print as: Kotlin's default `Double.toString()` -- a whole number keeps its decimal point, e.g. `2.0`, not `2`
- Strings print as their raw content, with no surrounding quotes, e.g. `hello`
- Booleans print as `true` / `false`; `nil` prints as `nil`
- Variables print as their name, e.g. `x`
- Assignments print as `(= <name> <expr>)`, e.g. `x = 1;` prints `(= x 1.0)`

## Expression-file rule (`--parse` and `--eval`)

In the expression-only modes, every expression must be terminated by `;`, including the last one. Newlines are ignored, so one expression may span several lines and several expressions may share a line. `--parse` prints one tree per expression. The normal statement runner instead parses a complete state program.

- A missing `;` is a syntax error: `Expect ';' after expression.`
- A stray `;` with no expression before it (e.g. `;;`) is a syntax error: `Expect expression.`
- An empty expression file (or one holding only comments) is valid. An executable state program must define `START` and `END`.
- The REPL accepts one input line at a time; each expression or statement must be complete on that line.

## Semantics

### Values and types

StateFlow is dynamically typed, so variables and state parameters do not
require declared types. The runtime supports the following value kinds:

- **Numbers** — represented as Kotlin `Double` values. Whole-number literals such
  as `42` are therefore represented as `42.0` internally.
- **Strings** — represented as Kotlin `String` values.
- **Booleans** — represented by the `true` and `false` values.
- **Nil** — represents the absence of a value and is represented as Kotlin
  `null`.

At runtime every value is held as a Kotlin `Any?` that is a `Double`, a
`String`, a `Boolean` or `null`. The evaluator finds out which one it has with
runtime checks (`isDouble`, `isString`, and so on), which is what lets `+`
choose between addition and concatenation.

### Value printing

- **Numbers:** a whole number prints without a decimal point (`5`, not `5.0`; `-3`, not `-3.0`). Any other number prints its shortest decimal form (`2.5`). Numbers of magnitude 10^15 or more, and very small fractions, fall back to Kotlin's scientific form (e.g. `1.0E15`). This differs from `--parse`, which prints number literals as `2.0` (see Parse output format).
- **Nil:** printed as `nil`.
- **Strings:** printed as their contents without surrounding quotation marks.
- **Booleans:** printed as `true` or `false`.

### Truthiness

The values `nil`, `false`, the number `0` and the empty string `""` are false
in a condition. Every other value is true, including `-1`, `"0"`, `" "` and
`"false"`. The `!` operator applies this rule and always returns a boolean:
`!0` is `true` and `!"a"` is `false`. The same rule is used by `if`, `while`,
`for`, and logical operators. Equality does not use truthiness: `0 == false`
is `false`.

### Operator semantics

- **Arithmetic:** `-`, `*`, `/` and unary `-` accept numbers only. Any other
  operand type is a runtime error.
- **`+` on strings:** `+` is the language's one overloaded operator. If either
  operand is a string, the result is concatenation, and the other operand is
  converted to text with the value-printing rules above: `"n: " + 5` is
  `n: 5` and `"a" + nil` is `anil`. If both operands are numbers it adds.
- **Mixed types:** `+` on any other combination (e.g. `1 + true`, `nil + nil`)
  is a runtime error, and so is any mix of types for `-`, `*`, `/` and the
  comparisons. Only `+` converts. `+` is left-associative, so `1 + 2 + "a"`
  is `3a` while `"a" + 1 + 2` is `a12`.
- **Comparison:** `<`, `<=`, `>` and `>=` accept numbers only. Comparing
  strings is a runtime error.
- **Equality across types:** `==` and `!=` never fail. Values of different
  types are never equal (`1 == "1"` and `0 == false` are both `false`);
  `nil == nil` is `true`. No conversion happens.
- **Division by zero:** a runtime error, `Division by zero.` It is not
  `Infinity`, so a bad calculation stops the program.
- **Logical operators:** `and` evaluates its right operand only when the left
  operand is truthy; `or` evaluates it only when the left operand is falsey.
  Both return one of their operands: `and` returns the falsey left operand or
  the right operand, while `or` returns the truthy left operand or the right
  operand. This makes them short-circuiting and allows expressions such as
  `false and (1 / 0)` without evaluating the division.
- **Evaluation order:** operands are evaluated left to right. Non-logical
  binary operators evaluate both operands before applying the operator.
- **Assignment:** `a = b = 3;` assigns `3` to `b`, then to `a`, and produces
  `3`. The right side is evaluated before the assignment happens.

### Built-in string calls

`contains(text, piece)` requires two strings and returns `true` when `piece`
occurs anywhere in `text`. The search piece cannot be empty.
`replace(text, from, to)` requires three strings and returns a copy of `text`
with only the first occurrence of `from` replaced by `to`. The search text
cannot be empty.

`len(text)` returns the string's length as a number. `trim(text)` removes
leading and trailing whitespace. `toLower(text)` and `toUpper(text)` change
case. `startsWith(text, prefix)` returns `true` when `text` begins with
`prefix`. `toNumber(text)` trims whitespace and converts a signed decimal
number string (for example, `"42"`, `"-3.25"`, or `" 5 "`). It accepts digits
with an optional fractional part; exponent notation, malformed text, and
values outside the finite number range are rejected with a runtime error.
Every one of these requires string arguments; a non-string argument is a
runtime error. Passing the wrong number of arguments is also a runtime error
(exit 70), reported as `Function expects N argument(s) but got M.`

### Runtime introspection and persistence

`trace()` returns the state names entered so far in this run, joined by
`" -> "`, e.g. `START -> MID -> END`. `saveGlobals(filename)` writes every
global as `name|type|value` lines and returns `nil`; `loadGlobals(filename)`
reads them back, updating only globals that are already declared and returning
`true`, or `false` when the file does not exist.

### Global transactions

`checkpoint()` saves a copy of all global values. `rollback()` restores those
values and clears the checkpoint, while `commit()` keeps the current values
and clears it. A checkpoint remains active across state transitions. Calling
`checkpoint()` again replaces the active checkpoint with a new snapshot of the
current global values. Calling `rollback()` or `commit()` without an active
checkpoint is a runtime error. These operations affect globals only;
state-local variables and parameters are not restored. Runtime errors do not
automatically roll back an active checkpoint.

### Scope and bindings

StateFlow distinguishes between state-local variables, state parameters, and
explicitly declared global variables.

- **State-local variables:** A variable declared inside a state is accessible
  in that state and its nested blocks. Leaving a block or state restores the
  enclosing scope; state-local variables are not visible in another state.
- **State parameters:** A state may explicitly receive values through its
  parameters. These provide a controlled way of passing state-specific data
  between states rather than allowing one state to directly access another
  state's local variables.
- **Global variables:** A variable is shared across states only when it is
  explicitly declared as global. Variables are not automatically global merely
  because they are declared outside a particular state.
- **Redeclaration in the same scope:** a duplicate `var` or `global` name is a
  runtime error. A nested scope may declare a name already present in an
  enclosing scope; the inner binding shadows it.
- **Uninitialized variable holds:** `nil`.
- **Assignment:** updates the nearest existing binding in the enclosing-scope
  chain and never creates a new variable. Assigning to an undefined name is a
  runtime error.
- **Undefined name:** a runtime error with exit 70, `Undefined variable 'x'.`
  This applies to reading a name that was never declared and to assigning to
  one (`x = 5;` does not create `x`; variables are declared with `var`).

The distinction between parameters and globals is intentional. Parameters are
used when a value is specific to a state transition and should be passed
explicitly, while global variables are used when a value is intentionally
shared across multiple states. This avoids requiring every shared value to be
passed through parameters while preventing all state-local variables from being
implicitly accessible everywhere.

### Paradigm, binding time, and storage lifetime

StateFlow is imperative and state-oriented: statements execute in order,
assignments mutate existing bindings, and `goto` makes transitions between
states explicit. Variables are dynamically typed; assigning a value of a
different type changes the variable's value and type.

Bindings are established at runtime when their declarations execute. A
`global` initializer is evaluated before `START`, in source order. A state
parameter is bound when its state is entered, using the value passed by
`goto`. A local variable is bound when its `var` declaration executes.

Lookup follows lexical scope: it checks the current block or state environment,
then its enclosing environment. The nearest binding wins. A state environment
encloses the global environment, not the environment of the state that
transitioned to it.

A block-local binding is in scope until its block finishes. State parameters
and local variables are in scope for that state entry and stop being visible
when execution leaves the state. File-mode globals last for that program run.
In the REPL, top-level `var` bindings live for the interpreter session. The
implementation stores bindings in environment maps; the language has no
explicit allocation or deallocation operations, and physical memory
reclamation is managed by the host runtime. StateFlow specifies when bindings
are visible, not the exact time at which their host-language storage is
reclaimed.

### State flow and control flow

- **State entry:** Executable programs must contain a `START` state as their
  entry point and an `END` state as their termination state. State names must
  be unique. Every state except `END` must contain a `goto`; `END` cannot
  contain one.
- **State transitions:** A `goto` must reference an existing state. State
  parameters may receive values explicitly supplied by the transition, as in
  `goto MENU(5);` for `state MENU(myVar) { ... }`. Arguments are evaluated left
  to right, in the calling state, before the transition happens. A wrong number
  of arguments is a static error (exit 65). `START` takes no parameters. A
  `goto` never returns a value and cannot appear inside an expression, which
  is what keeps a state different from a function. Transitions are run in a
  loop rather than by recursive calls, so a long-running flow cannot overflow
  the stack.
- **State requirements:** `requires <expr>;`  states a condition
  that must hold when a state is entered. Requirements must be direct,
  consecutive statements at the beginning of the state body and are checked in
  order, with the state's parameters in scope. A
  failed requirement is a runtime error (exit 70) that names the state. It is
  for catching bad arguments or invalid program state, not for selecting an
  alternate execution path. It uses the truthiness rule above.
- **Conditional and loop statements:** `if` executes one branch according to
  the truthiness of its condition; an `else` binds to the nearest unmatched
  `if`. `while` reevaluates its condition before each iteration. `for` runs
  its initializer once, then checks the condition before each iteration and
  evaluates the increment after the body. A `for` initializer is scoped to
  that loop.
- **Implemented features:** conditional and loop control flow, logical
  operators, and native built-ins for string operations, numeric conversion,
  state tracing, global persistence, and transactions. User-defined functions
  and `return` are not implemented.

## Errors and diagnostics

An unterminated string or an illegal character does not stop scanning
immediately. The scanner keeps consuming input, so multiple errors in
one file are all reported to stderr in a single run (see
`tests/lab1/multiple_illegal_characters.sf`).

If any lexical error occurred, **no tokens are printed to stdout at
all**, stdout stays empty, exit code is 65. A file either scans clean
(full token stream + EOF + exit 0) or is rejected outright (empty
stdout + exit 65). There is no partial-output mode.

Message format:

```
[line 3] Error: Unexpected character: '@'
[line 1] Error at ')': Expect expression.
[line 1] Error at end: Expect ';' after expression.
```

The first is a scanner (lexical) error. The second and third are parser (syntax) errors: `Error at '<lexeme>'` when a specific bad token was found, `Error at end` when the parser ran out of tokens before finding what it needed. The static checker also reports state-flow errors, such as an undefined transition target or an invalid argument count. All three error classes reject a file before execution. After a syntax error the parser skips ahead to just past the next `;` and keeps parsing, so several syntax errors in one file are all reported in a single run.

| Failure | Exit code |
|---|---|
| Bad command-line usage | 64 |
| Lexical error | 65 |
| Syntax error | 65 |
| File read error | 66 |
| Runtime error | 70 |

## Testing conventions

| Test folder | Coverage | Mode | Flag |
|---|---|---|---|
| tests/lab1 | Scanning | sidecar | `--tokenize` |
| tests/lab2 | Parsing | sidecar | `--parse` |
| tests/lab3 | Expression evaluation | inline | `--eval` |
| tests/lab4 | State execution and scope | inline | none |
| tests/lab5 | Control flow and logical operators | inline | none |

`tests/lab2/` covers every literal kind, logical operators, the `term` level (including left-associativity, `1 - 2 - 3`), the `factor` level (including precedence over `term`, `2 + 3 * 4`), comparison, equality (including a comparison nested inside an equality), unary (including double negation, `!!true`), simple and nested grouping, one expression exercising the full precedence chain, and syntax-error cases (unclosed paren, dangling operator, missing `;`) asserting exit 65 with empty stdout. Every expression in every `tests/lab2/*.sf` file ends with `;`.

`tests/lab3/` uses inline annotations: each expression ends with `;` followed by `// expect: <value>`, so the source and its expected output sit together. It covers literals, arithmetic and precedence, whole-number printing, string concatenation and coercion (including left-to-right `1 + 2 + "a"` versus `"a" + 1 + 2`), comparison, equality across types, truthiness through `!`, unary negation, output printed before a runtime error, one runtime-error case per message (exit 70), and a syntax error in a file that also holds a valid expression, to show that nothing runs (exit 65). Expected values were worked out by hand from the rules in Semantics, not copied from the interpreter's output.

`tests/lab4/` checks file execution, declarations, nested lexical scopes and
assignment, global and state-parameter flow, `requires`, state-transition
validation, and static, syntax, and runtime errors. The REPL is line-oriented;
top-level `var` bindings persist across input lines, while file-level
`global` and `state` declarations are not accepted there.

`tests/lab5/` checks conditional branches, `while` and `for` execution and
scope, logical precedence, operand-return behavior, and short-circuiting.
It also checks native string operations, numeric conversion, state tracing,
global persistence, and checkpoint, rollback, and commit transactions. Two
consecutive `checkpoint()` calls replace the earlier snapshot; `rollback()`
restores the newest snapshot, while `commit()` keeps the current global values
and discards the snapshot.

Run locally with:

```bash
curl -sSL https://raw.githubusercontent.com/WhiteLicorice/cmsc-124-harness/v1.1/run_tests.py -o run_tests.py
./build.sh
python3 run_tests.py tests/lab0
python3 run_tests.py tests/lab1
python3 run_tests.py tests/lab2
python3 run_tests.py tests/lab3
python3 run_tests.py tests/lab4
python3 run_tests.py tests/lab5
```

## Example program

The [basic example](examples/hello_stateflow.sf) demonstrates a global
binding, a state-local variable, passing a value through a state parameter, a
`requires` condition, and output. The [workflow countdown](examples/workflow_countdown.sf)
also demonstrates a state transition, a `while` loop, a conditional, and
short-circuit logic. Run either with:

```
./run examples/hello_stateflow.sf
./run examples/workflow_countdown.sf
```

It prints:

```
Hello, StateFlow!
```

The workflow countdown prints:

```
Workflow countdown
3
2
1
Complete
```

### Full sample: inventory checkout

[examples/inventory_checkout.sf](examples/inventory_checkout.sf) is a complete
interactive inventory system. It demonstrates globals, state parameters,
state-local variables, `requires`, `if`/`else`, short-circuit `and`/`or`,
`input`, and the native string, persistence, tracing, and transaction
operations. It reads commands from stdin one per line and ends at EOF:

```
printf 'add widget 7\nadd gadget 2\nsell widget 2\nsell gadget 1\nreport\nsave\nquit\n' \
  | ./run examples/inventory_checkout.sf
```

A sale runs inside a global transaction: `checkpoint()` snapshots the
inventory, and the sale is kept with `commit()` or undone with `rollback()`
when it would push revenue past a cap. The quantity is converted from input
with `toNumber`, which accepts any finite signed decimal value in the supported
format.
`save`/`load` persist the globals to `build/inventory.dat`, and `report` prints
`trace()` of the states visited.

```
== StateFlow inventory checkout ==
Commands: add <widget|gadget> <qty> | sell <widget|gadget> <qty> | report | save | load | quit
> Added 7 widget(s). Widgets now: 7
> Added 2 gadget(s). Gadgets now: 2
> Sold 2 widget(s) for 20. Revenue: 20
> Sold 1 gadget(s) for 25. Revenue: 45
> -- report --
widgets: 5
gadgets: 1
revenue: 45
visited: START -> PROMPT -> HANDLE -> ADD -> PROMPT -> HANDLE -> ADD -> PROMPT -> HANDLE -> SELL -> PROMPT -> HANDLE -> SELL -> PROMPT -> REPORT
------------
> Saved inventory to build/inventory.dat
> Final: widgets=5, gadgets=1, revenue=45
Path: START -> PROMPT -> HANDLE -> ADD -> PROMPT -> HANDLE -> ADD -> PROMPT -> HANDLE -> SELL -> PROMPT -> HANDLE -> SELL -> PROMPT -> REPORT -> PROMPT -> SAVE -> PROMPT -> FINISH
```

## Design rationale

StateFlow was designed around the idea that some programs naturally move through a sequence of stages. Instead of treating this movement as ordinary control flow hidden inside conditionals and loops, the language makes the current state and transitions between states explicit through `state` and `goto`. This was chosen because the intended programs include interactive applications, transaction workflows, menu-driven programs, quizzes, and other programs where execution naturally moves from one stage to another. Requiring a `START` state as the entry point and an `END` state as the termination point further makes the overall flow of an executable StateFlow program explicit.

We chose a readable syntax inspired by languages such as Python while retaining semicolon-terminated statements and braces for blocks. The goal was to make the language approachable without removing clear boundaries between statements and blocks. Semicolons also provide an unambiguous way to separate expressions when parsing a file, rather than making newlines determine where an expression ends.

State transitions use `goto` to explicitly identify the next state and make
the control-flow structure visible in the source code. We also introduced
`requires` as a condition associated with entering a state. This separates
the condition for entering a state from the actions performed inside that
state. A failed requirement is a runtime error rather than a silent skip or
fallback transition, because `requires` catches bad arguments or invalid
program state; it does not select an alternate path.

A major design decision concerns how data is accessed between states. We considered omitting state parameters and relying on shared variables instead. This would make state declarations and transitions shorter, but it would also make dependencies between states less explicit. A state could use a value without showing where that value came from, and it could become difficult to determine which state owns or modifies a variable. We therefore decided to keep state parameters so that state-specific values can be passed explicitly during a transition. For example, `goto GREETING(name);` makes it clear that `GREETING` receives `name` from the preceding state.

At the same time, we decided that parameters should not be the only mechanism for sharing data. Passing the same value through many states can become repetitive when the value is intentionally shared by the entire program. We therefore chose to support explicitly declared global variables. A variable is not global simply because it exists outside the current state; the programmer must explicitly declare it as global. This provides a distinction between values that are intentionally shared and values that belong only to a particular state.

The resulting scope model favors explicit access. State-local variables belong to their declaring state, state parameters represent values deliberately passed into a state, and explicitly declared global variables represent values intended to be shared. This was chosen as a compromise between two extremes: making state data freely accessible everywhere and forcing every shared value to be passed through state parameters. The former makes data ownership difficult to track, while the latter can create unnecessary parameter passing for genuinely shared information.

The language is dynamically typed. We chose not to require type declarations for variables and state arguments because the intended programs benefit from a relatively lightweight syntax, and requiring programmers to specify types would add syntax without being necessary for the initial language design. Runtime values include numbers, strings, booleans, and `nil`, allowing the language to support both simple calculations and interactive programs.

The expression grammar uses separate precedence levels for assignment, logical operators, equality, comparison, arithmetic terms, factors, unary operators, and primary expressions. This structure was chosen so that familiar expressions such as `2 + 3 * 4` and `a or b and c` can be interpreted according to conventional precedence rules without requiring excessive parentheses. Binary operators are left-associative where appropriate, while unary operators and assignment are right-associative. Assignment is treated differently from ordinary arithmetic and comparison operations because its purpose is to update a variable binding rather than simply combine two independently evaluated values.

Assignment is represented as its own expression form in the AST (`Expr.Assign`), parsed by an `assignment` rule with lower precedence than logical-or. A variable expression represents reading the value associated with a name, while an assignment represents writing a value to that name. Keeping these concepts distinct prevents the left side of an assignment from being treated simply as another expression to evaluate. Assignment also produces the value that was assigned, allowing it to participate in larger expressions.

`+` is deliberately the only overloaded operator. Allowing `"n: " + 5` makes building output text convenient, while keeping `-`, `*`, `/` and the comparisons strict means a type mistake in arithmetic still fails loudly instead of silently producing a surprising value. Equality never converts either: `1 == "1"` is simply `false`. Truthiness follows Python's convention (`nil`, `false`, `0` and `""` are false) so conditions on counters and strings read naturally. Division by zero is a runtime error rather than `Infinity`, so a bad calculation stops the program. Operands are evaluated left to right so that the order of side effects matches the order of the source text.

The parser supports `var`, `print`, blocks, expressions, `goto`, `requires`,
conditionals, loops, and logical operators so state bodies can perform
ordinary computation while keeping state transitions explicit. User-defined
functions and `return` are not implemented. The `input` expression reads a
line of input, optionally displaying a prompt.

The language is implemented incrementally. The normal runner parses and
executes the state and control-flow grammar. The `--parse` and `--eval` flags
retain an expression-only grammar. The Grammar section documents both entry
paths and distinguishes implemented features from reserved, unsupported
keywords.

We also chose to use `.sf` as the source-file extension and reserve `START` and `END` as state names. These conventions distinguish StateFlow source files from ordinary files and establish consistent entry and termination points for executable programs. Similarly, identifiers are case-sensitive and cannot use reserved keywords, preventing ambiguity between language constructs and user-defined names.

The language currently uses `//` for line comments and does not support block comments. This keeps the lexical rules small while still providing a basic mechanism for documenting code. Block comments were not considered necessary for the current implementation and can be added later without changing the fundamental execution model.

The implementation is written in Kotlin, while StateFlow itself remains independent of the implementation language. Kotlin was chosen as the host language for the compiler/interpreter implementation, while the language design focuses on the syntax and semantics experienced by StateFlow programmers.

## Known limitations

- StateFlow intentionally omits user-defined functions and `return`. States
  and `goto` provide control flow, and `goto` arguments pass values to state
  parameters. Native calls provide string operations, numeric conversion,
  state tracing, global persistence, and global transactions.
- The REPL is line-oriented and does not accept file-level `global` or `state` declarations.
- Whole numbers of magnitude 10^15 or more, and very small fractions, print in Kotlin's scientific notation (`1.0E15`) instead of plain digits.
- Leading-dot decimal literals (`.42`) are not recognized as one token.
- Trailing-dot literals (`42.`) are not folded into the number.
- Underscore digit separators (`4_200`) are not supported.
- Unary minus is not folded during scanning (`-5` is two tokens; sign
  handling is deferred to the parser).
- Block comments (`/* */`) are not implemented [line comments only].

## Changelog

| Activity | What changed in the language |
|---|---|
| Lab 1 | Added the scanner and defined the lexical structure of StateFlow, including keywords, identifiers, literals, operators, punctuation, whitespace, and line comments. Established `START` as the required entry state and `END` as the required termination state. |
| Lab 2 | Added the recursive-descent expression parser and AST, plus `AstPrinter` for `--parse` output. Expressions must end with `;`. |
| Lab 3 | Added expression evaluation, runtime errors with line numbers, `--eval`, and REPL value printing. `+` concatenates when either operand is a string; truthiness, value printing, operator typing, and division by zero are specified in Semantics. |
| Lab 4 | Added statement parsing and execution, lexical block scopes, local and global variables, state parameters and transitions, `requires`, and static state-flow checks. Global values are stored separately from local bindings and support save/load operations. |
| Lab 5 | Added conditionals, loops, and short-circuit logical operators. Added native string, numeric-conversion, tracing, persistence, and transaction built-ins; user-defined functions and `return` are not implemented. |
