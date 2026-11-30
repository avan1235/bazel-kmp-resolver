package org.jetbrains.kmp.resolver

import java.util.Properties
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Manifest of a resolution, from which the Bazel module extension of rules_kotlin generates its
 * targets, see `docs/manifest.md`.
 *
 * It holds the resolved libraries only, neither a schema version nor the inputs it is resolved
 * from: the extension pins the release of the resolver it runs, so both follow one contract, and it
 * records the inputs itself next to the manifest it keeps.
 */
@Serializable
internal data class BazelManifest(
    val libraries: Map<MultiplatformLibraryId, MultiplatformLibrary>,
) {
    companion object {
        fun of(variants: List<MultiplatformVariant>): BazelManifest =
            BazelManifest(libraries = variants.asLibraries())
    }
}

/**
 * Format of the manifests: a library without sources has no `sourceJar` property rather than a
 * `null` one, as the Bazel lockfile the extension keeps the manifest in drops the `null` values.
 */
@OptIn(ExperimentalSerializationApi::class)
internal val manifestJson = Json {
    allowStructuredMapKeys = true
    explicitNulls = false
}

internal fun List<MultiplatformVariant>.asLibraries():
    Map<MultiplatformLibraryId, MultiplatformLibrary> = groupBy {
    it.id
}
    .mapValues { (id, variants) ->
        MultiplatformLibrary(
            id = id,
            variants = variants,
        )
    }
    .toSortedMap()

private const val RESOLVER_PROPERTIES_RESOURCE = "/META-INF/bazel-kmp-resolver.properties"

private const val DEVELOPMENT_VERSION = "dev"

/**
 * Version of this resolver, printed by `--version`: the `version` of the
 * `META-INF/bazel-kmp-resolver.properties` resource the release builds write, `dev` for the other
 * builds.
 */
internal val resolverVersion: String by lazy {
    when (
        val stream = BazelManifest::class.java.getResourceAsStream(RESOLVER_PROPERTIES_RESOURCE)
    ) {
        null -> DEVELOPMENT_VERSION
        else -> {
            val properties = Properties().also { properties -> stream.use(properties::load) }
            properties.getProperty("version")?.trim()?.takeIf { it.isNotEmpty() }
                ?: DEVELOPMENT_VERSION
        }
    }
}
