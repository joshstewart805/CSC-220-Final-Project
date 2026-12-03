# PixelMetrics, Interactive Video Game Sales & Ratings Analyzer

## Overview & Purpose
**PixelMetrics** is a modular Java 17 desktop application developed for **CSC 220**. It ingests historical video game sales and review scores, computes parameterized statistical and ranking analyses across five research questions, renders interactive JFreeChart visualizations inside a Java Swing interface, and exports computed analysis results to CSV.

## Dataset Source & Attribution
* **Dataset:** *Video Game Sales with Ratings* (`Video_Game_Sales_as_of_Jan_2017.csv`)
* **Source:** Publicly available Kaggle dataset combining VGChartz global/regional sales records with Metacritic critic and user review scores (~16,719 records across 16 attributes including game title, platform, release year, genre, publisher, regional/global sales in millions, critic/user scores and counts, developer, and ESRB rating).
* **Usage Conditions:** Used strictly for educational analysis and visualization; contains no personally identifiable or restricted information.

## Research Questions & Analytical Approaches
1. **RQ1 - Global Sales by Genre (Filtered Aggregation & Ranking):**
   * **Parameters:** Platform (`All` or specific console/PC) and Release Year Range (`Min Year` - `Max Year`).
   * **Method:** Filters matching records, sums global sales per genre, sorts descending, and calculates percentage market share.
2. **RQ2 - Regional Market Share (Category Comparison & Percentage Distribution):**
   * **Parameters:** Genre (`All` or specific genre) and Platform (`All` or specific platform).
   * **Method:** Aggregates unit sales across North America, Europe, Japan, and Other regions and displays proportional market share via a pie chart and summary table.
3. **RQ3 - Top-$k$ Publishers by Global Sales (Top-$k$ Ranking with Tie Handling):**
   * **Parameters:** User-selected $k$ (`1-50`) and Minimum Games Released (`1-200`).
   * **Method:** Groups titles by valid publisher, filters out publishers below the minimum release threshold, computes total global sales and mean critic score, sorts descending, and includes any publisher tied in total sales at the $k$-th cutoff.
4. **RQ4 - Review Scores vs. Global Sales (Linear Correlation Analysis):**
   * **Parameters:** Score Type (`Critic Score 0-100` vs. `User Score 0-10`) and Genre (`All` or specific genre).
   * **Method:** Filters records containing both positive sales and valid review scores, computes the Pearson correlation coefficient ($r$), and plots the bivariate distribution on a scatter plot.
5. **RQ5 - ESRB Rating Commercial Performance (Group Mean Comparison):**
   * **Parameters:** Platform (`All` or specific platform) and Minimum Games per Rating (`1-200`).
   * **Method:** Groups games by ESRB rating, calculates mean global sales per title and mean critic score, and compares commercial performance across rating tiers.

## Prerequisites & Setup
* **Java Development Kit (JDK):** Java 17 or higher
* **Build Tool:** Apache Maven 3.8+
* **Dependencies** (configured in `pom.xml`):
  * `org.jfree:jfreechart:1.5.4`
  * `org.junit.jupiter:junit-jupiter:5.10.2`
  
  pixelmetrics/
├── pom.xml                                                 # Maven dependencies (JFreeChart 1.5.4, JUnit 5)
├── README.md                                               # Project setup, build/run instructions, and documentation
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── pixelmetrics/
    │   │           ├── Main.java                           # Application entry point
    │   │           ├── analysis/
    │   │           │   ├── SalesAndRatingsAnalyzer.java    # Core analytics and filtering engine
    │   │           │   └── StatsHelper.java                # Mean and correlation math utilities
    │   │           ├── io/
    │   │           │   ├── CsvDatasetLoader.java           # Parses raw CSV into game objects
    │   │           │   └── CsvExporter.java                # Exports computed results to CSV
    │   │           ├── model/
    │   │           │   ├── AnalysisReport.java             # Container for all five RQ results
    │   │           │   ├── DatasetSummary.java             # Holds dataset metadata and row counts
    │   │           │   └── GameRecord.java                 # Data model for one video game
    │   │           └── ui/
    │   │               ├── ChartBuilder.java               # Creates styled JFreeChart visualizations
    │   │               └── MainWindow.java                 # Interactive Swing GUI dashboard
    │   └── resources/
    │       └── data/
    │           └── Video_Game_Sales_as_of_Jan_2017.csv     # Raw video game sales & ratings dataset
    └── test/
        └── java/
            └── com/
                └── pixelmetrics/
                    └── analysis/
                        └── SalesAndRatingsAnalyzerTest.java # JUnit 5 tests for analytics logic

## Build, Run, and Test Instructions
From the project root directory (where `pom.xml` is located):

1. **Compile & Run Unit Tests (JUnit 5):**
   ```bash
   mvn test
   ```
   *Summary of Test Results:* `SalesAndRatingsAnalyzerTest` executes 6 JUnit 5 test scenarios covering normal calculations and edge cases (empty datasets, missing/`null` scores, `"Unknown"` publishers, and boundary filtering) across multiple analytical methods.

2. **Build & Run the Desktop Application:**
   ```bash
   mvn compile exec:java -Dexec.mainClass="com.pixelmetrics.Main"
   ```
   *(Alternatively, import the folder as an existing Maven project in Eclipse or IntelliJ IDEA and run `com.pixelmetrics.Main` directly.)*

## Architecture & UML Class Diagram
The project follows single-responsibility and separation-of-concerns principles across five packages:
* `com.pixelmetrics` - Application entry point (`Main`).
* `com.pixelmetrics.model` - Immutable domain models (`GameRecord`, `DatasetSummary`, `AnalysisReport`).
* `com.pixelmetrics.io` - CSV dataset ingestion (`CsvDatasetLoader`) and computed results export (`CsvExporter`).
* `com.pixelmetrics.analysis` - Parameterized analytical engine (`SalesAndRatingsAnalyzer`) and reusable statistics utilities (`StatsHelper`).
* `com.pixelmetrics.ui` - Interactive Swing dashboard (`MainWindow`) and JFreeChart factory (`ChartBuilder`).

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class GameRecord {
        -String name
        -String platform
        -Integer yearOfRelease
        -String genre
        -String publisher
        -double naSales
        -double euSales
        -double jpSales
        -double otherSales
        -double globalSales
        -Double criticScore
        -Integer criticCount
        -Double userScore
        -Integer userCount
        -String developer
        -String rating
        +hasCriticScore() boolean
        +hasUserScore() boolean
    }

    class DatasetSummary {
        -int totalRowsRead
        -int validRecordsLoaded
        -int skippedRows
        -int duplicateRows
        -Integer minYear
        -Integer maxYear
        +toString() String
    }

    class AnalysisReport {
        -Map~String, Double~ globalSalesByGenre
        -Map~String, Double~ regionalSalesBreakdown
        -List~PublisherPerformance~ topPublishers
        -double criticSalesCorrelation
        -double userSalesCorrelation
        -List~EsrbPerformance~ esrbBreakdown
    }

    class CsvDatasetLoader {
        +loadFromResource(String path) LoadResult
    }

    class CsvExporter {
        +exportToCsv(File dest, List~String~ headers, List~List~String~~ rows) void
    }

    class StatsHelper {
        +mean(List~Double~ values)$ double
        +pearsonCorrelation(List~Double~ xs, List~Double~ ys)$ double
    }

    class SalesAndRatingsAnalyzer {
        +generateFullReport(List~GameRecord~, int, int) AnalysisReport
        +computeGlobalSalesByGenre(List~GameRecord~) Map~String, Double~
        +computeRegionalSalesBreakdown(List~GameRecord~) Map~String, Double~
        +computeTopPublishersWithTies(List~GameRecord~, int, int) List~PublisherPerformance~
        +computeCriticScoreSalesCorrelation(List~GameRecord~) double
        +computeUserScoreSalesCorrelation(List~GameRecord~) double
        +computeEsrbPerformance(List~GameRecord~) List~EsrbPerformance~
        +filterRecords(List~GameRecord~, String, String, Integer, Integer) List~GameRecord~
        +buildDatasetOverviewReport(DatasetSummary, List~GameRecord~) String
    }

    class ChartBuilder {
        +createGenreSalesChart(AnalysisReport)$ JFreeChart
        +createRegionalSalesChart(AnalysisReport)$ JFreeChart
        +createTopPublishersChart(AnalysisReport)$ JFreeChart
        +createScoreVsSalesScatterChart(List~GameRecord~, double, boolean, String)$ JFreeChart
        +createEsrbPerformanceChart(AnalysisReport)$ JFreeChart
    }

    class MainWindow {
        -DatasetSummary summary
        -List~GameRecord~ allRecords
        -SalesAndRatingsAnalyzer analyzer
        -CsvExporter csvExporter
        -runSelectedAnalysis() void
        -showDatasetOverviewDialog() void
        -exportCurrentResults() void
    }

    Main --> CsvDatasetLoader : loads data
    Main --> SalesAndRatingsAnalyzer : runs initial analysis
    Main --> MainWindow : launches GUI
    CsvDatasetLoader ..> GameRecord : creates
    CsvDatasetLoader ..> DatasetSummary : creates
    SalesAndRatingsAnalyzer --> StatsHelper : uses math
    SalesAndRatingsAnalyzer ..> GameRecord : analyzes
    SalesAndRatingsAnalyzer ..> AnalysisReport : produces
    MainWindow --> SalesAndRatingsAnalyzer : queries
    MainWindow --> CsvExporter : exports CSV
    MainWindow --> ChartBuilder : requests charts
    ChartBuilder ..> AnalysisReport : reads
    ChartBuilder ..> GameRecord : reads
```

## Team Contributions
* **Josh Stewart, Lucci Montes:** Dataset selection and research question formulation, CSV ingestion and data cleaning (`CsvDatasetLoader`, `GameRecord`, `DatasetSummary`), core analytical engine and statistical helpers (`SalesAndRatingsAnalyzer`, `StatsHelper`), interactive Swing dashboard and JFreeChart visualizations (`MainWindow`, `ChartBuilder`), CSV export (`CsvExporter`), JUnit 5 unit testing, and project documentation. 
We managed to do everything together rather than splitting it up
 
## Known Limitations
* **Missing Review Scores:** Roughly half of older or casual titles in the dataset lack Metacritic critic or user scores (`N/A` / `tbd`); correlation calculations automatically exclude records missing the selected score metric rather than imputing zero values.
* **Historical Cutoff:** Sales figures reflect cumulative totals recorded up to January 2017 and do not capture post-2016 releases or digital-only storefronts.

## External Resources & AI Acknowledgment
* **Documentation & Libraries:** Official JFreeChart 1.5.4 API documentation, Oracle Java 17 Swing tutorials, and the JUnit 5 User Guide.
* **AI Tools:** AI assistance (Claude / Gemini) was used during development to help structure Swing/JFreeChart UI boilerplate, CSV field-escaping logic, and JUnit 5 test templates. All research questions, software architecture, analytical logic, and final code verification were independently reviewed, tested, and validated by the author.
