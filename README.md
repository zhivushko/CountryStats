# Country Stats

Кроссплатформенное приложение-каталог стран с основной экономической и демографической статистикой на Kotlin Multiplatform (Compose Multiplatform + Navigation 3 + Ktor).

## Предметная область

Приложение загружает актуальные данные о странах из **World Bank API** (базовый год показателей — `2025` с автоматическим фоллбэком на последние доступные данные `mrv=1`). Для каждой страны отображаются:

- название, ISO-код, столица, регион;
- население и ВВП (в общем списке отображаются страны, для которых доступны оба показателя);
- доля городского и сельского населения в процентах (столбчатая диаграмма на экране детализации, если данные присутствуют в API);
- список стран-соседей по региону.

Список стран поддерживает настоящую постраничную пагинацию (`per_page = 15`), живой поиск через API с debounce и переход на экран детализации.

## Архитектура

Проект разделён на слои в соответствии с принципами Clean Architecture, UDF / MVI и Single Source of Truth (SSOT):

### `core/`
- `SuspendRunCatching` — обёртка над `suspend`-вызовами, перевыбрасывающая `CancellationException` для корректной работы Structured Concurrency.

### `data/`
- `network/`:
  - `HttpClientFactory` (`createHttpClient`) — настройка Ktor `HttpClient` с `ContentNegotiation`, `HttpTimeout` и `Logging` (`Logger.SIMPLE`, `LogLevel.INFO`).
  - `WorldBankApi` — сетевые запросы к World Bank API (`fetchCountriesPage`, `fetchCountry`, `fetchCountryIndicator`, `fetchIndicatorPage`), возвращающие `Result<T>`.
  - `WorldBankIndicators` — коды индикаторов (`SP.POP.TOTL`, `NY.GDP.MKTP.CD`, `SP.URB.TOTL.IN.ZS`, `SP.RUR.TOTL.ZS`) и целевой год (`2025`).
  - `dto/` — DTO-модели и мапперы (`CountryDto`, `IndicatorRowDto`).
- `NetworkCountryRepositoryImpl` — удалённый репозиторий: постраничная загрузка, фильтрация агрегатов, параллельная загрузка индикаторов и поиск через API.
- `InMemoryCountryRepository` — реактивный кэш в памяти (`MutableStateFlow<List<Country>>`), выступающий единым источником правды.

### `domain/`
- `model/` — доменные модели (`Country`, `LoadStatus`).
- `repository/` — интерфейсы `CountryRepository`, `CountryLocalRepository`, исключение `CountryNotFound` и функции фильтрации/поиска соседей (`filterByName`, `findNeighbours`).
- `LoadCountryUseCase` — управление номером текущей страницы и безопасный инкремент только при успешной загрузке.
- `GetCountryInteractor` — координация кэша и сети, защита от повторных вызовов пагинации через `Mutex`, поиск и догрузка деталей страны.

### `ui/`
- `screen/` — экраны `CountryListScreen` и `CountryDetailScreen`.
- `components/` — переиспользуемые UI-компоненты (`CountryCard`, `CountryList`, `CountryDetailed`, `StatBlock`, `UrbGraphic`, `Bar`, `FullScreenLoading`, `FullScreenError`, `LoadingMoreIndicator`, `LoadingMoreError` и др.).
- `list/` — MVI для списка (`CountryListViewModel`, `CountryListState`, `CountryListIntent`).
- `detail/` — MVI для детализации (`CountryDetailedViewModel`, `CountryDetailedState`, `CountryDetailIntent`).
- `model/` — UI-модели (`CountryCardUI`), маппинг ошибок (`ErrorMapper`) и локализация (`AppLanguage`, `AppLocaleKey`).
- `navigation/` — `AppNavDisplay`, `AppViewModel`, `Screen`.
- `AppScaffold`, `AppTheme`.

## Поток данных и навигация

- **Single Source of Truth:** `CountryListViewModel` объединяет реактивный поток из локального кэша (`GetCountryInteractor.countryList`), поисковый запрос (`query` / `appliedQuery` с debounce 400 мс) и статус загрузки (`LoadStatus`).
- **Навигация (Navigation 3):** в `NavDisplay` подключены декораторы `rememberSaveableStateHolderNavEntryDecorator()` и `rememberViewModelStoreNavEntryDecorator()`.
- **Изоляция ViewModel:**
  - `CountryListViewModel` привязан к записи `Screen.List`.
  - `CountryDetailedViewModel` создаётся внутри `entry<Screen.Detail>` с ключом `key = key.id`, автоматически запускает загрузку в `init` и очищается при уходе с экрана (вместе с отменой активных сетевых запросов в `viewModelScope`).

## Реализованная функциональность

1. **Список стран с реальной пагинацией.** `LazyColumn` со стабильными ключами `key = { it.id }` и автодогрузкой следующей страницы через `derivedStateOf` при приближении к концу списка (`lastVisibleIndex >= items.size - 3`). В футер встроены индикатор загрузки и кнопка повтора при ошибке.
2. **Поиск через API.** Поле `OutlinedTextField` сохраняет фокус во время сетевого поиска: индикатор загрузки отображается локально в области списка (`LinearProgressIndicator` / `CircularProgressIndicator`), а найденные страны кэшируются.
3. **Детальный экран.** Отображает характеристики страны, столбчатую диаграмму урбанизации (при наличии данных) и список соседей по региону. Клик по соседу открывает новый экран детализации в back stack.
4. **Локализация и тема.** Переключение RU/EN (`composeResources/values/strings.xml` и `values-en/strings.xml`) без хардкода строк в UI, а также переключение светлой и тёмной темы в верхней панели.

## Команды запуска

```bash
# Android
./gradlew :androidApp:assembleDebug

# Desktop (JVM)
./gradlew :desktopApp:run

# JS (browser)
./gradlew :webApp:jsBrowserDevelopmentRun

# Wasm (browser)
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```
