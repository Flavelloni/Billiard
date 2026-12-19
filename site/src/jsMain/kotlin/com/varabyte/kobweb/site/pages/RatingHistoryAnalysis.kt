package com.varabyte.kobweb.site.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.data.add
import com.varabyte.kobweb.core.init.InitRoute
import com.varabyte.kobweb.core.init.InitRouteContext
import com.varabyte.kobweb.core.layout.Layout
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.site.components.layouts.PageLayoutData
import com.varabyte.kobweb.site.model.LocalSiteLanguage
import com.varabyte.kobweb.site.model.SiteLanguage
import com.varabyte.kobweb.site.model.text
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.*

private const val HISTORY_ANALYSIS_ASSETS = "/analysis/cuescore-history-2026-12-19"
private const val HISTORY_ANALYSIS_SOURCE =
    "https://github.com/Flavelloni/Cue-Score/blob/09461ee99b6dae7b530f6900fbf144006f53b8fc/combined/player_fargo_ratings.csv"
private val analysisAccent = Color.rgb(137, 188, 255)
private val analysisText = Color.rgb(209, 221, 217)

@InitRoute
fun initRatingHistoryAnalysisPage(ctx: InitRouteContext) {
    ctx.data.add(
        PageLayoutData(
            "Rating History Analysis",
            "The graph, full analysis and data behind the relationship between calculated pool ratings and recorded CueScore history.",
        )
    )
}

@Page("/rating-history-analysis")
@Composable
@Layout(".components.layouts.PageLayout")
fun RatingHistoryAnalysisPage() {
    val language = LocalSiteLanguage.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(leftRight = 1.25.cssRem, top = 2.5.cssRem, bottom = 4.cssRem)
            .color(analysisText)
            .styleModifier {
                property("box-sizing", "border-box")
                property("min-height", "calc(100vh - 64px)")
                property("background", "linear-gradient(145deg, #071012 0%, #13201b 48%, #15131d 100%)")
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.fillMaxWidth().maxWidth(1180.px).gap(1.5.cssRem)
                .styleModifier { property("min-width", "0") }
        ) {
            AnalysisLink("/obk-fargo", language.text("Performance Rating", "Performance Rating"))
            P(Modifier.margin(0.px).color(analysisAccent).fontWeight(FontWeight.SemiBold).toAttrs()) {
                Text(language.text("RESEARCH · 19 DECEMBER 2026", "ANALYSE · 19. DESEMBER 2026"))
            }
            H1(
                Modifier.margin(0.px).color(Colors.White).lineHeight(1.08)
                    .styleModifier { property("font-size", "clamp(2rem, 5vw, 3.4rem)") }
                    .toAttrs()
            ) {
                Text(language.text("Rating & CueScore history", "Rating og CueScore-historikk"))
            }
            AnalysisParagraph(
                language,
                "Players with longer recorded CueScore histories tend to have higher calculated ratings. The association is statistically significant and moderate, with substantial variation between players.",
                "Spillere med lengre registrert turneringshistorikk på CueScore har gjerne høyere beregnet rating. Sammenhengen er statistisk signifikant og moderat, med stor variasjon mellom spillerne.",
            )
            Div(
                Modifier.padding(1.2.cssRem).borderRadius(16.px)
                    .backgroundColor(Color.rgba(239, 190, 83, 0.09f))
                    .border(1.px, LineStyle.Solid, Color.rgba(239, 190, 83, 0.35f)).toAttrs()
            ) {
                AnalysisParagraph(
                    language,
                    "What tenure means here: years since the earliest recorded public tournament. Public player data does not expose signup dates, and imported historical events can predate profile creation. This analysis cannot establish the relationship with exact registration age or measure an individual player's improvement.",
                    "Hva historikklengde betyr her: år siden den første offentlig registrerte turneringen. Offentlige spillerdata viser ikke registreringsdato, og importerte historiske turneringer kan være eldre enn profilen. Analysen fastslår derfor ikke sammenhengen med faktisk kontoalder eller en enkelt spillers forbedring.",
                )
            }
            Div(
                Modifier.fillMaxWidth().gap(1.cssRem).styleModifier {
                    property("display", "grid")
                    property("grid-template-columns", "repeat(auto-fit, minmax(min(100%, 220px), 1fr))")
                }.toAttrs()
            ) {
                AnalysisStatistic("1,028", language.text("Players analyzed", "Analyserte spillere"), language.text("Histories passing the date checks", "Historikk som besto datokontrollene"))
                AnalysisStatistic("0.322", language.text("Pearson correlation", "Pearson-korrelasjon"), "95% CI: 0.266–0.376 · p = 2.94e-26")
                AnalysisStatistic("0.324", language.text("Spearman rank correlation", "Spearman-rangkorrelasjon"), "95% CI: 0.264–0.381 · p = 1.25e-26")
                AnalysisStatistic("10.4%", language.text("Rating variation explained", "Forklart variasjon i rating"), language.text("By the unadjusted linear model", "I den ujusterte lineære modellen"))
            }
            Div(Modifier.styleModifier {
                property("display", "flex")
                property("flex-wrap", "wrap")
                property("gap", "0.75rem 1.5rem")
            }.toAttrs { attr("aria-label", language.text("Analysis sections", "Analysens deler")) }) {
                AnalysisLink("#graph", language.text("Graph", "Graf"))
                AnalysisLink("#full-analysis", language.text("Full analysis", "Full analyse"))
                AnalysisLink("#methods", language.text("Methods & limitations", "Metoder og begrensninger"))
                AnalysisLink("#downloads", language.text("Downloads & sources", "Nedlastinger og kilder"))
            }

            AnalysisSection("graph", language.text("The relationship at a glance", "Sammenhengen i ett bilde")) {
                Div(Modifier.fillMaxWidth().toAttrs {
                    attr("role", "figure")
                    attr("aria-labelledby", "history-graph-caption")
                }) {
                    A(href = BasePath.prependTo("$HISTORY_ANALYSIS_ASSETS/rating_vs_cuescore_tenure.png")) {
                        Img(
                            src = BasePath.prependTo("$HISTORY_ANALYSIS_ASSETS/rating_vs_cuescore_tenure.png"),
                            alt = language.text(
                                "Scatterplot of calculated rating against years since first recorded tournament for 1,028 players, with a fitted line and 95% confidence band. Pearson r is 0.322. The adjacent panel shows mean ratings and confidence intervals in two-year history bands.",
                                "Punktdiagram over beregnet rating og år siden første registrerte turnering for 1 028 spillere, med regresjonslinje og 95 % konfidensbånd. Pearson r er 0,322. Panelet ved siden av viser gjennomsnittlig rating og konfidensintervaller i toårsgrupper.",
                            ),
                            attrs = Modifier.fillMaxWidth().borderRadius(12.px).styleModifier {
                                property("display", "block")
                                property("height", "auto")
                                property("background", "#f8fafc")
                            }.toAttrs {
                                attr("width", "2920")
                                attr("height", "1500")
                                attr("decoding", "async")
                            },
                        )
                    }
                    P(Modifier.margin(top = 1.cssRem, bottom = 0.px).lineHeight(1.65).toAttrs {
                        attr("id", "history-graph-caption")
                    }) {
                        Text(language.text(
                            "Each dot is one player. Blue dots have at least 100 recorded games in the rating dataset. Orange shows the linear fit and its 95% confidence interval for the mean; the right panel groups players into two-year bands with bootstrap confidence intervals. Select the graph to view it at full size.",
                            "Hvert punkt er én spiller. Blå punkter har minst 100 registrerte partier i ratinggrunnlaget. Oransje viser den lineære modellen og et 95 % konfidensintervall for gjennomsnittet. Høyre panel grupperer spillerne i toårsintervaller med bootstrap-konfidensintervaller. Velg grafen for å se den i full størrelse.",
                        ))
                    }
                }
            }

            AnalysisSection("full-analysis", language.text("Full analysis", "Full analyse")) {
                AnalysisSubheading(language.text("Question and dataset", "Spørsmål og datagrunnlag"))
                AnalysisParagraph(
                    language,
                    "We tested whether our Fargo-inspired ratings from the combined Oslo BK and ostkanten dataset are associated with the length of a player's recorded CueScore history. The ratings are our own calculations, not official FargoRate ratings. Both ratings and histories are a fixed snapshot analyzed as of 19 December 2026.",
                    "Vi undersøkte om våre Fargo-inspirerte ratinger fra det kombinerte Oslo BK- og ostkanten-datasettet henger sammen med lengden på spillerens registrerte CueScore-historikk. Ratingene er våre egne beregninger, ikke offisielle FargoRate-ratinger. Ratinger og historikk er et fast øyeblikksbilde analysert per 19. desember 2026.",
                )
                AnalysisTable(
                    language.text("Cohort selection", "Utvalg av spillere"),
                    listOf(language.text("Selection step", "Utvalgstrinn"), language.text("Players", "Spillere"), language.text("Exclusions", "Utelatelser")),
                    listOf(
                        listOf(language.text("All players in the source CSV", "Alle spillere i kildefilen"), "1,156", "—"),
                        listOf(language.text("Players with a numeric rating", "Spillere med tallfestet rating"), "1,034", language.text("122 unrated", "122 uten rating")),
                        listOf(language.text("Public tournament histories retrieved", "Offentlig turneringshistorikk hentet"), "1,032", language.text("2 profiles returned HTTP 410 Gone", "2 profiler returnerte HTTP 410 Gone")),
                        listOf(language.text("Primary analysis after date checks", "Hovedanalyse etter datokontroll"), "1,028", language.text("4 inconsistent histories", "4 inkonsistente historikker")),
                    ),
                )
                AnalysisParagraph(
                    language,
                    "Players were joined by CueScore player ID. We searched their public tournament-history pagination for the earliest event, checked chronological ordering across the search pages, and scanned the full history when ordering failed. A history was excluded from the primary analysis if its first visible event was more than one day later than an event already known from the rating dataset. All four such histories remain in the all-available sensitivity check and downloadable player data.",
                    "Spillerne ble koblet med CueScore-spiller-ID. Vi søkte gjennom sidene i den offentlige turneringshistorikken etter den tidligste turneringen, kontrollerte kronologisk rekkefølge på søkesidene og gjennomgikk hele historikken når rekkefølgen ikke holdt. En historikk ble utelatt fra hovedanalysen dersom første synlige turnering var mer enn én dag senere enn en turnering som allerede var kjent fra ratinggrunnlaget. Alle fire er beholdt i sensitivitetsanalysen av all tilgjengelig historikk og i spillerdataene som kan lastes ned.",
                )
                AnalysisParagraph(
                    language,
                    "Recorded history spans 18 December 2011 to 7 December 2026. In the primary cohort, 122 players have an earliest event before 2015, and the median rating-sample game count is 35. Fifteen sampled earliest dates were independently checked against the official tournament API using each event's timezone; all 15 matched.",
                    "Første registrerte turnering strekker seg fra 18. desember 2011 til 7. desember 2026. I hovedutvalget har 122 spillere en første turnering før 2015, og medianen er 35 partier i ratinggrunnlaget. Femten utvalgte tidligste datoer ble kontrollert uavhengig mot det offisielle turnerings-API-et med turneringens tidssone. Alle 15 stemte.",
                )

                AnalysisSubheading(language.text("Main findings", "Hovedfunn"))
                AnalysisParagraph(
                    language,
                    "Pearson r = 0.3222 (95% CI 0.2663–0.3759; two-sided p = 2.94e-26). Spearman rho = 0.3245 (95% paired-bootstrap CI 0.2641–0.3810; two-sided p = 1.25e-26). Both conventional tests support a positive association at the 5% significance level.",
                    "Pearson r = 0,3222 (95 % KI 0,2663–0,3759; tosidig p = 2,94e-26). Spearman rho = 0,3245 (95 % paret bootstrap-KI 0,2641–0,3810; tosidig p = 1,25e-26). Begge de vanlige testene støtter en positiv sammenheng ved et signifikansnivå på 5 %.",
                )
                AnalysisParagraph(
                    language,
                    "The unadjusted linear association is +7.12 rating points per additional year of recorded history (HC3 95% CI +5.77 to +8.47; regression p = 6.36e-24). R-squared is 10.38%, so recorded history accounts for only a limited part of the rating differences. This compares different players; it is not a prediction that an individual gains seven points a year.",
                    "Den ujusterte lineære sammenhengen er +7,12 ratingpoeng per ekstra år med registrert historikk (HC3 95 % KI +5,77 til +8,47; regresjonens p = 6,36e-24). R-kvadrat er 10,38 %, så historikklengden forklarer bare en begrenset del av ratingforskjellene. Dette sammenligner ulike spillere og er ikke en prognose om at en enkelt spiller får sju poeng mer per år.",
                )

                AnalysisSubheading(language.text("Sensitivity checks", "Sensitivitetsanalyser"))
                AnalysisTable(
                    language.text("Correlations across player cohorts", "Korrelasjoner i ulike spillerutvalg"),
                    listOf(language.text("Cohort", "Utvalg"), "n", "Pearson r", "Pearson p", "Spearman rho", "Spearman p", language.text("Slope/year", "Stigning/år")),
                    listOf(
                        listOf(language.text("Primary cohort", "Hovedutvalg"), "1,028", "0.322", "2.94e-26", "0.324", "1.25e-26", "+7.12"),
                        listOf(language.text("All available histories", "All tilgjengelig historikk"), "1,032", "0.317", "1.46e-25", "0.320", "4.99e-26", "+6.97"),
                        listOf(language.text("At least 50 recorded games", "Minst 50 registrerte partier"), "440", "0.369", "1.17e-15", "0.397", "4.18e-18", "+9.10"),
                        listOf(language.text("At least 100 recorded games", "Minst 100 registrerte partier"), "315", "0.365", "2.45e-11", "0.384", "1.70e-12", "+8.36"),
                        listOf(language.text("At least 200 recorded games", "Minst 200 registrerte partier"), "218", "0.423", "7.26e-11", "0.442", "7.88e-12", "+9.21"),
                        listOf(language.text("Active in the last 365 days", "Aktiv siste 365 dager"), "372", "0.556", "1.38e-31", "0.560", "4.53e-32", "+11.72"),
                        listOf(language.text("First event in 2015 or later", "Første turnering i 2015 eller senere"), "906", "0.206", "3.72e-10", "0.226", "6.01e-12", "+4.60"),
                        listOf(language.text("Norway flag only", "Kun norsk flagg"), "767", "0.380", "8.31e-28", "0.375", "4.42e-27", "+8.24"),
                    ),
                )
                AnalysisParagraph(
                    language,
                    "The pattern persists with larger game samples and after removing pre-2015 events. It is stronger among players active in the rating dataset within the last year. Activity and game counts here refer to the selected rating dataset, not all lifetime play or all CueScore activity. These are exploratory checks; their p-values are not adjusted for multiple comparisons.",
                    "Mønsteret består ved større partiutvalg og når turneringer fra før 2015 tas bort. Det er sterkere blant spillere som var aktive i ratinggrunnlaget siste år. Aktivitet og antall partier viser her til det utvalgte ratinggrunnlaget, ikke all spilling gjennom livet eller all CueScore-aktivitet. Dette er utforskende kontroller. P-verdiene er ikke justert for multiple sammenligninger.",
                )

                AnalysisSubheading(language.text("Adjusted associations", "Justerte sammenhenger"))
                AnalysisTable(
                    language.text("Adjusted regression results", "Resultater fra justert regresjon"),
                    listOf(language.text("Adjustment", "Justering"), "n", language.text("Points/year", "Poeng/år"), "95% CI", "p", language.text("Model R²", "Modellens R²")),
                    listOf(
                        listOf(language.text("Game count", "Antall partier"), "1,028", "+5.09", "+3.94 to +6.23", "1.16e-17", "38.14%"),
                        listOf(language.text("Game count, recency, Norway flag", "Antall partier, aktivitet, norsk flagg"), "1,028", "+7.81", "+6.51 to +9.11", "3.61e-30", "45.02%"),
                    ),
                )
                AnalysisParagraph(
                    language,
                    "The models use log(1 + recorded games); the second also includes years since the latest rating-dataset tournament and a Norway-flag indicator. Confidence intervals use HC3 robust standard errors. The tenure association remains positive under these adjustments. Game count may lie on the pathway between longer history and rating, so adjustment does not identify a causal effect.",
                    "Modellene bruker log(1 + registrerte partier). Den andre inkluderer også år siden siste turnering i ratinggrunnlaget og en indikator for norsk flagg. Konfidensintervallene bruker HC3-robuste standardfeil. Sammenhengen med historikklengde forblir positiv etter disse justeringene. Antall partier kan være et mellomledd mellom lengre historikk og rating, så justeringen identifiserer ikke en årsakseffekt.",
                )

                AnalysisSubheading(language.text("Ratings by history length", "Rating etter historikklengde"))
                AnalysisTable(
                    language.text("Two-year history bands", "Historikk i toårsgrupper"),
                    listOf(language.text("Years of history", "År med historikk"), "n", language.text("Mean rating", "Gjennomsnitt"), language.text("Median rating", "Median"), language.text("95% CI of mean", "95 % KI for gjennomsnitt")),
                    listOf(
                        listOf("0–2", "105", "419.24", "402.37", "406.92–432.39"),
                        listOf("2–4", "112", "436.36", "407.32", "424.93–448.37"),
                        listOf("4–6", "140", "444.80", "416.74", "433.46–456.47"),
                        listOf("6–8", "168", "434.48", "406.47", "426.09–443.58"),
                        listOf("8–10", "239", "441.65", "410.36", "432.89–450.93"),
                        listOf("10–12", "142", "484.32", "469.65", "470.20–499.17"),
                        listOf("12–14", "116", "527.80", "538.42", "509.53–546.28"),
                        listOf("14–16", "6", "479.15", "446.11", "415.88–550.37"),
                    ),
                )
                AnalysisParagraph(
                    language,
                    "Bands include the lower bound and exclude the upper bound. Intervals are 95% percentile-bootstrap confidence intervals for each mean. The oldest band has only six players and a wide interval; the relationship is not a steady increase at every history length.",
                    "Gruppene inkluderer nedre grense og utelater øvre grense. Intervallene er 95 % persentil-bootstrap-konfidensintervaller for hvert gjennomsnitt. Gruppen med lengst historikk har bare seks spillere og et bredt intervall. Sammenhengen er ikke en jevn økning ved hver historikklengde.",
                )
            }

            AnalysisSection("methods", language.text("Methods & interpretation limits", "Metoder og begrensninger")) {
                AnalysisParagraph(
                    language,
                    "Tenure is the number of days from the earliest recorded tournament date to 19 December 2026, divided by 365.2425. Each player has equal weight. Tests are two-sided with alpha = 0.05. Pearson confidence intervals use the Fisher transform. Spearman intervals use 5,000 paired percentile-bootstrap resamples. The regression is ordinary least squares with HC3 heteroskedasticity-robust standard errors. Graph bands describe uncertainty in the fitted mean, not predictions for individual players. Two-year band means use 5,000 percentile-bootstrap resamples. The random seed is 20261219.",
                    "Historikklengden er antall dager fra første registrerte turneringsdato til 19. desember 2026, delt på 365,2425. Hver spiller vektes likt. Testene er tosidige med alfa = 0,05. Pearson-intervallene bruker Fisher-transformasjonen. Spearman-intervallene bruker 5 000 parede persentil-bootstrap-utvalg. Regresjonen bruker ordinær minste kvadraters metode med HC3-robuste standardfeil. Båndet i grafen viser usikkerhet i modellens gjennomsnitt, ikke prediksjoner for enkeltspillere. Gjennomsnitt i toårsgruppene bruker 5 000 persentil-bootstrap-utvalg. Tilfeldighetsfrøet er 20261219.",
                )
                Ul(Modifier.margin(0.px).padding(left = 1.4.cssRem).lineHeight(1.75).toAttrs()) {
                    listOf(
                        language.text("Registration dates were absent from the public participant API and inspected profile pages. The first event is not a verified signup date or a guaranteed lower bound on account age.", "Registreringsdatoer manglet i det offentlige deltaker-API-et og profilsidene som ble undersøkt. Første turnering er ikke en bekreftet registreringsdato eller en garantert nedre grense for kontoalder."),
                        language.text("Historical tournaments may have been imported after they took place, so event dates can predate profile creation.", "Historiske turneringer kan ha blitt importert etter at de ble spilt, slik at turneringsdatoen er eldre enn profilen."),
                        language.text("This is a cross-sectional association between current calculated ratings and historical records, not a longitudinal measurement of improvement or evidence of causation.", "Dette er en tverrsnittssammenheng mellom beregnet rating og historiske oppføringer, ikke en måling av utvikling over tid eller bevis på årsakssammenheng."),
                        language.text("The selected Oslo BK/ostkanten cohort is not representative of all CueScore players. Its game counts are not lifetime experience.", "Det utvalgte Oslo BK-/ostkanten-grunnlaget er ikke representativt for alle CueScore-spillere. Antall partier er ikke et mål på erfaring gjennom hele livet."),
                        language.text("Ratings share a match network. Standard player-level p-values and bootstrap intervals assume more independence than may hold exactly.", "Ratingene deler et nettverk av kamper. Vanlige p-verdier og bootstrap-intervaller på spillernivå forutsetter mer uavhengighet enn det som nødvendigvis er tilfelle."),
                        language.text("Prior skill, selection, continued participation, country, activity and rating-estimation effects can all contribute to the observed association.", "Tidligere ferdigheter, utvalg, fortsatt deltakelse, land, aktivitet og effekter av ratingberegningen kan alle bidra til den observerte sammenhengen."),
                        language.text("Two unavailable profiles and four incomplete public histories were excluded from the main result. The four incomplete histories are included in a separate sensitivity check.", "To utilgjengelige profiler og fire ufullstendige offentlige historikker ble utelatt fra hovedresultatet. De fire ufullstendige historikkene inngår i en egen sensitivitetsanalyse."),
                    ).forEach { limitation ->
                        Li(Modifier.margin(bottom = 0.7.cssRem).toAttrs()) { Text(limitation) }
                    }
                }
            }

            AnalysisSection("downloads", language.text("Downloads & sources", "Nedlastinger og kilder")) {
                AnalysisParagraph(
                    language,
                    "The files below preserve the analyzed snapshot and full-precision results. Player data includes source URLs, date-quality flags and the primary-analysis inclusion flag. The report and graph are available in English.",
                    "Filene nedenfor bevarer det analyserte øyeblikksbildet og resultater med full presisjon. Spillerdata inkluderer kildeadresser, datokvalitetsflagg og markering av om spilleren inngår i hovedanalysen. Rapporten og grafen er tilgjengelige på engelsk.",
                )
                Div(Modifier.styleModifier {
                    property("display", "flex")
                    property("flex-wrap", "wrap")
                    property("gap", "1rem 1.5rem")
                }.toAttrs()) {
                    AnalysisDownload("analysis.md", language.text("Full report (Markdown)", "Fullrapport (Markdown)"))
                    AnalysisDownload("rating_vs_cuescore_tenure.png", language.text("Graph (PNG)", "Graf (PNG)"))
                    AnalysisDownload("rating_vs_cuescore_tenure.svg", language.text("Graph (SVG)", "Graf (SVG)"))
                    AnalysisDownload("rating_vs_cuescore_tenure.pdf", language.text("Graph (PDF)", "Graf (PDF)"))
                    AnalysisDownload("player_tenure_analysis.csv", language.text("Player data (CSV)", "Spillerdata (CSV)"))
                    AnalysisDownload("correlation_results.csv", language.text("Correlation results (CSV)", "Korrelasjonsresultater (CSV)"))
                    AnalysisDownload("tenure_band_summary.csv", language.text("History bands (CSV)", "Historikkgrupper (CSV)"))
                    AnalysisDownload("analysis_summary.json", language.text("All statistics (JSON)", "All statistikk (JSON)"))
                    AnalysisDownload("collection_manifest.json", language.text("Collection details (JSON)", "Innsamlingsdetaljer (JSON)"))
                    AnalysisDownload("source_validation.json", language.text("Date verification (JSON)", "Datokontroll (JSON)"))
                }
                AnalysisSubheading(language.text("Sources and reproducibility", "Kilder og etterprøvbarhet"))
                AnalysisLink(HISTORY_ANALYSIS_SOURCE, language.text("Pinned ratings CSV · Cue-Score commit 09461ee", "Fast versjon av ratingfilen · Cue-Score-commit 09461ee"))
                AnalysisLink("https://api.cuescore.com/", language.text("Official CueScore API", "Offisielt CueScore-API"))
                AnalysisParagraph(
                    language,
                    "The collection manifest identifies the source commit and its SHA-256 checksum. Player-level rows link to the earliest public tournament and history page used. The validation file records the 15 independent tournament-API date checks. Analysis software: NumPy 2.5.5, pandas 3.1.2, SciPy 1.18.1, Matplotlib 3.11.2 and statsmodels 0.15.0.",
                    "Innsamlingsfilen identifiserer kildeversjonen og dens SHA-256-kontrollsum. Spillerradene lenker til den tidligste offentlige turneringen og historikksiden som ble brukt. Kontrollfilen dokumenterer de 15 uavhengige datokontrollene mot turnerings-API-et. Analyseverktøy: NumPy 2.5.5, pandas 3.1.2, SciPy 1.18.1, Matplotlib 3.11.2 og statsmodels 0.15.0.",
                )
            }
        }
    }
}

@Composable
private fun AnalysisSection(id: String, title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().gap(1.15.cssRem).padding(1.5.cssRem).borderRadius(20.px)
            .backgroundColor(Color.rgba(255, 255, 255, 0.045f))
            .border(1.px, LineStyle.Solid, Color.rgba(255, 255, 255, 0.12f))
            .styleModifier {
                property("box-sizing", "border-box")
                property("min-width", "0")
                property("scroll-margin-top", "88px")
            }.id(id)
    ) {
        H2(Modifier.margin(0.px).fontSize(1.65.cssRem).color(Colors.White).toAttrs()) { Text(title) }
        content()
    }
}

@Composable
private fun AnalysisSubheading(title: String) {
    H3(Modifier.margin(top = 0.65.cssRem, bottom = 0.px).fontSize(1.2.cssRem).color(Colors.White).toAttrs()) {
        Text(title)
    }
}

@Composable
private fun AnalysisParagraph(language: SiteLanguage, english: String, norwegian: String) {
    P(Modifier.margin(0.px).fontSize(1.cssRem).lineHeight(1.75).toAttrs()) {
        Text(language.text(english, norwegian))
    }
}

@Composable
private fun AnalysisStatistic(value: String, label: String, detail: String) {
    Column(
        Modifier.padding(1.2.cssRem).gap(0.65.cssRem).borderRadius(16.px)
            .backgroundColor(Color.rgba(99, 164, 255, 0.08f))
            .border(1.px, LineStyle.Solid, Color.rgba(99, 164, 255, 0.23f))
    ) {
        Span(Modifier.fontSize(2.cssRem).fontWeight(FontWeight.Bold).color(Colors.White).toAttrs()) { Text(value) }
        Span(Modifier.fontWeight(FontWeight.SemiBold).toAttrs()) { Text(label) }
        Span(Modifier.fontSize(0.9.cssRem).lineHeight(1.6).toAttrs()) { Text(detail) }
    }
}

@Composable
private fun AnalysisTable(label: String, headers: List<String>, rows: List<List<String>>) {
    Div(Modifier.fillMaxWidth().styleModifier {
        property("overflow-x", "auto")
        property("max-width", "100%")
        property("border-radius", "10px")
        property("border", "1px solid rgba(255,255,255,0.12)")
    }.toAttrs {
        attr("role", "region")
        attr("aria-label", label)
        attr("tabindex", "0")
    }) {
        Table(Modifier.fillMaxWidth().fontSize(0.95.cssRem).lineHeight(1.6).styleModifier {
            property("border-collapse", "collapse")
            property("font-variant-numeric", "tabular-nums")
        }.toAttrs { attr("aria-label", label) }) {
            Thead {
                Tr {
                    headers.forEachIndexed { index, heading ->
                        Th(Modifier.padding(0.85.cssRem).color(Colors.White)
                            .backgroundColor(Color.rgba(99, 164, 255, 0.1f)).styleModifier {
                                property("text-align", if (index == 0) "left" else "right")
                                property("white-space", "nowrap")
                            }.toAttrs { attr("scope", "col") }) { Text(heading) }
                    }
                }
            }
            Tbody {
                rows.forEach { values ->
                    Tr {
                        values.forEachIndexed { index, value ->
                            Td(Modifier.padding(0.85.cssRem).styleModifier {
                                property("text-align", if (index == 0) "left" else "right")
                                property("white-space", if (index == 0) "normal" else "nowrap")
                                property("min-width", if (index == 0) "180px" else "auto")
                                property("border-top", "1px solid rgba(255,255,255,0.1)")
                                property("vertical-align", "top")
                            }.toAttrs()) { Text(value) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalysisLink(href: String, label: String, downloadName: String? = null) {
    A(
        href = if (href.startsWith("/")) BasePath.prependTo(href) else href,
        attrs = Modifier.color(analysisAccent).lineHeight(1.6).styleModifier {
            property("text-underline-offset", "0.2em")
            property("overflow-wrap", "anywhere")
        }.toAttrs {
            if (downloadName != null) attr("download", downloadName)
        },
    ) { Text(label) }
}

@Composable
private fun AnalysisDownload(fileName: String, label: String) {
    AnalysisLink("$HISTORY_ANALYSIS_ASSETS/$fileName", label, downloadName = fileName)
}
