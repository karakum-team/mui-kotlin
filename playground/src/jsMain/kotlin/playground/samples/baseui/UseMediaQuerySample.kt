package playground.samples.baseui

import baseui.UseMediaQueryOptions
import baseui.UseMediaQueryResult
import baseui.useMediaQuery
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.FC
import react.Props
import react.create
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.span
import react.dom.server.renderToStaticMarkup
import react.useEffect
import react.useEffectOnce
import react.useMemo
import react.useState
import web.cssom.MediaQuery
import web.cssom.MediaQueryList
import web.cssom.changeEvent
import web.cssom.matchMedia
import web.events.invoke

private const val MEDIA_QUERY = "(min-width: 720px)"
private const val PREFIXED_MEDIA_QUERY = "@media $MEDIA_QUERY"

private class MediaQueryCalls(private val queryOverride: String? = null) {
    var count = 0
        private set
    val queries = mutableListOf<String>()

    // Keep the callback identity stable: the hook uses it as a subscription dependency.
    val callback: (String) -> MediaQueryList = { query ->
        count++
        queries += query
        matchMedia(MediaQuery(queryOverride ?: query))
    }
}

private external interface MediaQueryServerProbeProps : Props {
    var options: UseMediaQueryOptions
}

private val MediaQueryServerProbe = FC<MediaQueryServerProbeProps> { props ->
    val matches = useMediaQuery(PREFIXED_MEDIA_QUERY, props.options)
    span { +matches.toString() }
}

private fun mediaQueryServerMarkup(options: UseMediaQueryOptions): String =
    renderToStaticMarkup(MediaQueryServerProbe.create { this.options = options })

private data class MediaQueryServerEvidence(
    val checks: List<Check>,
    val defaultFalse: String,
    val defaultTrue: String,
    val ssrFalse: String,
    val ssrTrue: String,
    val noSsr: String,
    val ssrCalls: Int,
    val noSsrMatchMediaCalls: Int,
)

private fun checkMediaQueryServerSnapshots(): MediaQueryServerEvidence {
    // `not all` is always false, independently of the verification viewport. Server defaults
    // and SSR callbacks deliberately disagree with it so the selected snapshot is observable.
    val client = MediaQueryCalls(queryOverride = "not all")
    val defaultFalse = mediaQueryServerMarkup(
        UseMediaQueryOptions(defaultMatches = false, matchMedia = client.callback),
    )
    val defaultTrue = mediaQueryServerMarkup(
        UseMediaQueryOptions(defaultMatches = true, matchMedia = client.callback),
    )

    val ssrQueries = mutableListOf<String>()
    val ssrFalse = mediaQueryServerMarkup(
        UseMediaQueryOptions(
            defaultMatches = true,
            matchMedia = client.callback,
            noSsr = false,
            ssrMatchMedia = { query ->
                ssrQueries += query
                UseMediaQueryResult(matches = false)
            },
        ),
    )
    val ssrTrue = mediaQueryServerMarkup(
        UseMediaQueryOptions(
            defaultMatches = false,
            matchMedia = client.callback,
            noSsr = false,
            ssrMatchMedia = { query ->
                ssrQueries += query
                UseMediaQueryResult(matches = true)
            },
        ),
    )

    val noSsrClient = MediaQueryCalls(queryOverride = "not all")
    var skippedSsrCalls = 0
    val noSsr = mediaQueryServerMarkup(
        UseMediaQueryOptions(
            defaultMatches = true,
            matchMedia = noSsrClient.callback,
            noSsr = true,
            ssrMatchMedia = {
                skippedSsrCalls++
                UseMediaQueryResult(matches = true)
            },
        ),
    )

    return MediaQueryServerEvidence(
        checks = listOf(
            Check("Server snapshot uses defaultMatches=false", defaultFalse == "<span>false</span>"),
            Check("Server snapshot uses defaultMatches=true over a false client match", defaultTrue == "<span>true</span>"),
            Check("SSR callback can override a true default with false", ssrFalse == "<span>false</span>"),
            Check("SSR callback can override a false default with true", ssrTrue == "<span>true</span>"),
            Check("Both typed SSR callbacks receive the normalized query", ssrQueries == listOf(MEDIA_QUERY, MEDIA_QUERY)),
            Check("noSsr=true reads matchMedia over true default and SSR matches", noSsr == "<span>false</span>"),
            Check("noSsr invokes custom matchMedia", noSsrClient.count > 0),
            Check("noSsr skips ssrMatchMedia", skippedSsrCalls == 0),
            Check("Server-side custom matchMedia receives normalized queries", (client.queries + noSsrClient.queries).all { it == MEDIA_QUERY }),
        ),
        defaultFalse = defaultFalse,
        defaultTrue = defaultTrue,
        ssrFalse = ssrFalse,
        ssrTrue = ssrTrue,
        noSsr = noSsr,
        ssrCalls = ssrQueries.size,
        noSsrMatchMediaCalls = noSsrClient.count,
    )
}

val UseMediaQuerySample: Sample = Sample(
    id = "use-media-query",
    library = Libraries.BaseUi,
    title = "useMediaQuery",
    kind = Kind.Check,
    covers = listOf(
        "useMediaQuery(query, UseMediaQueryOptions): Boolean",
        "Live viewport subscription and custom matchMedia callback",
        "@media query normalization",
        "Server snapshots: defaultMatches, noSsr, typed ssrMatchMedia / UseMediaQueryResult",
    ),
    fileName = "UseMediaQuerySample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Upstream declarations", "https://unpkg.com/@base-ui/react@1.9.0/unstable-use-media-query/index.d.ts"),
    ),
    notes = "Resize the viewport across 720px: both hook results must follow an independent native matchMedia " +
        "observer. A counted custom callback proves the matchMedia option is invoked and receives the stripped " +
        "query. After mount, React DOM's browser server renderer exercises real server snapshots with opposite " +
        "defaults, typed SSR callback results, and noSsr precedence.",
    content = FC<Props> {
        val custom = useMemo { MediaQueryCalls() }
        val customOptions = useMemo(custom) { UseMediaQueryOptions(matchMedia = custom.callback) }
        val nativeObserver = useMemo { matchMedia(MediaQuery(MEDIA_QUERY)) }
        val nativeHookMatches = useMediaQuery(MEDIA_QUERY, UseMediaQueryOptions())
        val customHookMatches = useMediaQuery(PREFIXED_MEDIA_QUERY, customOptions)
        val (nativeChanges, setNativeChanges) = useState(0)
        var serverEvidence by useState<MediaQueryServerEvidence?>(null)

        useEffect(nativeObserver) {
            nativeObserver.changeEvent().collect { setNativeChanges { it + 1 } }
        }
        useEffectOnce {
            // Run outside React's render phase; the browser SSR entry selects getServerSnapshot
            // even though window.matchMedia is available in this verification environment.
            serverEvidence = checkMediaQueryServerSnapshots()
        }

        CheckList {
            id = "use-media-query-checks"
            checks = listOf(
                Check("Default hook result agrees with native matchMedia", nativeHookMatches == nativeObserver.matches),
                Check("Custom hook result agrees with native matchMedia", customHookMatches == nativeObserver.matches),
                Check("Custom matchMedia callback was invoked", custom.count > 0),
                Check("Custom matchMedia receives the query without @media", custom.queries.isNotEmpty() && custom.queries.all { it == MEDIA_QUERY }),
            ) + serverEvidence?.checks.orEmpty()
        }

        p { +"Resize the viewport below and above 720px to change the live matches." }
        StatusLine {
            id = "use-media-query-status"
            fields = listOf(
                "query" to MEDIA_QUERY,
                "native" to nativeObserver.matches,
                "hook" to nativeHookMatches,
                "customHook" to customHookMatches,
                "customCalls" to custom.count,
                "customQuery" to custom.queries.lastOrNull(),
                "nativeChanges" to nativeChanges,
                "serverSnapshots" to if (serverEvidence == null) "pending" else "complete",
            )
        }
        serverEvidence?.let { evidence ->
            StatusLine {
                id = "use-media-query-server-status"
                fields = listOf(
                    "defaultFalse" to evidence.defaultFalse,
                    "defaultTrue" to evidence.defaultTrue,
                    "ssrFalse" to evidence.ssrFalse,
                    "ssrTrue" to evidence.ssrTrue,
                    "noSsr" to evidence.noSsr,
                    "ssrCalls" to evidence.ssrCalls,
                    "noSsrMatchMediaCalls" to evidence.noSsrMatchMediaCalls,
                )
            }
        }
    },
)
