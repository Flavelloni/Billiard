package com.varabyte.kobweb.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.site.components.layouts.PageLayoutData
import com.varabyte.kobweb.site.components.widgets.PoolBall
import com.varabyte.kobweb.site.model.LocalSiteLanguage
import com.varabyte.kobweb.site.model.SiteLanguage
import com.varabyte.kobweb.site.model.text
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow

private data class FargoPlayer(
    val id: String,
    val name: String,
    val image: String,
    val countryImage: String,
    val fargoRating: Double,
    val latestHandicap: Double?,
    val games: Int,
    val wins: Int,
    val losses: Int,
    val disciplinePerformance: List<DisciplinePerformanceScore>,
)

private data class DisciplinePerformanceScore(
    val component: String,
    val score: Double?,
    val games: Int,
    val wins: Int,
    val losses: Int,
)

private data class PlayerPairStats(
    val firstPlayerId: String,
    val secondPlayerId: String,
    val component: String,
    val firstWins: Int,
    val secondWins: Int,
    val games: Int,
)

private enum class FargoSortMode {
    Fargo,
    Obk,
}

private data class FargoDiscipline(
    val component: String,
    val badge: String,
    val english: String,
    val norwegian: String,
    val background: Color,
    val border: Color,
    val foreground: Color,
) {
    fun label(language: SiteLanguage): String = language.text(english, norwegian)
}

private data class RaceSuggestion(
    val raceTo: Int,
    val favorite: FargoPlayer,
    val underdog: FargoPlayer,
    val favoriteStart: Int,
    val underdogStart: Int,
    val favoriteWinProbability: Double,
) {
    fun startText(language: SiteLanguage): String {
        return if (favoriteStart == 0 && underdogStart == 0) {
            language.text("Even race", "Jevnt race")
        } else {
            language.text(
                "${underdog.name} starts $underdogStart-$favoriteStart",
                "${underdog.name} starter $underdogStart-$favoriteStart",
            )
        }
    }
}

private const val OVERALL_COMPONENT = "1"
private const val EIGHT_BALL_COMPONENT = "8"
private const val NINE_BALL_COMPONENT = "9"
private const val TEN_BALL_COMPONENT = "10"
private const val OBK_GITHUB_RAW_BASE = "https://raw.githubusercontent.com/Flavelloni/Cue-Score/main/combined"
private const val ROBUST_FARGO_GAME_THRESHOLD = 200
private const val INITIAL_LIST_MIN_GAMES = 100

@InitRoute
fun initObkFargoPage(ctx: InitRouteContext) {
    ctx.data.add(PageLayoutData("Performance Rating", "Fargo-inspired ratings calculated from Oslo Biljardklubb and Cue tournaments."))
}

@Page("/obk-fargo")
@Composable
@Layout(".components.layouts.PageLayout")
fun ObkFargoPage() {
    val language = LocalSiteLanguage.current
    var players by remember { mutableStateOf<List<FargoPlayer>?>(null) }
    var playerPairs by remember { mutableStateOf<List<PlayerPairStats>>(emptyList()) }
    var historyYears by remember { mutableStateOf<String?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var sortMode by remember { mutableStateOf(FargoSortMode.Fargo) }
    var playerFilter by remember { mutableStateOf("") }
    var minimumGames by remember { mutableStateOf(INITIAL_LIST_MIN_GAMES) }
    var selectedBand by remember { mutableStateOf<Int?>(null) }
    var firstQuery by remember { mutableStateOf("") }
    var secondQuery by remember { mutableStateOf("") }
    var firstPlayer by remember { mutableStateOf<FargoPlayer?>(null) }
    var secondPlayer by remember { mutableStateOf<FargoPlayer?>(null) }

    LaunchedEffect(Unit) {
        fetchFargoText(
            "$OBK_GITHUB_RAW_BASE/player_fargo_ratings.csv",
            onSuccess = {
                players = parseFargoPlayers(it)
                loadError = null
            },
            onError = { loadError = language.text("Could not load Performance Ratings: $it", "Kunne ikke laste Performance Rating: $it") },
        )
        fetchFargoText(
            "$OBK_GITHUB_RAW_BASE/tournament_stats_by_year.csv",
            onSuccess = { historyYears = parseFargoHistoryYearsFromCsv(it) },
            onError = { historyYears = null },
        )
        fetchFargoText(
            "$OBK_GITHUB_RAW_BASE/player_pairs.csv",
            onSuccess = { playerPairs = parsePlayerPairs(it) },
            onError = { playerPairs = emptyList() },
        )
    }

    val loadedPlayers = players.orEmpty()
    val cohortPlayers = loadedPlayers.filter { it.games >= minimumGames }
    val bandWidth = if (minimumGames > 0) 50 else 100
    val trimmedFilter = playerFilter.trim()
    val filteredPlayers = cohortPlayers
        .filter {
            (trimmedFilter.isBlank() || it.name.contains(trimmedFilter, ignoreCase = true)) &&
                (selectedBand?.let { band -> it.fargoRating >= band && it.fargoRating < band + bandWidth } ?: true)
        }
        .sortedWith(
            when (sortMode) {
                FargoSortMode.Fargo -> compareByDescending<FargoPlayer> { it.fargoRating }.thenBy { it.name }
                FargoSortMode.Obk -> compareByDescending<FargoPlayer> { it.latestHandicap ?: Double.NEGATIVE_INFINITY }.thenBy { it.name }
            }
        )

    Div(attrs = { classes("ratings-page") }) {
        Div(attrs = { classes("ratings-shell") }) {
            Div(attrs = { classes("ratings-intro") }) {
                P(attrs = { classes("ratings-eyebrow") }) {
                    Text(language.text("OSLO BK + CUE · PLAYER INSIGHTS", "OSLO BK + CUE · SPILLERINNSIKT"))
                }
                H1 { Text("Performance Rating") }
                P(attrs = { classes("ratings-lead") }) {
                    Text(language.text(
                        "See the field. Find your level. Build a fair matchup.",
                        "Få oversikt. Finn ditt nivå. Sett opp en jevn kamp.",
                    ))
                }
                P(attrs = { classes("ratings-source-note") }) {
                    Text(language.text(
                        "Our Fargo-inspired calculations from Oslo BK and Cue tournaments, not official FargoRate ratings.",
                        "Våre Fargo-inspirerte beregninger fra Oslo BK- og Cue-turneringer, ikke offisielle FargoRate-ratinger.",
                    ))
                    historyYears?.let { Text(language.text(" Tournament history: $it.", " Turneringshistorikk: $it.")) }
                }
                Div(attrs = { classes("ratings-section-links"); attr("aria-label", language.text("Page sections", "Sidens deler")) }) {
                    A(href = "#player-ratings") { Text(language.text("Player rankings", "Spillerrangering")) }
                    A(href = "#matchup-helper") { Text(language.text("Compare players", "Sammenlign spillere")) }
                    A(href = BasePath.prependTo("/rating-history-analysis")) {
                        Text(language.text("Rating history research", "Analyse av ratinghistorikk"))
                    }
                }
            }
            when {
                loadError != null -> FargoMessage(loadError ?: language.text("Could not load Performance Ratings.", "Kunne ikke laste Performance Rating."))
                players == null -> FargoMessage(language.text("Loading ratings...", "Laster ratinger..."))
                else -> {
                    RatingDistributionPanel(
                        players = cohortPlayers,
                        totalPlayers = loadedPlayers.size,
                        minimumGames = minimumGames,
                        bandWidth = bandWidth,
                        selectedBand = selectedBand,
                        onMinimumGames = { minimumGames = it; selectedBand = null },
                        onSelectBand = { selectedBand = if (selectedBand == it) null else it },
                        onClearBand = { selectedBand = null },
                        language = language,
                    )
                    MatchupPanel(
                        language = language,
                        players = loadedPlayers,
                        playerPairs = playerPairs,
                        firstQuery = firstQuery,
                        secondQuery = secondQuery,
                        firstPlayer = firstPlayer,
                        secondPlayer = secondPlayer,
                        onFirstQuery = {
                            firstQuery = it
                            firstPlayer = null
                        },
                        onSecondQuery = {
                            secondQuery = it
                            secondPlayer = null
                        },
                        onFirstPlayer = {
                            firstPlayer = it
                            firstQuery = it.name
                        },
                        onSecondPlayer = {
                            secondPlayer = it
                            secondQuery = it.name
                        },
                    )

                    PlayerListPanel(
                        language = language,
                        players = filteredPlayers,
                        totalPlayers = loadedPlayers.size,
                        minimumGames = minimumGames,
                        selectedBand = selectedBand,
                        sortMode = sortMode,
                        bandWidth = bandWidth,
                        filter = playerFilter,
                        onSortMode = { sortMode = it },
                        onFilter = { playerFilter = it },
                        onClear = { playerFilter = ""; selectedBand = null },
                        onShowAll = { minimumGames = 0; selectedBand = null },
                    )
                }
            }
        }
    }
}

private data class RatingDistributionBin(val lower: Int, val upper: Int, val count: Int, val robust: Int)

private fun ratingDistributionBins(players: List<FargoPlayer>, width: Int): List<RatingDistributionBin> {
    if (players.isEmpty()) return emptyList()
    val groups = players.groupBy { floor(it.fargoRating / width).toInt() * width }
    return (groups.keys.min()..groups.keys.max() step width).map { lower ->
        val group = groups[lower].orEmpty()
        RatingDistributionBin(lower, lower + width, group.size, group.count { it.games >= ROBUST_FARGO_GAME_THRESHOLD })
    }
}

private fun ratingQuantile(sortedRatings: List<Double>, fraction: Double): Double {
    val position = (sortedRatings.size - 1) * fraction
    val lower = floor(position).toInt()
    val upper = ceil(position).toInt()
    return sortedRatings[lower] + (sortedRatings[upper] - sortedRatings[lower]) * (position - lower)
}

@Composable
private fun RatingDistributionPanel(
    players: List<FargoPlayer>,
    totalPlayers: Int,
    minimumGames: Int,
    bandWidth: Int,
    selectedBand: Int?,
    onMinimumGames: (Int) -> Unit,
    onSelectBand: (Int) -> Unit,
    onClearBand: () -> Unit,
    language: SiteLanguage,
) {
    val bins = remember(players, bandWidth) { ratingDistributionBins(players, bandWidth) }
    val ratings = remember(players) { players.map { it.fargoRating }.sorted() }
    Div(attrs = { classes("ratings-panel", "ratings-distribution") }) {
        Div(attrs = { classes("ratings-panel-heading") }) {
            Div {
                P(attrs = { classes("ratings-eyebrow") }) { Text(language.text("EXPLORE THE FIELD", "UTFORSK SPILLERFELTET")) }
                H2 { Text(language.text("Rating distribution", "Ratingfordeling")) }
                P(attrs = { classes("ratings-muted") }) {
                    Text(language.text("The number of players in each $bandWidth-point rating band.", "Antall spillere i hvert ratingintervall på $bandWidth poeng."))
                }
            }
            Div(attrs = { classes("ratings-segmented"); attr("role", "group"); attr("aria-label", language.text("Player pool", "Spillerutvalg")) }) {
                SortButton(language.text("100+ racks", "100+ partier"), minimumGames == INITIAL_LIST_MIN_GAMES) { onMinimumGames(INITIAL_LIST_MIN_GAMES) }
                SortButton(language.text("All rated players", "Alle ratede spillere"), minimumGames == 0) { onMinimumGames(0) }
            }
        }
        if (players.isEmpty()) {
            P(attrs = { classes("ratings-empty") }) { Text(language.text("No rated players in this group yet.", "Ingen ratede spillere i dette utvalget ennå.")) }
        } else {
            val median = ratingQuantile(ratings, 0.5)
            Div(attrs = { classes("ratings-summary") }) {
                RatingSummaryStat(players.size.toString(), language.text("Players in this pool", "Spillere i utvalget"), "players", players.size.toString())
                RatingSummaryStat(formatRating(median), language.text("Median rating", "Medianrating"), "median", median.toString())
                RatingSummaryStat("${formatRating(ratingQuantile(ratings, 0.25))}–${formatRating(ratingQuantile(ratings, 0.75))}", language.text("Middle 50% of players", "Midterste 50 % av spillerne"), "middle-half")
                RatingSummaryStat(players.count { it.games >= ROBUST_FARGO_GAME_THRESHOLD }.toString(), language.text("Players with 200+ racks", "Spillere med 200+ partier"), "robust")
            }
            RatingHistogram(bins, median, selectedBand, onSelectBand, language)
            Div(attrs = { classes("ratings-chart-footer") }) {
                Div(attrs = { classes("ratings-chart-legend") }) {
                    Span(attrs = { classes("ratings-legend-established") }) { Text(language.text("200+ racks", "200+ partier")) }
                    Span(attrs = { classes("ratings-legend-provisional") }) { Text(language.text("Under 200 · provisional", "Under 200 · foreløpig")) }
                }
                if (selectedBand != null) {
                    Div(attrs = { classes("ratings-chart-selection") }) {
                        A(href = "#player-ratings") { Text(language.text("View selected players", "Vis valgte spillere")) }
                        Button(attrs = { classes("ratings-text-button"); onClick { onClearBand() } }) {
                            Text(language.text("Clear rating selection", "Fjern valgt ratingintervall"))
                        }
                    }
                }
            }
            P(attrs = { classes("ratings-chart-note"); id("rating-distribution-description") }) {
                Text(language.text(
                    "Select a bar to filter the rankings below. Showing ${players.size} of $totalPlayers rated players; the pool selector also applies to the list. Fewer recorded racks means greater rating uncertainty.",
                    "Velg en søyle for å filtrere rangeringen nedenfor. Viser ${players.size} av $totalPlayers ratede spillere; spillerutvalget gjelder også listen. Færre registrerte partier gir større usikkerhet i ratingen.",
                ))
            }
        }
    }
}

@Composable
private fun RatingSummaryStat(value: String, label: String, name: String, rawValue: String = value) {
    Div(attrs = { classes("ratings-summary-stat"); attr("data-stat", name); attr("data-value", rawValue) }) {
        Span(attrs = { classes("ratings-summary-value") }) { Text(value) }
        Span(attrs = { classes("ratings-summary-label") }) { Text(label) }
    }
}

@Composable
private fun RatingHistogram(
    bins: List<RatingDistributionBin>,
    median: Double,
    selectedBand: Int?,
    onSelectBand: (Int) -> Unit,
    language: SiteLanguage,
) {
    val largest = bins.maxOf { it.count }
    val tick = when {
        largest <= 4 -> 1
        largest <= 20 -> 5
        largest <= 40 -> 10
        largest <= 100 -> 25
        else -> ceil(largest / 40.0).toInt() * 10
    }
    val maximum = tick * 4
    val medianPosition = (median - bins.first().lower) / (bins.last().upper - bins.first().lower) * 100.0
    Div(attrs = { classes("ratings-chart"); attr("role", "group"); attr("aria-label", language.text("Rating distribution histogram", "Histogram over ratingfordelingen")); attr("aria-describedby", "rating-distribution-description") }) {
        Span(attrs = { classes("ratings-y-label") }) { Text(language.text("Players", "Spillere")) }
        Div(attrs = { classes("ratings-plot") }) {
            for (index in 0..4) {
                Div(attrs = { classes("ratings-gridline"); style { property("bottom", "${index * 25}%") }; attr("aria-hidden", "true") }) {
                    Span { Text((index * tick).toString()) }
                }
            }
            Div(attrs = { classes("ratings-median"); style { property("left", "$medianPosition%") }; attr("aria-hidden", "true") }) {
                Span { Text(language.text("Median ${formatRating(median)}", "Median ${formatRating(median)}")) }
            }
            Div(attrs = { classes("ratings-bars"); style { property("grid-template-columns", "repeat(${bins.size}, minmax(0, 1fr))") } }) {
                bins.forEachIndexed { index, bin ->
                    val description = language.text(
                        "${bin.lower} to under ${bin.upper}: ${bin.count} players; ${bin.robust} with 200+ racks. Select to filter rankings.",
                        "${bin.lower} til under ${bin.upper}: ${bin.count} spillere; ${bin.robust} med 200+ partier. Velg for å filtrere rangeringen.",
                    )
                    Button(attrs = {
                        classes("ratings-bin")
                        if (selectedBand != null && selectedBand != bin.lower) classes("ratings-bin-muted")
                        attr("aria-label", description)
                        attr("title", description)
                        attr("aria-pressed", (selectedBand == bin.lower).toString())
                        attr("data-rating-band", bin.lower.toString())
                        attr("data-upper", bin.upper.toString())
                        attr("data-count", bin.count.toString())
                        attr("data-robust", bin.robust.toString())
                        if (bin.count == 0) attr("disabled", "")
                        onClick { onSelectBand(bin.lower) }
                    }) {
                        Span(attrs = { classes("ratings-bar-fill"); style { property("height", "${bin.count * 100.0 / maximum}%") }; attr("aria-hidden", "true") }) {
                            if (bin.count > 0) {
                                Span(attrs = { classes("ratings-bar-provisional"); style { property("height", "${(bin.count - bin.robust) * 100.0 / bin.count}%") } })
                                Span(attrs = { classes("ratings-bar-established"); style { property("height", "${bin.robust * 100.0 / bin.count}%") } })
                            }
                        }
                        if (bin.count > 0) {
                            Span(attrs = { classes("ratings-bar-count"); if (bins.size > 12) classes("ratings-dense-count"); style { property("bottom", "${bin.count * 100.0 / maximum}%") }; attr("aria-hidden", "true") }) { Text(bin.count.toString()) }
                        }
                        if (bins.size <= 12 || index % 2 == 0) {
                            Span(attrs = { classes("ratings-bin-label"); attr("aria-hidden", "true") }) { Text(bin.lower.toString()) }
                        }
                    }
                }
            }
            Span(attrs = { classes("ratings-axis-end"); attr("aria-hidden", "true") }) { Text(bins.last().upper.toString()) }
        }
        Span(attrs = { classes("ratings-x-label") }) { Text("Performance Rating") }
    }
}

@Composable
private fun FargoMessage(message: String) {
    P(
        attrs = Modifier
            .fillMaxWidth()
            .maxWidth(1180.px)
            .margin(0.px)
            .fontSize(1.cssRem)
            .color(Color.rgba(245, 248, 244, 0.78f))
            .toAttrs()
    ) {
        Text(message)
    }
}

@Composable
private fun MatchupPanel(
    language: SiteLanguage,
    players: List<FargoPlayer>,
    playerPairs: List<PlayerPairStats>,
    firstQuery: String,
    secondQuery: String,
    firstPlayer: FargoPlayer?,
    secondPlayer: FargoPlayer?,
    onFirstQuery: (String) -> Unit,
    onSecondQuery: (String) -> Unit,
    onFirstPlayer: (FargoPlayer) -> Unit,
    onSecondPlayer: (FargoPlayer) -> Unit,
) {
    Div(attrs = { classes("ratings-panel", "ratings-matchup"); id("matchup-helper") }) {
        Div(attrs = { classes("ratings-panel-heading") }) {
            Div {
                P(attrs = { classes("ratings-eyebrow") }) { Text(language.text("HEAD TO HEAD", "SPILLER MOT SPILLER")) }
                H2 { Text(language.text("Matchup Helper", "Matchup-hjelper")) }
                P(attrs = { classes("ratings-muted") }) {
                    Text(language.text("Compare rack-win chances, race handicaps and head-to-head results.", "Sammenlign partisjanser, race-handicap og innbyrdes resultater."))
                }
            }
            Span(attrs = { classes("ratings-subtle-tag") }) { Text(language.text("Search across all rated players", "Søk blant alle ratede spillere")) }
        }
        Div(attrs = { classes("ratings-matchup-pickers") }) {
            PlayerPicker("rating-player-a", language.text("Player A", "Spiller A"), firstQuery, firstPlayer, players, onFirstQuery, onFirstPlayer, language)
            Span(attrs = { classes("ratings-versus"); attr("aria-hidden", "true") }) { Text("VS") }
            PlayerPicker("rating-player-b", language.text("Player B", "Spiller B"), secondQuery, secondPlayer, players, onSecondQuery, onSecondPlayer, language)
        }
        MatchupResult(firstPlayer, secondPlayer, playerPairs, language)
    }
}

@Composable
private fun PlayerPicker(
    inputId: String,
    label: String,
    query: String,
    selectedPlayer: FargoPlayer?,
    players: List<FargoPlayer>,
    onQuery: (String) -> Unit,
    onSelect: (FargoPlayer) -> Unit,
    language: SiteLanguage,
) {
    val suggestions = players
        .filter { query.isNotBlank() && it.name.contains(query, ignoreCase = true) }
        .sortedBy { it.name }
        .take(5)

    Div(attrs = { classes("ratings-player-picker") }) {
        Label(forId = inputId) { Text(label) }
        FargoInput(
            value = query,
            placeholder = language.text("Search player", "Søk spiller"),
            onValue = onQuery,
            inputId = inputId,
        )
        if (selectedPlayer != null) {
            FargoChip(language.text("Confirmed: ${selectedPlayer.name}", "Bekreftet: ${selectedPlayer.name}"))
        } else if (suggestions.isNotEmpty()) {
            Div(attrs = { classes("ratings-suggestions"); attr("aria-label", language.text("Player suggestions", "Spillerforslag")) }) {
                suggestions.forEach { player ->
                    Button(attrs = {
                        classes("ratings-suggestion")
                        attr("aria-label", language.text("Select ${player.name} as $label", "Velg ${player.name} som $label"))
                        onClick { onSelect(player) }
                    }) {
                        Span { Text(player.name) }
                        Span(attrs = { classes("ratings-suggestion-rating") }) { Text(formatRating(player.fargoRating)) }
                    }
                }
            }
        } else if (query.isNotBlank()) {
            P(attrs = { classes("ratings-muted") }) { Text(language.text("No matching players.", "Ingen spillere funnet.")) }
        }
    }
}

@Composable
private fun MatchupResult(firstPlayer: FargoPlayer?, secondPlayer: FargoPlayer?, playerPairs: List<PlayerPairStats>, language: SiteLanguage) {
    when {
        firstPlayer == null || secondPlayer == null -> {
            P(
                attrs = Modifier
                    .margin(0.px)
                    .padding(top = 0.25.cssRem)
                    .fontSize(0.95.cssRem)
                    .lineHeight(1.55)
                    .color(Color.rgba(245, 248, 244, 0.66f))
                    .toAttrs()
            ) {
                Text(language.text("Choose a suggestion under each name to reveal the comparison. Ratings estimate chances, not guaranteed results.", "Velg et forslag under hvert navn for å vise sammenligningen. Ratinger anslår sjanser, ikke sikre resultater."))
            }
        }
        firstPlayer.id == secondPlayer.id -> FargoMessage(language.text("Pick two different players.", "Velg to forskjellige spillere."))
        else -> {
            val firstProbability = fargoGameProbability(firstPlayer.fargoRating, secondPlayer.fargoRating)
            val secondProbability = 1.0 - firstProbability

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(1.cssRem)
                    .borderRadius(18.px)
                    .backgroundColor(Color.rgba(0, 0, 0, 0.18f))
                    .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.12f))
                    .gap(0.9.cssRem)
            ) {
                Div(attrs = { classes("ratings-matchup-odds") }) {
                    P(attrs = { classes("ratings-muted") }) { Text(language.text("Expected rack-win chance", "Forventet partisjanse")) }
                    Div(attrs = { classes("ratings-odds-labels") }) {
                        Span { Text("${firstPlayer.name} · ${formatPercent(firstProbability)}") }
                        Span { Text("${secondPlayer.name} · ${formatPercent(secondProbability)}") }
                    }
                    Div(attrs = { classes("ratings-odds-track"); attr("aria-hidden", "true") }) {
                        Span(attrs = { style { property("width", "${firstProbability * 100}%") } })
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .gap(0.85.cssRem)
                        .flexWrap(FlexWrap.Wrap),
                    verticalAlignment = Alignment.Top,
                ) {
                    PlayerComparisonCard(firstPlayer, firstProbability)
                    PlayerComparisonCard(secondPlayer, secondProbability)
                }
                RaceSuggestionsCard(firstPlayer, secondPlayer, firstProbability, language)
                HeadToHeadCard(firstPlayer, secondPlayer, playerPairs, language)
            }
        }
    }
}

@Composable
private fun PlayerComparisonCard(player: FargoPlayer, probability: Double) {
    var expanded by remember(player.id) { mutableStateOf(false) }

    Column(
        Modifier
            .padding(0.85.cssRem)
            .borderRadius(16.px)
            .backgroundColor(Color.rgba(255, 255, 255, 0.07f))
            .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.1f))
            .gap(0.35.cssRem)
            .styleModifier {
                property("flex", "1 1 260px")
                property("min-width", "0")
            }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .gap(0.65.cssRem),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerImage(
                src = player.image,
                alt = player.name,
                width = "2.45rem",
                height = "2.45rem",
                radius = "50%",
            )
            Span(
                attrs = Modifier
                    .fontSize(1.05.cssRem)
                    .fontWeight(FontWeight.Bold)
                    .color(Colors.White)
                    .styleModifier {
                        property("min-width", "0")
                        property("flex", "1 1 auto")
                        property("overflow-wrap", "anywhere")
                    }
                    .toAttrs()
            ) {
                Text(player.name)
            }
            ExpandButton(
                expanded = expanded,
                hasDetails = player.disciplinePerformance.isNotEmpty(),
                onToggle = { expanded = !expanded },
                language = LocalSiteLanguage.current,
                playerName = player.name,
            )
        }
        FargoStatLine("Performance Rating", formatRating(player.fargoRating), valueColor = fargoRobustnessColor(player.games))
        FargoStatLine(LocalSiteLanguage.current.text("Simple OBK", "Enkel OBK"), formatOptionalRating(player.latestHandicap))
        FargoStatLine(LocalSiteLanguage.current.text("OBK record", "OBK-statistikk"), "${player.wins}-${player.losses} (${player.games} ${LocalSiteLanguage.current.text("games", "partier")})")
        FargoStatLine(LocalSiteLanguage.current.text("Expected rack win", "Forventet partisjanse"), formatPercent(probability))
        if (expanded) {
            DisciplinePerformancePanel(player, LocalSiteLanguage.current)
        }
    }
}

@Composable
private fun RaceSuggestionsCard(firstPlayer: FargoPlayer, secondPlayer: FargoPlayer, firstProbability: Double, language: SiteLanguage) {
    val suggestions = listOf(3, 4, 5, 6).map { raceSuggestion(it, firstPlayer, secondPlayer, firstProbability) }

    Column(
        Modifier
            .padding(0.85.cssRem)
            .borderRadius(16.px)
            .backgroundColor(Color.rgba(239, 190, 83, 0.12f))
            .border(1.px, LineStyle.Solid, Color.rgba(239, 190, 83, 0.3f))
            .gap(0.35.cssRem)
            .styleModifier {
                property("width", "100%")
                property("box-sizing", "border-box")
            }
    ) {
        Span(
            attrs = Modifier
                .fontSize(0.85.cssRem)
                .fontWeight(FontWeight.Bold)
                .color(Color.rgb(239, 210, 133))
                .toAttrs()
        ) {
            Text(language.text("Race suggestions", "Race-forslag"))
        }
        Div(
            attrs = Modifier
                .fillMaxWidth()
                .styleModifier {
                    property("display", "grid")
                    property("grid-template-columns", "repeat(auto-fit, minmax(160px, 1fr))")
                    property("gap", "0.5rem")
                }
                .toAttrs()
        ) {
            suggestions.forEach { suggestion ->
                RaceSuggestionTile(suggestion, language)
            }
        }
        P(
            attrs = Modifier
                .margin(0.px)
                .fontSize(0.82.cssRem)
                .lineHeight(1.45)
                .color(Color.rgba(245, 248, 244, 0.58f))
                .toAttrs()
        ) {
            Text(language.text("Calculated from the overall Performance Rating difference only, testing all valid starting scores below the race target.", "Beregnet kun fra samlet Performance Rating-forskjell, med alle gyldige startstillinger under race-målet testet."))
        }
    }
}

@Composable
private fun RaceSuggestionTile(suggestion: RaceSuggestion, language: SiteLanguage) {
    Column(
        Modifier
            .padding(leftRight = 0.68.cssRem, topBottom = 0.58.cssRem)
            .borderRadius(12.px)
            .backgroundColor(Color.rgba(0, 0, 0, 0.14f))
            .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.08f))
            .gap(0.25.cssRem)
    ) {
        Span(
            attrs = Modifier
                .fontSize(0.74.cssRem)
                .fontWeight(FontWeight.Bold)
                .color(Color.rgba(245, 248, 244, 0.58f))
                .toAttrs()
        ) {
            Text(language.text("Race to ${suggestion.raceTo}", "Race til ${suggestion.raceTo}"))
        }
        Span(
            attrs = Modifier
                .fontSize(0.98.cssRem)
                .fontWeight(FontWeight.Bold)
                .lineHeight(1.25)
                .color(Colors.White)
                .toAttrs()
        ) {
            Text(suggestion.startText(language))
        }
        Span(
            attrs = Modifier
                .fontSize(0.78.cssRem)
                .lineHeight(1.25)
                .color(Color.rgba(245, 248, 244, 0.64f))
                .toAttrs()
        ) {
            Text(language.text("${suggestion.favorite.name}: ${formatPercent(suggestion.favoriteWinProbability)}", "${suggestion.favorite.name}: ${formatPercent(suggestion.favoriteWinProbability)}"))
        }
    }
}

@Composable
private fun HeadToHeadCard(firstPlayer: FargoPlayer, secondPlayer: FargoPlayer, playerPairs: List<PlayerPairStats>, language: SiteLanguage) {
    val stats = matchupPairStats(firstPlayer, secondPlayer, playerPairs)

    Column(
        Modifier
            .padding(0.85.cssRem)
            .borderRadius(16.px)
            .backgroundColor(Color.rgba(255, 255, 255, 0.07f))
            .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.1f))
            .gap(0.55.cssRem)
            .styleModifier {
                property("width", "100%")
                property("box-sizing", "border-box")
            }
    ) {
        Span(
            attrs = Modifier
                .fontSize(0.85.cssRem)
                .fontWeight(FontWeight.Bold)
                .color(Color.rgba(245, 248, 244, 0.78f))
                .toAttrs()
        ) {
            Text(language.text("Head-to-head rack stats", "Innbyrdes partistatistikk"))
        }
        Div(
            attrs = Modifier
                .fillMaxWidth()
                .styleModifier {
                    property("display", "grid")
                    property("grid-template-columns", "repeat(auto-fit, minmax(170px, 1fr))")
                    property("gap", "0.5rem")
                }
                .toAttrs()
        ) {
            matchupDisciplines().forEach { discipline ->
                HeadToHeadTile(
                    discipline = discipline,
                    stats = stats[discipline.component],
                    firstPlayer = firstPlayer,
                    secondPlayer = secondPlayer,
                    language = language,
                )
            }
        }
    }
}

@Composable
private fun HeadToHeadTile(discipline: FargoDiscipline, stats: PlayerPairStats?, firstPlayer: FargoPlayer, secondPlayer: FargoPlayer, language: SiteLanguage) {
    Column(
        Modifier
            .padding(leftRight = 0.68.cssRem, topBottom = 0.58.cssRem)
            .borderRadius(12.px)
            .backgroundColor(Color.rgba(0, 0, 0, 0.16f))
            .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.08f))
            .gap(0.28.cssRem)
    ) {
        Row(Modifier.gap(0.45.cssRem), verticalAlignment = Alignment.CenterVertically) {
            DisciplineBadge(discipline)
        }
        Span(
            attrs = Modifier
                .fontSize(1.02.cssRem)
                .fontWeight(FontWeight.Bold)
                .lineHeight(1.2)
                .color(Colors.White)
                .toAttrs()
        ) {
            Text(stats?.let { "${it.firstWins}-${it.secondWins}" } ?: "-")
        }
    }
}

@Composable
private fun PlayerListPanel(
    language: SiteLanguage,
    players: List<FargoPlayer>,
    totalPlayers: Int,
    minimumGames: Int,
    selectedBand: Int?,
    bandWidth: Int,
    sortMode: FargoSortMode,
    filter: String,
    onSortMode: (FargoSortMode) -> Unit,
    onFilter: (String) -> Unit,
    onClear: () -> Unit,
    onShowAll: () -> Unit,
) {
    var pageIndex by remember(filter, sortMode, minimumGames, selectedBand) { mutableStateOf(0) }
    val pageCount = maxOf(1, (players.size + 24) / 25)
    val currentPage = pageIndex.coerceAtMost(pageCount - 1)
    val start = currentPage * 25
    Div(attrs = { classes("ratings-panel", "ratings-player-list"); id("player-ratings") }) {
        Div(attrs = { classes("ratings-panel-heading") }) {
            Div {
                P(attrs = { classes("ratings-eyebrow") }) { Text(language.text("FIND YOUR LEVEL", "FINN DITT NIVÅ")) }
                H2 { Text(language.text("Player Ratings", "Spillerratinger")) }
                P(attrs = { classes("ratings-muted"); attr("aria-live", "polite"); attr("aria-atomic", "true") }) {
                    Text(language.text("${players.size} matching players of $totalPlayers rated players", "${players.size} treff blant $totalPlayers ratede spillere"))
                }
            }
            Span(attrs = { classes("ratings-subtle-tag") }) {
                Text(if (minimumGames > 0) language.text("100+ recorded racks", "100+ registrerte partier") else language.text("All rated players", "Alle ratede spillere"))
            }
        }
        Div(attrs = { classes("ratings-list-toolbar") }) {
            Div(attrs = { classes("ratings-search-field") }) {
                Label(forId = "ratings-player-search") { Text(language.text("Find a player", "Finn en spiller")) }
                FargoInput(filter, language.text("Search by name…", "Søk etter navn…"), onFilter, "ratings-player-search")
            }
            Div(attrs = { classes("ratings-sort-field") }) {
                Span(attrs = { classes("ratings-control-label") }) { Text(language.text("Sort rankings by", "Sorter rangeringen etter")) }
                Div(attrs = { classes("ratings-segmented"); attr("role", "group"); attr("aria-label", language.text("Sort rankings by", "Sorter rangeringen etter")) }) {
                    SortButton("Performance Rating", sortMode == FargoSortMode.Fargo) { onSortMode(FargoSortMode.Fargo) }
                    SortButton(language.text("Simple OBK", "Enkel OBK"), sortMode == FargoSortMode.Obk) { onSortMode(FargoSortMode.Obk) }
                }
            }
        }
        Div(attrs = { classes("ratings-list-context") }) {
            Div(attrs = { classes("ratings-chart-legend") }) {
                Span(attrs = { classes("ratings-legend-established") }) { Text(language.text("200+ racks", "200+ partier")) }
                Span(attrs = { classes("ratings-legend-provisional") }) { Text(language.text("Provisional · under 200", "Foreløpig · under 200")) }
            }
            if (selectedBand != null || filter.isNotBlank()) {
                Button(attrs = { classes("ratings-text-button"); onClick { onClear() } }) {
                    Text(if (selectedBand != null) language.text("$selectedBand–<${selectedBand + bandWidth} · Clear filters", "$selectedBand–<${selectedBand + bandWidth} · Fjern filtre") else language.text("Clear search", "Tøm søk"))
                }
            }
        }
        if (players.isEmpty()) {
            Div(attrs = { classes("ratings-empty"); attr("role", "status") }) {
                P { Text(language.text("No players match these filters.", "Ingen spillere samsvarer med filtrene.")) }
                if (minimumGames > 0) {
                    Button(attrs = { classes("ratings-text-button"); onClick { onShowAll() } }) {
                        Text(language.text("Include players with fewer than 100 racks", "Ta med spillere med færre enn 100 partier"))
                    }
                }
            }
        } else {
            Div(attrs = { classes("ratings-table-header"); attr("aria-hidden", "true") }) {
                Span { Text("#") }
                Span { Text(language.text("Player", "Spiller")) }
                Span { Text(language.text("Rating", "Rating")) }
                Span { Text(language.text("Simple OBK", "Enkel OBK")) }
                Span { Text(language.text("Won – lost", "Vunnet – tapt")) }
                Span { Text(language.text("Details", "Detaljer")) }
            }
            Div(attrs = { classes("ratings-player-rows") }) {
                players.drop(start).take(25).forEachIndexed { index, player ->
                    key(player.id) { PlayerRow(start + index + 1, player, language) }
                }
            }
            Div(attrs = { classes("ratings-pagination") }) {
                P(attrs = { classes("ratings-muted"); attr("aria-live", "polite") }) {
                    Text(language.text("${start + 1}–${minOf(start + 25, players.size)} of ${players.size} players", "${start + 1}–${minOf(start + 25, players.size)} av ${players.size} spillere"))
                }
                Div {
                    Button(attrs = { classes("ratings-page-button"); if (currentPage == 0) attr("disabled", ""); onClick { pageIndex = currentPage - 1 } }) { Text(language.text("Previous", "Forrige")) }
                    Span(attrs = { classes("ratings-page-number") }) { Text("${currentPage + 1} / $pageCount") }
                    Button(attrs = { classes("ratings-page-button"); if (currentPage >= pageCount - 1) attr("disabled", ""); onClick { pageIndex = currentPage + 1 } }) { Text(language.text("Next", "Neste")) }
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(index: Int, player: FargoPlayer, language: SiteLanguage) {
    var expanded by remember(player.id) { mutableStateOf(false) }
    val detailId = "rating-performance-${player.id}"
    Div(attrs = { classes("ratings-player"); attr("data-player-id", player.id); attr("data-rating", player.fargoRating.toString()); attr("data-games", player.games.toString()) }) {
        Div(attrs = { classes("ratings-player-main") }) {
            Span(attrs = { classes("ratings-rank") }) { Text(index.toString()) }
            PlayerIdentity(player)
            Div(attrs = { classes("ratings-player-stats") }) {
                PlayerRankingStat("Performance Rating", formatRating(player.fargoRating), if (player.games >= ROBUST_FARGO_GAME_THRESHOLD) "ratings-established" else "ratings-provisional")
                PlayerRankingStat(language.text("Simple OBK", "Enkel OBK"), formatOptionalRating(player.latestHandicap))
                Div(attrs = { classes("ratings-ranking-stat", "ratings-record") }) {
                    Span(attrs = { classes("ratings-mobile-label") }) { Text(language.text("Won – lost", "Vunnet – tapt")) }
                    Span { Text("${player.wins} – ${player.losses}") }
                    Span(attrs = { classes("ratings-record-racks") }) { Text(language.text("${player.games} racks", "${player.games} partier")) }
                }
            }
            ExpandButton(expanded, player.disciplinePerformance.isNotEmpty(), { expanded = !expanded }, language, player.name, detailId)
        }
        if (expanded) {
            Div(attrs = { classes("ratings-player-detail"); id(detailId) }) {
                DisciplinePerformancePanel(player, language)
            }
        }
    }
}

@Composable
private fun ExpandButton(expanded: Boolean, hasDetails: Boolean, onToggle: () -> Unit, language: SiteLanguage, playerName: String = "", controlId: String? = null) {
    Button(
        attrs = Modifier
            .width(2.75.cssRem)
            .padding(0.px)
            .borderRadius(999.px)
            .backgroundColor(if (hasDetails) Color.rgba(239, 190, 83, 0.16f) else Color.rgba(255, 255, 255, 0.08f))
            .border(1.px, LineStyle.Solid, if (hasDetails) Color.rgba(239, 190, 83, 0.38f) else Color.rgba(255, 255, 255, 0.14f))
            .color(if (hasDetails) Color.rgb(247, 219, 143) else Color.rgba(245, 248, 244, 0.66f))
            .fontSize(1.cssRem)
            .fontWeight(FontWeight.Bold)
            .styleModifier {
                property("height", "2.75rem")
                property("cursor", "pointer")
                property("line-height", "1")
                property("flex", "0 0 auto")
            }
            .toAttrs {
                attr("aria-expanded", expanded.toString())
                val action = if (expanded) language.text("Hide performance scores", "Skjul prestasjonsscorer") else language.text("Show performance scores", "Vis prestasjonsscorer")
                attr("aria-label", "$action $playerName".trim())
                attr("title", "$action $playerName".trim())
                if (expanded && controlId != null) attr("aria-controls", controlId)
                if (!hasDetails) attr("disabled", "")
                onClick { onToggle() }
            }
    ) {
        Text(if (expanded) "−" else "+")
    }
}

@Composable
private fun PlayerRankingStat(label: String, value: String, emphasis: String = "") {
    Div(attrs = { classes("ratings-ranking-stat"); if (emphasis.isNotBlank()) classes(emphasis) }) {
        Span(attrs = { classes("ratings-mobile-label") }) { Text(label) }
        Span(attrs = { attr("aria-label", "$label: $value") }) { Text(value) }
    }
}

@Composable
private fun DisciplinePerformancePanel(player: FargoPlayer, language: SiteLanguage) {
    var showInfo by remember(player.id) { mutableStateOf(false) }
    val performanceByComponent = player.disciplinePerformance.associateBy { it.component }
    val bestPerformance = player.disciplinePerformance
        .filter { it.score != null }
        .maxByOrNull { it.score ?: Double.NEGATIVE_INFINITY }

    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 0.4.cssRem)
            .gap(0.55.cssRem)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .gap(0.55.cssRem)
                .flexWrap(FlexWrap.Wrap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Span(
                attrs = Modifier
                    .fontSize(0.82.cssRem)
                    .fontWeight(FontWeight.Bold)
                    .color(Color.rgba(245, 248, 244, 0.68f))
                    .toAttrs()
            ) {
                Text(language.text("Performance scores", "Prestasjonsscorer"))
            }
            PerformanceInfoButton(showInfo, language) { showInfo = !showInfo }
        }
        if (showInfo) {
            P(
                attrs = Modifier
                    .margin(0.px)
                    .padding(0.68.cssRem)
                    .borderRadius(12.px)
                    .backgroundColor(Color.rgba(255, 255, 255, 0.06f))
                    .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.1f))
                    .fontSize(0.82.cssRem)
                    .lineHeight(1.45)
                    .color(Color.rgba(245, 248, 244, 0.68f))
                    .toAttrs()
            ) {
                Text(language.text(
                    "A performance score compares discipline results with rating expectations. Positive is better than expected, negative is worse, and zero is in line with their overall level.",
                    "En prestasjonsscore sammenligner disiplinresultater med ratingforventningene. Positivt er bedre enn forventet, negativt er svakere, og null er på linje med samlet nivå.",
                ))
            }
        }
        Div(
            attrs = Modifier
                .fillMaxWidth()
                .styleModifier {
                    property("display", "grid")
                    property("grid-template-columns", "repeat(auto-fit, minmax(150px, 1fr))")
                    property("gap", "0.5rem")
                }
                .toAttrs()
        ) {
            performanceDisciplines().forEach { discipline ->
                val performance = performanceByComponent[discipline.component]

                Column(
                    Modifier
                        .padding(leftRight = 0.68.cssRem, topBottom = 0.58.cssRem)
                        .borderRadius(12.px)
                        .backgroundColor(Color.rgba(0, 0, 0, 0.18f))
                        .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.08f))
                        .gap(0.28.cssRem)
                ) {
                    Row(Modifier.gap(0.45.cssRem), verticalAlignment = Alignment.CenterVertically) {
                        DisciplineBadge(discipline)
                        Span(
                            attrs = Modifier
                                .fontSize(0.74.cssRem)
                                .fontWeight(FontWeight.Bold)
                                .color(Color.rgba(245, 248, 244, 0.54f))
                                .toAttrs()
                        ) {
                            Text(discipline.label(language))
                        }
                    }
                    Span(
                        attrs = Modifier
                            .fontSize(1.cssRem)
                            .fontWeight(FontWeight.Bold)
                            .lineHeight(1.2)
                            .color(performance?.score?.let { fargoRobustnessColor(performance.games) } ?: Color.rgba(245, 248, 244, 0.52f))
                            .toAttrs()
                    ) {
                        Text(formatPerformanceScore(performance?.score))
                    }
                    Span(
                        attrs = Modifier
                            .fontSize(0.78.cssRem)
                            .lineHeight(1.25)
                            .color(Color.rgba(245, 248, 244, 0.66f))
                            .toAttrs()
                    ) {
                        Text(performance?.let { "${it.wins}-${it.losses} · ${it.games} ${language.text("games", "partier")}" } ?: language.text("No games", "Ingen partier"))
                    }
                }
            }
        }
        Span(
            attrs = Modifier
                .fontSize(0.84.cssRem)
                .lineHeight(1.35)
                .color(Color.rgba(245, 248, 244, 0.68f))
                .toAttrs()
        ) {
            Text(bestPerformanceConclusion(bestPerformance, language))
        }
    }
}

@Composable
private fun PerformanceInfoButton(active: Boolean, language: SiteLanguage, onClick: () -> Unit) {
    Button(
        attrs = Modifier
            .width(1.6.cssRem)
            .height(1.6.cssRem)
            .padding(0.px)
            .borderRadius(999.px)
            .backgroundColor(if (active) Color.rgba(239, 190, 83, 0.16f) else Color.rgba(255, 255, 255, 0.08f))
            .border(1.px, LineStyle.Solid, if (active) Color.rgba(239, 190, 83, 0.38f) else Color.rgba(255, 255, 255, 0.14f))
            .color(if (active) Color.rgb(247, 219, 143) else Color.rgba(245, 248, 244, 0.72f))
            .fontSize(0.82.cssRem)
            .fontWeight(FontWeight.Bold)
            .styleModifier {
                property("cursor", "pointer")
                property("line-height", "1")
            }
            .toAttrs {
                attr("aria-label", language.text("Explain performance scores", "Forklar prestasjonsscorer"))
                attr("title", language.text("Explain performance scores", "Forklar prestasjonsscorer"))
                onClick { onClick() }
            }
    ) {
        Text("i")
    }
}

@Composable
private fun DisciplineBadge(discipline: FargoDiscipline) {
    val ballNumber = discipline.component.toIntOrNull()
    if (ballNumber != null && ballNumber in 8..10) {
        PoolBall(
            ballNumber = ballNumber,
            modifier = Modifier
                .width(1.85.cssRem)
                .height(1.85.cssRem),
        )
        return
    }

    Span(
        attrs = Modifier
            .width(1.85.cssRem)
            .borderRadius(999.px)
            .backgroundColor(discipline.background)
            .border(1.px, LineStyle.Solid, discipline.border)
            .color(discipline.foreground)
            .fontSize(0.72.cssRem)
            .fontWeight(FontWeight.Bold)
            .lineHeight(1.0)
            .styleModifier {
                property("height", "1.85rem")
                property("display", "inline-flex")
                property("align-items", "center")
                property("justify-content", "center")
                property("flex", "0 0 auto")
            }
            .toAttrs()
    ) {
        Text(discipline.badge)
    }
}

@Composable
private fun PlayerIdentity(player: FargoPlayer) {
    Div(attrs = { classes("ratings-player-identity") }) {
        PlayerImage(
            src = player.image,
            alt = player.name,
            width = "2.35rem",
            height = "2.35rem",
            radius = "50%",
        )
        Span(attrs = { classes("ratings-player-name") }) {
            Text(player.name)
        }
        PlayerImage(
            src = player.countryImage,
            alt = "${player.name} country",
            width = "1.65rem",
            height = "1.1rem",
            radius = "3px",
        )
    }
}

@Composable
private fun PlayerImage(src: String, alt: String, width: String, height: String, radius: String) {
    if (src.isBlank()) return

    Img(
        src = src,
        attrs = Modifier
            .styleModifier {
                property("width", width)
                property("height", height)
                property("border-radius", radius)
                property("object-fit", "cover")
                property("flex", "0 0 auto")
                property("background", "rgba(255, 255, 255, 0.1)")
            }
            .toAttrs {
                attr("alt", alt)
                attr("loading", "lazy")
                attr("referrerpolicy", "no-referrer")
            }
    )
}

@Composable
private fun SortButton(label: String, active: Boolean, onClick: () -> Unit) {
    Button(attrs = { classes("ratings-sort-button"); attr("aria-pressed", active.toString()); onClick { onClick() } }) {
        Text(label)
    }
}

@Composable
private fun FargoInput(value: String, placeholder: String, onValue: (String) -> Unit, inputId: String? = null) {
    Input(
        type = InputType.Text,
        attrs = {
            classes("ratings-input")
            if (inputId != null) id(inputId) else attr("aria-label", placeholder)
            attr("value", value)
            attr("placeholder", placeholder)
            attr("autocomplete", "off")
            onInput { onValue(it.value) }
        },
    )
}

@Composable
private fun FargoChip(text: String) {
    Span(
        attrs = Modifier
            .padding(leftRight = 0.72.cssRem, topBottom = 0.4.cssRem)
            .borderRadius(999.px)
            .backgroundColor(Color.rgba(76, 211, 140, 0.13f))
            .border(1.px, LineStyle.Solid, Color.rgba(76, 211, 140, 0.38f))
            .color(Color.rgb(147, 235, 183))
            .fontSize(0.86.cssRem)
            .fontWeight(FontWeight.SemiBold)
            .toAttrs()
    ) {
        Text(text)
    }
}

@Composable
private fun FargoStatLine(label: String, value: String, valueColor: Color = Color.rgba(245, 248, 244, 0.9f)) {
    Div(attrs = { classes("ratings-matchup-stat-line") }) {
        Span {
            Text(label)
        }
        Span(
            attrs = Modifier
                .color(valueColor)
                .toAttrs()
        ) {
            Text(value)
        }
    }
}

private fun parseFargoPlayers(csv: String): List<FargoPlayer> {
    val lines = csv.lineSequence().filter { it.isNotBlank() }.toList()
    if (lines.isEmpty()) return emptyList()

    val header = parseCsvLine(lines.first())
    val columnIndex = header.withIndex().associate { it.value.cleanCsvHeader() to it.index }

    fun List<String>.value(column: String): String {
        val index = columnIndex[column] ?: return ""
        return getOrNull(index).orEmpty()
    }

    fun List<String>.disciplinePerformance(component: String, suffix: String): DisciplinePerformanceScore? {
        val wins = value("wins_$suffix").toIntOrNull() ?: 0
        val losses = value("losses_$suffix").toIntOrNull() ?: 0
        val games = value("performance_games_$suffix").toIntOrNull() ?: wins + losses
        val score = value("discipline_performance_$suffix").toDoubleOrNull()

        return if (score == null && games == 0) {
            null
        } else {
            DisciplinePerformanceScore(
                component = component,
                score = score,
                games = games,
                wins = wins,
                losses = losses,
            )
        }
    }

    return lines.asSequence()
        .drop(1)
        .mapNotNull { line ->
            val columns = parseCsvLine(line)
            val fargoRating = columns.value("fargo_rating").toDoubleOrNull()?.takeIf { it.isFinite() } ?: return@mapNotNull null
            val wins = columns.value("wins").toIntOrNull() ?: 0
            val losses = columns.value("losses").toIntOrNull() ?: 0

            FargoPlayer(
                id = columns.value("player_id").trim(),
                name = columns.value("player_name").trim(),
                image = columns.value("image").trim(),
                countryImage = columns.value("countryImage").trim(),
                fargoRating = fargoRating,
                latestHandicap = columns.value("latest_handicap").toDoubleOrNull(),
                games = columns.value("games").toIntOrNull() ?: wins + losses,
                wins = wins,
                losses = losses,
                disciplinePerformance = listOfNotNull(
                    columns.disciplinePerformance(EIGHT_BALL_COMPONENT, "8_ball"),
                    columns.disciplinePerformance(NINE_BALL_COMPONENT, "9_ball"),
                    columns.disciplinePerformance(TEN_BALL_COMPONENT, "10_ball"),
                ),
            )
        }
        .toList()
}

private fun parsePlayerPairs(csv: String): List<PlayerPairStats> {
    val lines = csv.lineSequence().filter { it.isNotBlank() }.toList()
    if (lines.isEmpty()) return emptyList()

    val header = parseCsvLine(lines.first())
    val columnIndex = header.withIndex().associate { it.value.cleanCsvHeader() to it.index }

    fun List<String>.value(column: String): String {
        val index = columnIndex[column] ?: return ""
        return getOrNull(index).orEmpty()
    }

    fun List<String>.valueAny(vararg columns: String): String {
        return columns.firstNotNullOfOrNull { column -> value(column).takeIf { it.isNotBlank() } }.orEmpty()
    }

    fun List<String>.pairStats(
        firstPlayerId: String,
        secondPlayerId: String,
        component: String,
        winsSuffix: String,
    ): PlayerPairStats? {
        val firstWins = value("player1_wins$winsSuffix").toIntOrNull()
        val secondWins = value("player2_wins$winsSuffix").toIntOrNull()
        val games = value("games$winsSuffix").toIntOrNull()

        return if (firstWins == null || secondWins == null || games == null || games == 0) {
            null
        } else {
            PlayerPairStats(
                firstPlayerId = firstPlayerId,
                secondPlayerId = secondPlayerId,
                component = component,
                firstWins = firstWins,
                secondWins = secondWins,
                games = games,
            )
        }
    }

    return lines.asSequence()
        .drop(1)
        .flatMap { line ->
            val columns = parseCsvLine(line)
            val firstPlayerId = columns.valueAny("first_player_id", "player1_id", "player_1_id", "player_a_id", "player_id_1", "player_id_a", "p1_id", "player_id").trim()
            val secondPlayerId = columns.valueAny("second_player_id", "player2_id", "player_2_id", "player_b_id", "player_id_2", "player_id_b", "p2_id", "opponent_id").trim()

            if (firstPlayerId.isBlank() || secondPlayerId.isBlank()) {
                return@flatMap emptyList<PlayerPairStats>().asSequence()
            }

            listOfNotNull(
                columns.pairStats(firstPlayerId, secondPlayerId, OVERALL_COMPONENT, ""),
                columns.pairStats(firstPlayerId, secondPlayerId, EIGHT_BALL_COMPONENT, "_8_ball"),
                columns.pairStats(firstPlayerId, secondPlayerId, NINE_BALL_COMPONENT, "_9_ball"),
                columns.pairStats(firstPlayerId, secondPlayerId, TEN_BALL_COMPONENT, "_10_ball"),
            ).asSequence()
        }
        .toList()
}

private fun normalizeComponent(value: String): String {
    val normalized = value.trim().lowercase()
    return when (normalized) {
        "", "1", "all", "overall", "total", "totalt" -> OVERALL_COMPONENT
        "8", "8ball", "8-ball", "eight", "eight-ball" -> "8"
        "9", "9ball", "9-ball", "nine", "nine-ball" -> "9"
        "10", "10ball", "10-ball", "ten", "ten-ball" -> "10"
        else -> value.trim()
    }
}

private fun matchupPairStats(firstPlayer: FargoPlayer, secondPlayer: FargoPlayer, playerPairs: List<PlayerPairStats>): Map<String, PlayerPairStats> {
    return playerPairs
        .mapNotNull { pair ->
            val component = normalizeComponent(pair.component)
            when {
                pair.firstPlayerId == firstPlayer.id && pair.secondPlayerId == secondPlayer.id -> pair.copy(component = component)
                pair.firstPlayerId == secondPlayer.id && pair.secondPlayerId == firstPlayer.id -> PlayerPairStats(
                    firstPlayerId = firstPlayer.id,
                    secondPlayerId = secondPlayer.id,
                    component = component,
                    firstWins = pair.secondWins,
                    secondWins = pair.firstWins,
                    games = pair.games,
                )
                else -> null
            }
        }
        .groupBy { it.component }
        .mapValues { (_, stats) ->
            stats.reduce { acc, stat ->
                acc.copy(
                    firstWins = acc.firstWins + stat.firstWins,
                    secondWins = acc.secondWins + stat.secondWins,
                    games = acc.games + stat.games,
                )
            }
        }
}

private fun parseCsvLine(line: String): List<String> {
    val values = mutableListOf<String>()
    val current = StringBuilder()
    var quoted = false
    var index = 0
    while (index < line.length) {
        val char = line[index]
        when {
            char == '"' && quoted && index + 1 < line.length && line[index + 1] == '"' -> {
                current.append('"')
                index += 1
            }
            char == '"' -> quoted = !quoted
            char == ',' && !quoted -> {
                values += current.toString()
                current.clear()
            }
            else -> current.append(char)
        }
        index += 1
    }
    values += current.toString()
    return values
}

private fun String.cleanCsvHeader(): String = trim().removePrefix("\uFEFF")

private fun parseFargoHistoryYearsFromCsv(csv: String): String {
    val years = csv.lineSequence()
        .drop(1)
        .mapNotNull { line -> parseCsvLine(line).firstOrNull()?.trim()?.toIntOrNull() }
        .toList()

    val firstYear = years.minOrNull() ?: return "?"
    val lastYear = years.maxOrNull() ?: return firstYear.toString()
    return if (firstYear == lastYear) firstYear.toString() else "$firstYear-$lastYear"
}

private val robustFargoColor = Color.rgb(126, 218, 116)

private val provisionalFargoColor = Color.rgb(239, 190, 83)

private fun performanceDisciplines(): List<FargoDiscipline> {
    return matchupDisciplines().filter { it.component != OVERALL_COMPONENT }
}

private fun matchupDisciplines(): List<FargoDiscipline> = listOf(
    FargoDiscipline(
        component = OVERALL_COMPONENT,
        badge = "All",
        english = "Overall",
        norwegian = "Totalt",
        background = Color.rgba(245, 248, 244, 0.12f),
        border = Color.rgba(245, 248, 244, 0.26f),
        foreground = Color.rgba(245, 248, 244, 0.88f),
    ),
    FargoDiscipline(
        component = "8",
        badge = "8",
        english = "8-ball",
        norwegian = "8-ball",
        background = Color.rgba(36, 36, 36, 0.92f),
        border = Color.rgba(255, 255, 255, 0.24f),
        foreground = Colors.White,
    ),
    FargoDiscipline(
        component = "9",
        badge = "9",
        english = "9-ball",
        norwegian = "9-ball",
        background = Color.rgba(239, 190, 83, 0.24f),
        border = Color.rgba(239, 190, 83, 0.48f),
        foreground = Color.rgb(247, 219, 143),
    ),
    FargoDiscipline(
        component = "10",
        badge = "10",
        english = "10-ball",
        norwegian = "10-ball",
        background = Color.rgba(78, 167, 255, 0.2f),
        border = Color.rgba(78, 167, 255, 0.44f),
        foreground = Color.rgb(164, 210, 255),
    ),
)

private fun bestPerformanceConclusion(bestPerformance: DisciplinePerformanceScore?, language: SiteLanguage): String {
    val bestDiscipline = bestPerformance?.let { performance ->
        performanceDisciplines().firstOrNull { it.component == performance.component }
    }

    return if (bestPerformance == null || bestDiscipline == null || bestPerformance.score == null) {
        language.text(
            "No discipline performance conclusion yet.",
            "Ingen konklusjon for disiplinprestasjon ennå.",
        )
    } else {
        language.text(
            "Best discipline performance: ${bestDiscipline.label(language)} (${formatPerformanceScore(bestPerformance.score)}).",
            "Beste disiplinprestasjon: ${bestDiscipline.label(language)} (${formatPerformanceScore(bestPerformance.score)}).",
        )
    }
}

private fun fargoRobustnessColor(games: Int): Color {
    return if (games >= ROBUST_FARGO_GAME_THRESHOLD) robustFargoColor else provisionalFargoColor
}

private fun fargoGameProbability(rating: Double, opponentRating: Double): Double {
    return 1.0 / (1.0 + 2.0.pow((opponentRating - rating) / 100.0))
}

private fun raceSuggestion(raceTo: Int, firstPlayer: FargoPlayer, secondPlayer: FargoPlayer, firstProbability: Double): RaceSuggestion {
    val favorite = if (firstProbability >= 0.5) firstPlayer else secondPlayer
    val underdog = if (favorite == firstPlayer) secondPlayer else firstPlayer
    val favoriteRackProbability = if (favorite == firstPlayer) firstProbability else 1.0 - firstProbability

    val starts = buildList {
        add(0 to 0)
        for (favoriteStart in 0 until raceTo) {
            for (underdogStart in (favoriteStart + 1) until raceTo) {
                add(favoriteStart to underdogStart)
            }
        }
    }
    val bestStart = starts.minByOrNull { (favoriteStart, underdogStart) ->
        val favoriteTarget = raceTo - favoriteStart
        val underdogTarget = raceTo - underdogStart
        abs(matchWinProbability(favoriteRackProbability, favoriteTarget, underdogTarget) - 0.5)
    } ?: (0 to 0)

    val favoriteStart = bestStart.first
    val underdogStart = bestStart.second
    val favoriteMatchProbability = matchWinProbability(
        favoriteRackProbability,
        raceTo - favoriteStart,
        raceTo - underdogStart,
    )
    return RaceSuggestion(
        raceTo = raceTo,
        favorite = favorite,
        underdog = underdog,
        favoriteStart = favoriteStart,
        underdogStart = underdogStart,
        favoriteWinProbability = favoriteMatchProbability,
    )
}

private fun matchWinProbability(rackProbability: Double, favoriteTarget: Int, underdogTarget: Int): Double {
    var probability = 0.0
    for (underdogWins in 0 until underdogTarget) {
        probability += combinations(favoriteTarget - 1 + underdogWins, underdogWins) *
            rackProbability.pow(favoriteTarget) *
            (1.0 - rackProbability).pow(underdogWins)
    }
    return probability.coerceIn(0.0, 1.0)
}

private fun combinations(n: Int, k: Int): Double {
    if (k < 0 || k > n) return 0.0
    val effectiveK = minOf(k, n - k)
    var result = 1.0
    for (i in 1..effectiveK) {
        result = result * (n - effectiveK + i) / i
    }
    return result
}

private fun formatRating(value: Double): String = value.toInt().toString()

private fun formatOptionalRating(value: Double?): String = value?.toInt()?.toString() ?: "-"

private fun formatPerformanceScore(value: Double?): String {
    if (value == null) return "-"
    val rounded = kotlin.math.round(value * 1000.0) / 1000.0
    val sign = if (rounded > 0.0) "+" else ""
    return "$sign$rounded"
}

private fun formatPercent(value: Double): String = "${(value * 1000.0).toInt() / 10.0}%"

private fun fetchFargoText(url: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
    js("fetch(url).then(function(response) { if (!response.ok) { throw new Error(response.status + ' ' + response.statusText); } return response.text(); }).then(function(text) { onSuccess(text); }).catch(function(error) { onError(String(error)); });")
}
