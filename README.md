# NewsApp (Jetpack Compose)

NewsApp is a modern Android application built with Jetpack Compose and Kotlin. It follows an **MVVM architecture** with unidirectional data flow patterns and leverages **Hilt** for dependency injection. The app integrates **Retrofit** for networking against NewsAPI.org, **Room** for local persistence (bookmarks), **Paging **3 for infinite scrolling, **DataStore** for onboarding state, and **Coil** for image loading. Navigation is powered b**y Navigation-Compose**, and **Accompanist** is used to control system UI colors. A splash screen is provided via the **AndroidX SplashScreen API**.

This project structure and implementation are inspired by clean, scalable Android patterns.


## About The App
With this app you can read and search news from NewsAPI.org:
- Browse a curated feed combined from multiple sources with infinite pagination.
- Search for news articles with real-time updates as you type.
- Open an article in the browser or share it with other apps.
- Save/remove bookmarks locally and revisit them anytime.
- Enjoy a smooth, modern UI built with Jetpack Compose.
- First-run onboarding explaining the app; the decision is stored locally.


## Key Features
- Jetpack Compose UI: Declarative UI with Material 3 theming and responsive layouts.
- Kotlin: Entirely written in Kotlin for clarity and conciseness.
- MVVM + Unidirectional Data Flow: ViewModels expose state as Flows/State; PagingData flows feed UI lists; user events drive state changes.
- Hilt DI: Streamlined dependency injection (Retrofit, Room, Repositories, UseCases, ViewModels).
- Retrofit + Gson: Simple, robust network stack.
- Paging 3: Infinite scrolling and efficient data loading for news feeds and search results.
- Room: Local database for bookmarks (Article entity) and fast UI updates via Flow.
- DataStore: Persist onboarding completion flag.
- Navigation-Compose: In‑app navigation across onboarding, home, search, details, and bookmarks.
- Coil: Efficient image loading and caching.
- Accompanist System UI Controller: Status/navigation bars color customization.
- AndroidX SplashScreen API: Smooth splash experience while computing the start destination.


## Tech Stack and Libraries
- Language: Kotlin (JVM target 17)
- UI: Jetpack Compose (Material 3, Compose BOM)
- Navigation: androidx.navigation:navigation-compose (2.6.0)
- DI: Hilt (com.google.dagger:hilt-android 2.48, hilt-navigation-compose 1.0.0)
- Networking: Retrofit (2.9.0), Gson converter (2.9.0)
- Images: Coil-Compose (2.4.0)
- Persistence: Room (2.6.1 runtime, kapt compiler; ktx in use)
- Paging: Paging 3 (runtime 3.1.1, compose 3.2.0-rc01)
- Datastore: androidx.datastore:datastore-preferences (1.0.0)
- UI Extras: Accompanist System UI Controller (0.31.4-beta)
- AndroidX: core-ktx, lifecycle-runtime-ktx, activity-compose
- Compose Compiler Extension: 1.5.14
- SDK: minSdk 24, target/compileSdk 34

All versions are defined in app/build.gradle.


## Endpoints and Data
- Base URL: https://newsapi.org/v2/
- Endpoints used:
  - GET everything
    - Query params: page (Int), sources (comma-separated), q (for search), apiKey
- Default sources (in code): bbc-news, abc-news, al-jazeera-english
- API key is required; see Getting Started for configuration.


## Architecture Overview
The app is organized into clear layers.

- Data Layer
  - Remote: Retrofit interface (NewsAPI) to call NewsAPI.org endpoints.
  - Local: Room database (NewsDatabase) with DAO (NewsDAO) to persist bookmarks (Article entity) and expose them as Flow.
  - Paging Sources: NewsPagingSource (feed), SearchNewsPagingSource (search), both returning Article items.
  - Repository: NewsRepositoryImpl orchestrates Paging and returns Flow<PagingData<Article>> for lists and search.

- Domain Layer
  - Models: Article (Room entity + Parcelable), Source.
  - Repository Interface: NewsRepository abstracts data operations for ViewModels.
  - Use Cases: Grouped in NewsUseCases (GetNews, SearchNews, UpsertArticle, SelectArticles, DeleteArticle, SelectArticle) and AppEntryUseCases (GetAppEntryUseCase, SaveAppEntryUseCase) for onboarding.

- Presentation Layer
  - ViewModels: HomeViewModel, SearchViewModel, DetailsViewModel, BookmarkViewModel, MainViewModel (splash/start destination), OnBoardingViewModel.
  - State & Events: SearchState/SearchEvent; DetailsEvent; BookmarkState; OnBoardingEvent.
  - UI: Composables for Home, Search, Details, Bookmarks, and OnBoarding; common components for article list cards, search bar, etc.
  - Navigation: Route sealed class defines app routes; NavGraph and NewsNavigator host and manage destinations and bottom navigation tabs.

Unidirectional data flow:
User action -> ViewModel.onEvent(...) -> Repository/UseCases -> Flows/PagingData -> Composables observe and render.


## Modules and Key Classes
- DI (Hilt)
  - AppModule: Provides Retrofit(NewsAPI with BASE_URL), Room database instance (NewsDatabase, NewsDAO, NewsTypeConverter), LocalUserManager(DataStore), and AppEntryUseCases & NewsUseCases bundles.

- Networking
  - NewsAPI: getNews(page, sources, apiKey), sarchNews(q, page, sources, apiKey).

- Database
  - NewsDatabase: Room database with Article entity; version 3; type converters registered.
  - NewsDAO: upsert(article), delete(article), getArticles(): Flow<List<Article>>, getArticle(url): Article?
  - NewsTypeConverter: Converts Source to/from String for Room persistence.

- Domain
  - Article: Room @Entity + Parcelable, primary key url.
  - Source: Simple domain model for article source.
  - NewsRepository: Interface exposing getNews and searchNews as Flow<PagingData<Article>>.

- Repository Implementation
  - NewsRepositoryImpl: Uses Pager(PagingConfig(pageSize=10)) and provides NewsPagingSource/SearchNewsPagingSource.

- Use Cases
  - GetNews, SearchNews, UpsertArticle, SelectArticles, DeleteArticle, SelectArticle (bookmarks), plus AppEntry use cases for onboarding state.

- Presentation
  - MainActivity: Sets up theme, system bars via Accompanist, splash condition, and NavGraph with computed start destination.
  - NavGraph: Start flows for onboarding (AppStartNavigation -> OnBoardingScreen) and main app (NewsNavigation -> NewsNavigator).
  - NewsNavigator: Bottom navigation with three tabs (Home, Search, Bookmarks) and a Details destination; hides bottom bar on Details.
  - HomeScreen: Displays logo, search bar shortcut, a marquee of top article titles, and a paged ArticlesList; navigates to Details.
  - SearchScreen: Editable SearchBar; updates and triggers search; paged ArticlesList; navigates to Details.
  - DetailsScreen: Large image, title, content; actions to open in browser, share, and bookmark/unbookmark via DetailsTopBar.
  - BookmarksScreen: Displays locally saved Article list via Flow; navigates to Details.
  - OnBoardingScreen: Three-page onboarding with indicators; Get Started saves the flag via DataStore.


## Project Structure (high level)
- app/src/main/java/com/loc/newsapp/
  - NewsApplication.kt (HiltAndroidApp)
  - MainActivity.kt (AndroidEntryPoint, Compose NavHost)
  - MainViewModel.kt (splash + start destination via DataStore)
  - data/
    - local/ (NewsDatabase, NewsDAO, NewsTypeConverter)
    - remote/dto/ (NewsAPI, NewsPagingSource, SearchNewsPagingSource, NewsResponse DTOs)
    - repository/ (NewsRepositoryImpl)
  - di/ (AppModule)
  - domain/
    - model/ (Article, Source)
    - repository/ (NewsRepository)
    - usecases/ (AppEntry, news use cases)
  - presentation/
    - home/ (HomeScreen, HomeViewModel)
    - search/ (SearchScreen, SearchViewModel, SearchState, SearchEvent)
    - details/ (DetailsScreen, DetailsViewModel, DetailsEvent, components/DetailsTopBar)
    - bookmark/ (BookmarksScreen, BookmarkViewModel, BookmarkState)
    - onboarding/ (OnBoardingScreen, OnBoardingViewModel, OnBoardingEvent, Page, components)
    - navgraph/ (NavGraph, Route)
    - common/ (ArticleCard, ArticlesList, SearchBar, etc.)
  - ui/theme/ (Material 3 theme, colors, typography)
  - util/ (constants: BASE_URL, API_KEY, DataStore keys)


## Getting Started
1) Prerequisites
- Android Studio Giraffe/Koala+ with Gradle support
- Android SDK 34, minSdk 24
- A NewsAPI.org API key (https://newsapi.org/)

2) Clone
- git clone <your-repo-url>
- Open the project in Android Studio and let Gradle sync.

3) Configure API key
- For simplicity, this project currently uses a constant in app/src/main/java/com/loc/newsapp/util/constants.kt:
  - const val API_KEY = "<your-api-key>"
- Replace the placeholder/value with your own NewsAPI key.
- Note: For production apps, prefer secure configuration (e.g., BuildConfig fields, local.properties, or runtime secure storage), not checked into VCS.

4) Build and Run
- Select a device/emulator and run.


## How It Works (Data Flow)
- On app start, MainViewModel observes DataStore to pick the start destination: OnBoarding or the main News flow.
- HomeViewModel loads a paged news feed using NewsUseCases.getNews(sources) -> Repository -> Pager -> NewsPagingSource -> Retrofit(NewsAPI).
- SearchViewModel emits PagingData for queries via SearchNewsPagingSource.
- DetailsViewModel handles bookmark toggle: upsert if not saved, delete if already saved.
- BookmarkViewModel exposes Flow<List<Article>> from Room via DAO for display in BookmarksScreen.
- Compose screens observe State/PagingData and render lists and details; bottom navigation is managed by NewsNavigator; clicking an article navigates to Details.


## Testing
- The project includes basic Android/unit test skeletons (ExampleUnitTest, ExampleInstrumentedTest). You can extend with:
  - ViewModel tests using coroutine TestDispatcher and Turbine for Flows/Paging.
  - Repository tests with a fake NewsAPI and Room in‑memory DB for DAO interactions.


## Notes & Limitations
- API key is stored in util/constants.kt for simplicity; move it to secure config for real apps.
- NewsAPI.org free tier is rate-limited; heavy usage may hit limits.
- The default feed aggregates specific sources (bbc-news, abc-news, al-jazeera-english); adjust as needed.
- Deduplication is currently by article title; consider stronger identifiers if duplicates appear.
- Offline reading is limited to saved bookmarks; live feed/search require network.


## Acknowledgments
- NewsAPI.org for the public API.
- Android Open Source community for libraries and guidance.

# Images from the App


<img width="1080" height="2400" alt="Screenshot_20260713_210702" src="https://github.com/user-attachments/assets/fffb1137-f53e-4ec8-a314-92bc1744aa68" />
<img width="1080" height="2400" alt="Screenshot_20260713_185917" src="https://github.com/user-attachments/assets/8ef2cbda-61ba-4ca2-8fdf-a50b99d5af92" />
<img width="1080" height="2400" alt="Screenshot_20260713_185657" src="https://github.com/user-attachments/assets/d5300c93-af64-43a6-b6af-e2df40ac6c11" />

