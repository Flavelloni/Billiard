# CueScore history and calculated rating analysis

Analyzed as of **19 December 2026**. This is a fixed snapshot of our calculated, Fargo-inspired ratings, not official FargoRate ratings.

There is a moderate, statistically significant positive association between calculated rating and recorded CueScore history. The unadjusted linear relationship explains 10.38% of rating variation. It does not measure an individual player's improvement or establish causation.

## What the tenure measure means

Tenure is **time since the earliest recorded public tournament**, not verified account age. Exact registration dates were absent from the public participant API and inspected profile pages. Historical events can predate profile creation when imported later, so the first event is not a guaranteed lower bound on account age. This analysis cannot establish the correlation with exact registration age.

## Graph

![Calculated rating against years since first recorded CueScore tournament, with a linear fit, 95% confidence band and means by two-year history band.](rating_vs_cuescore_tenure.png)

Each dot represents a player. Blue dots have at least 100 recorded games in the rating dataset. The orange band is a 95% confidence interval for the fitted mean, not an individual prediction interval. The right panel shows two-year band means with 95% bootstrap confidence intervals.

[PNG](rating_vs_cuescore_tenure.png) · [SVG](rating_vs_cuescore_tenure.svg) · [PDF](rating_vs_cuescore_tenure.pdf)

## Question, data and coverage

We tested whether our calculated ratings from the combined Oslo BK/ostkanten dataset are associated with the length of a player's recorded CueScore history. Players were matched by CueScore player ID.

| Selection step | Players retained | Exclusions |
| --- | ---: | --- |
| All players in the source CSV | 1,156 | — |
| Players with a numeric rating | 1,034 | 122 unrated players |
| Public tournament histories retrieved | 1,032 | 2 profiles returned HTTP 410 Gone |
| Primary analysis after date checks | 1,028 | 4 inconsistent public histories |

Public tournament-history pagination was searched for the earliest event. Chronological ordering was checked across the pages used in the search, with a full history scan when that ordering failed. A history was excluded from the primary cohort if its first visible event was more than one day later than an event already known from the rating dataset. All four inconsistent histories remain in the all-available sensitivity check and player-level download.

The first recorded events in the primary cohort range from 18 December 2011 to 7 December 2026. There are 122 players with an earliest event before 2015, and the median rating-sample game count is 35. Fifteen sampled earliest dates were independently checked against the official tournament API using each event's timezone; all 15 matched.

## Main findings

- Pearson r = **0.3222**, 95% CI **[0.2663, 0.3759]**, two-sided p = **2.94e-26**.
- Spearman rho = **0.3245**, 95% paired-bootstrap CI **[0.2641, 0.3810]**, two-sided p = **1.25e-26**.
- Unadjusted linear association: **+7.12 rating points per additional year** of recorded history, HC3 95% CI **[+5.77, +8.47]**, regression p = **6.36e-24**.
- Linear R-squared = **10.38%**.

Both conventional correlation tests support a positive association at the 5% significance level. Recorded history remains a limited predictor of rating. The slope compares different players; it is not a forecast that an individual will improve by seven rating points per year.

## Sensitivity checks

| Cohort | n | Pearson r | Pearson p | Spearman rho | Spearman p | Slope/year |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Main cohort: histories passing date checks | 1,028 | 0.322 | 2.94e-26 | 0.324 | 1.25e-26 | +7.12 |
| All available public histories, including date inconsistencies | 1,032 | 0.317 | 1.46e-25 | 0.320 | 4.99e-26 | +6.97 |
| At least 50 recorded games | 440 | 0.369 | 1.17e-15 | 0.397 | 4.18e-18 | +9.10 |
| At least 100 recorded games | 315 | 0.365 | 2.45e-11 | 0.384 | 1.70e-12 | +8.36 |
| At least 200 recorded games | 218 | 0.423 | 7.26e-11 | 0.442 | 7.88e-12 | +9.21 |
| Active within last 365 days | 372 | 0.556 | 1.38e-31 | 0.560 | 4.53e-32 | +11.72 |
| First recorded tournament in 2015 or later | 906 | 0.206 | 3.72e-10 | 0.226 | 6.01e-12 | +4.60 |
| Norway flag only | 767 | 0.380 | 8.31e-28 | 0.375 | 4.42e-27 | +8.24 |

The association persists among players with more recorded games and after removing pre-2015 events. It is stronger among players active in the rating dataset within the last year. Activity and game counts refer to this selected dataset, not lifetime play or all CueScore activity. These are exploratory checks with p-values unadjusted for multiple comparisons.

## Adjusted associations

| Adjustment | n | Tenure coefficient, points/year | HC3 95% CI | p | Model R-squared |
| --- | ---: | ---: | --- | ---: | ---: |
| Rating-sample game count | 1,028 | +5.09 | [+3.94, +6.23] | 1.16e-17 | 38.14% |
| Game count, recency and Norway flag | 1,028 | +7.81 | [+6.51, +9.11] | 3.61e-30 | 45.02% |

The models use log(1 + recorded games). The second also includes years since the latest rating-dataset tournament and a Norway-flag indicator. These are descriptive adjustments. Game count can lie on the pathway between history and rating, so controlling for it does not identify a causal effect.

Additional diagnostic correlations are 0.1717 between history length and log(1 + game count), and 0.5744 between rating and log(1 + game count).

## Ratings by history length

| Years of history | n | Mean rating | Median rating | 95% bootstrap CI of mean |
| --- | ---: | ---: | ---: | --- |
| 0–2 | 105 | 419.24 | 402.37 | [406.92, 432.39] |
| 2–4 | 112 | 436.36 | 407.32 | [424.93, 448.37] |
| 4–6 | 140 | 444.80 | 416.74 | [433.46, 456.47] |
| 6–8 | 168 | 434.48 | 406.47 | [426.09, 443.58] |
| 8–10 | 239 | 441.65 | 410.36 | [432.89, 450.93] |
| 10–12 | 142 | 484.32 | 469.65 | [470.20, 499.17] |
| 12–14 | 116 | 527.80 | 538.42 | [509.53, 546.28] |
| 14–16 | 6 | 479.15 | 446.11 | [415.88, 550.37] |

Bands include the lower bound and exclude the upper bound. The oldest band has only six players and a wide confidence interval. The relationship is not a steady increase at every history length.

## Statistical methods

- Tenure: days from the earliest recorded tournament to 19 December 2026, divided by 365.2425.
- Each player receives equal weight.
- Two-sided tests; alpha = 0.05.
- Pearson confidence interval: Fisher transform.
- Spearman confidence interval: 5,000 paired percentile-bootstrap resamples.
- Regression: ordinary least squares with HC3 heteroskedasticity-robust standard errors.
- Graph band: 95% confidence interval for the fitted mean, not individual predictions.
- Two-year band mean intervals: 5,000 percentile-bootstrap resamples within each band.
- Random seed: 20261219.
- Secondary p-values: exploratory and unadjusted for multiple comparisons.

## Interpretation limits

- Registration dates were not provided in the public participant API or inspected player profile pages.
- Tournament start dates can precede profile creation if historical events were imported; the first event is not a guaranteed lower bound on registration age.
- This is a cross-sectional association between current calculated ratings and recorded event history, not a longitudinal improvement estimate or causal effect.
- The selected Oslo BK/ostkanten cohort is not representative of all CueScore players.
- Game count reflects this rating dataset, not a player's lifetime experience or total CueScore activity.
- Ratings share a match network, so standard player-level p-values and bootstrap intervals assume more independence than may hold exactly.
- Prior skill, selection, continued participation, country, activity and rating-estimation effects can contribute to the observed association.
- Four public histories begin after an already-known rating event; they were excluded from the primary cohort and retained as a sensitivity check.

## Sources, downloads and reproducibility

The ratings snapshot is pinned to [Cue-Score commit 09461ee99b6dae7b530f6900fbf144006f53b8fc](https://github.com/Flavelloni/Cue-Score/blob/09461ee99b6dae7b530f6900fbf144006f53b8fc/combined/player_fargo_ratings.csv). Tournament histories came from public CueScore player pages. Independent date checks used the [official CueScore API](https://api.cuescore.com/).

Source CSV SHA-256: `421515ff1bf531867717042ca7c00b281a6600dac32cfc3f286e32b4602007fa`.

- [Player-level data](player_tenure_analysis.csv): source URLs, observed tenure, date-quality flags and primary-analysis inclusion.
- [Correlation results](correlation_results.csv): main and subgroup estimates at full precision.
- [Two-year history bands](tenure_band_summary.csv): graph values and confidence intervals at full precision.
- [Analysis summary](analysis_summary.json): full statistical results, adjusted coefficients, diagnostics, methods and software versions.
- [Collection manifest](collection_manifest.json): source snapshot, coverage, checksum and unavailable profiles.
- [Independent date validation](source_validation.json): the 15 official tournament-API checks, including event timezones.

Software: NumPy 2.5.5, pandas 3.1.2, SciPy 1.18.1, Matplotlib 3.11.2 and statsmodels 0.15.0. The scratch collection and analysis scripts remain local; the published downloads contain the analyzed snapshot and results.
