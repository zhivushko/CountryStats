# Country Stats (ЛР5)

Кроссплатформенное приложение-каталог стран с основной экономической и демографической статистикой на Kotlin Multiplatform (Compose Multiplatform + Navigation 3 + Ktor).

## Предметная область

Приложение загружает актуальные данные о странах из **World Bank API** (базовый год показателей — `2025` с автоматическим фоллбэком на последние доступные данные `mrnev=1`). Для каждой страны отображаются:

- название, ISO-код, столица, регион;
- население и ВВП (в общем списке отображаются страны, для которых доступны оба показателя);
- доля городского и сельского населения в процентах (столбчатая диаграмма на экране детализации, если данные присутствуют в API);
- список стран-соседей по региону.

Приложение запоминает настройки (тему и язык) до первого кадра, кэширует загруженные страницы и детали для работы без сети, позволяет сохранять страны в «Избранное», адаптируется под ширину окна и поддерживает экспорт избранного.

## Архитектура

Проект разделён на слои в соответствии с принципами Clean Architecture, UDF / MVI и Single Source of Truth (SSOT):

### `core/`
- `SuspendRunCatching` — обёртка над `suspend`-вызовами, перевыбрасывающая `CancellationException` для корректной работы Structured Concurrency.
- `ErrorClassification` (`isNetworkOrTimeoutError`) — разграничение сетевых/таймаут-ошибок (которые могут перекрываться кэшем) и ошибок сервера (`404`, `5xx`).

### `store/` (`expect / actual` на всех 5 таргетах)
- `KeyValueStore` и `createKeyValueStore()` — кроссплатформенное key-value хранилище:
  - `jvmMain`: `FileKeyValueStore` (`~/.countrystats/countrystats.properties`);
  - `androidMain`: `SharedPreferencesKeyValueStore` + `StatsApplication` / `AndroidStoreContext`;
  - `jsMain` и `wasmJsMain`: `LocalStorageKeyValueStore` (`window.localStorage`);
  - `iosMain`: `UserDefaultsKeyValueStore` (`NSUserDefaults`).

### `data/`
- `SettingsStore` — синхронное чтение и сохранение темы и языка до отрисовки первого кадра.
- `FavoritesStore` — хранение избранных стран целиком в локальном хранилище для полноценной работы без сети.
- `local/` — сериализуемая модель `CountryCacheModel` и мапперы `toCacheModel()` / `toDomain()`.
- `InMemoryCountryRepository` — реактивный кэш в памяти с персистентностью в `KeyValueStore` и безопасным разбором JSON.
- `network/` — `HttpClientFactory` (`expectSuccess = true`), `WorldBankApi` (включая батчевую загрузку индикаторов `fetchBatchIndicator` через `;`), `WorldBankIndicators` и DTO.
- `NetworkCountryRepositoryImpl` — постраничная загрузка с групповыми запросами индикаторов и поиск через API.

### `domain/`
- `model/` — доменные модели (`Country`, `LoadStatus`).
- `repository/` — интерфейсы `CountryRepository`, `CountryLocalRepository`, `CountryNotFound`, `filterByName`, `findNeighbours`.
- `LoadCountryUseCase` — управление номером текущей страницы и безопасный инкремент.
- `GetCountryInteractor` — координация кэша и сети, оффлайн-фоллбэк с флагом `isFromCache`, защита через `Mutex`.

### `export/` (`expect / actual`)
- `ExportResult` (`Downloaded`, `SavedToFile`, `Unsupported`, `Error`) и `exportFavoritesFile(fileName, content)`:
  - `jvmMain` — сохранение в папку `Downloads` (или домашнюю директорию);
  - `androidMain` — запись через `MediaStore.Downloads` (API 29+) или `Documents`;
  - `jsMain` / `wasmJsMain` — скачивание JSON-файла в браузере;
  - `iosMain` — запись в `NSDocumentDirectory`.

### `ui/`
- `screen/` — `CountryListScreen`, `CountryDetailScreen`, `FavoritesScreen`.
- `components/` — `CountryCard`, `CountryList`, `CountryDetailed`, `StatBlock`, `UrbGraphic`, `CachedDataBanner`, `FullScreenError`, `FullScreenLoading`, `LoadMoreFooter`.
- `list/` — `CountryListViewModel`, `CountryListState`, `CountryListIntent`.
- `detail/` — `CountryDetailedViewModel`, `CountryDetailedState`, `CountryDetailIntent`.
- `navigation/` — `AppNavDisplay` (адаптивная двухколоночная раскладка при ширине `>= 840.dp` и одноколоночная навигация при узком окне), `AppViewModel`, `Screen`.

## Команды запуска

```bash
# Desktop (JVM)
./gradlew :desktopApp:run

# Web (Wasm, фиксированный порт 8080 для сохранения localStorage)
./gradlew :webApp:wasmJsBrowserDevelopmentRun --args="--port 8080"

# Web (JS, фиксированный порт 8080 для сохранения localStorage)
./gradlew :webApp:jsBrowserDevelopmentRun --args="--port 8080"

# Android
./gradlew :androidApp:assembleDebug
```

## Скриншоты

- Главный экран и сохранённые настройки после перезапуска:
  ![Настройки и сохранённые данные](report_img/saved.png)
- Работа без сети (оффлайн-кэш и плашка «Показаны сохранённые данные»):
  ![Оффлайн-кэш](report_img/offline.png)
- Избранное и экспорт:
  ![Избранное и экспорт](report_img/download.png)
- Адаптивная раскладка (узкое окно):
  ![Адаптивная раскладка](report_img/narrow.png)
