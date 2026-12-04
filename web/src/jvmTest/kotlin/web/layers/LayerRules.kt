package web.layers

/** GH-369: the four layers of the code, and the one rule set that says which may import which (ADR-0009). */
internal enum class Layer(val label: String) {
    DOMAIN("domain"),
    APPLICATION("application"),
    INFRASTRUCTURE("infrastructure"),
    PRESENTATION("presentation"),

    /** `web` itself: `Launch`, `Host`, `Layout` and `Main` wire the layers together, so it may import anything. */
    ROOT("composition root"),

    /** `texts`: every sentence the player reads, in one module; not one of the four layers. */
    L10N("l10n"),
}

/** A main source file: [path] only has to contain `/kotlin/` followed by the package's directories. */
internal data class Source(val path: String, val text: String)

/** A package or an import, placed in a layer. [contract] is true for an infrastructure `contracts` package. */
private data class Place(val layer: Layer?, val contract: Boolean = false, val external: Boolean = false, val testing: Boolean = false)

internal object LayerRules {
    private val SUBPACKAGES = mapOf(
        "presentation" to Layer.PRESENTATION,
        "application" to Layer.APPLICATION,
        "infrastructure" to Layer.INFRASTRUCTURE,
    )

    /** Where a package (or an import path) sits. `layer == null` and not external: it belongs to no layer. */
    private fun place(path: String, isPackage: Boolean = false): Place {
        val segments = path.split('.')
        val contract = "contracts" in segments
        return when (segments.first()) {
            "domain" -> Place(Layer.DOMAIN)
            "application" -> Place(Layer.APPLICATION)
            "infrastructure" -> Place(Layer.INFRASTRUCTURE, contract)
            "texts" -> Place(Layer.L10N)
            // `:web:worker` and `:web:offline` are Kotlin/JS entry points over infrastructure code.
            "worker", "offline" -> Place(Layer.INFRASTRUCTURE)
            "testing" -> Place(null, testing = true)
            "web" -> when (val second = segments.getOrNull(1)) {
                "presentation", "application", "infrastructure" -> Place(SUBPACKAGES.getValue(second), contract)
                // `web` itself, or `web.Launch` / `web.startWebGame`: a symbol of the root. A lowercase second segment with more behind it is a package no layer owns.
                null -> Place(Layer.ROOT)
                else -> if (!isPackage && (segments.size == 2 || second.first().isUpperCase())) Place(Layer.ROOT) else Place(null)
            }
            else -> Place(null, external = true)
        }
    }

    private val MAIN_SETS = Regex("/src/(commonMain|jsMain|jvmMain)/kotlin/")

    /** Every violation in [sources], as lines naming the file and the rule; empty when the layers are respected. Test source sets are skipped. */
    fun violations(sources: List<Source>): List<String> = sources
        .filter { MAIN_SETS.containsMatchIn(it.path.replace('\\', '/')) }
        .flatMap { violations(it) }

    private fun violations(source: Source): List<String> {
        val text = source.text
        val pkg = Regex("^package ([\\w.]+)", RegexOption.MULTILINE).find(text)?.groupValues?.get(1)
            ?: return listOf("${source.path}: no package line")
        val path = source.path.replace('\\', '/')
        val dir = path.substringAfter("/kotlin/").substringBeforeLast('/', "")
        val problems = mutableListOf<String>()
        if (dir != pkg.replace('.', '/')) problems += "${source.path}: package $pkg is not its directory ($dir)"
        val own = place(pkg, isPackage = true)
        if (own.testing) return problems // :shared:testing is test support, outside the layers
        val layer = own.layer ?: return problems + "${source.path}: package $pkg belongs to no layer"
        val references = importsOf(text).map { "import" to it } + qualifiedReferences(text).map { "reference to" to it }
        for ((kind, target) in references) {
            val reason = forbidden(layer, target) ?: continue
            problems += "${source.path}: ${layer.label} package $pkg has ${if (kind == "import") "an" else "a"} $kind $target: $reason"
        }
        return problems
    }

    /** Every import, with a star import read as its package; a line it cannot read is reported as `unreadable import`, so none slips by. */
    private fun importsOf(text: String): List<String> = text.lines().filter { it.startsWith("import ") }.map { line ->
        Regex("^import ([\\w.]+?)(?:\\.\\*)?(?: as \\w+)?\\s*(?://.*)?$").find(line)?.groupValues?.get(1) ?: "unreadable import: ${line.trim()}"
    }

    /** Names written out in code (`application.viewmodel.TileLabels.LETTERS`), which an import list doesn't show. Comments and strings are skipped. */
    private fun qualifiedReferences(text: String): List<String> {
        val code = text.lines().filterNot { it.startsWith("import ") || it.startsWith("package ") }.joinToString("\n")
            .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("(?<!:)//.*"), "")
            .replace(Regex("\"(\\\\.|[^\"\\\\])*\""), "\"\"")
        return Regex("(?<![\\w.])((?:domain|application|infrastructure|texts|testing|worker|offline)(?:\\.[a-z_]\\w*)*|web\\.(?:presentation|application|infrastructure)(?:\\.[a-z_]\\w*)*|web)\\.[A-Z]\\w*")
            .findAll(code).map { it.groupValues[1] }.toList()
    }

    /** Why code in [layer] may not use [target] (an imported or written-out name), or `null` when it may. */
    private fun forbidden(layer: Layer, target: String): String? {
        if (target.startsWith("unreadable import")) return "a line the check cannot read: write the import as `import a.b.C`"
        val to = place(target)
        if (to.external) {
            return if (layer == Layer.DOMAIN && !target.startsWith("kotlin.")) "domain imports only domain and kotlin.*" else null
        }
        if (to.testing) return "main code never uses test support"
        val targetLayer = to.layer ?: return "the target belongs to no layer"
        return when (layer) {
            Layer.ROOT -> null
            Layer.DOMAIN -> if (targetLayer == Layer.DOMAIN) null else "domain imports only domain and kotlin.*"
            Layer.INFRASTRUCTURE ->
                if (targetLayer == Layer.DOMAIN || targetLayer == Layer.INFRASTRUCTURE) null else "infrastructure imports only domain and infrastructure"
            Layer.APPLICATION -> if (targetLayer == Layer.PRESENTATION || targetLayer == Layer.ROOT) "application never imports presentation or the composition root" else null
            Layer.PRESENTATION -> when {
                targetLayer == Layer.ROOT -> "nothing imports the composition root"
                targetLayer == Layer.INFRASTRUCTURE && !to.contract -> "presentation reaches infrastructure through its contracts packages only"
                targetLayer == Layer.DOMAIN && target.startsWith("domain.storage") -> "presentation never touches the save contracts (`domain.storage`): it goes through application"
                else -> null
            }
            Layer.L10N -> if (targetLayer == Layer.L10N) null else "texts import only texts"
        }
    }
}
