# خطة تنفيذ تطبيق «الإمام المهدي» لأندرويد

> **للمنفّذ:** REQUIRED SUB-SKILL: استخدم superpowers:subagent-driven-development (موصى به) أو superpowers:executing-plans لتنفيذ الخطة مهمةً بمهمة. الخطوات بصيغة `- [ ]`.

**الهدف:** تطبيق أندرويد (Kotlin + Compose) يتصفح أقسام منتدى nasser-alyamani.org العربية والإنجليزية ومواضيعه، مع مفضلة وتخزين مؤقت، ويرجع إلى WebView عند فشل التحليل.

**المعمارية:** وحدتان: `:parser` (Kotlin/JVM خالصة: نماذج + محللات Jsoup + بناء الروابط، تُختبر بلا Android) و`:app` (Compose + MVVM + Hilt + OkHttp + Room + DataStore). كل ما يمكن اختباره بلا SDK يوضع في `:parser`.

**التقنيات:** Kotlin، Jetpack Compose (Material 3)، Hilt، OkHttp، Jsoup، Room، DataStore، JUnit4 + `kotlin.test`.

**المواصفة:** `docs/superpowers/specs/2026-11-27-almahdi-app-design.md`

## قيود عامة
- معرّف الحزمة `org.alyamani.almahdi`، `minSdk = 26`.
- النسخة الأولى للقراءة فقط: لا تسجيل دخول ولا كتابة.
- اللغات: العربية والإنجليزية فقط. جذور الإنجليزية: `f=24, 149, 186, 191`. جذور اللغات المستبعدة (من فحص الصفحة الرئيسية): `54, 67, 26, 57, 25, 63, 64, 90, 98, 184, 185, 100, 135, 139, 141, 138, 142, 151, 150, 154, 170, 171`. الباقي عربي. الأقسام الفرعية ترث لغة جذرها.
- واجهة RTL كاملة، وتبديل لغة الواجهة عربي/إنجليزي.
- الموقع بلا API؛ كل الجلب عبر HTML. يُحذف وسيط `s=` (معرّف الجلسة) من كل رابط قبل استعماله أو تخزينه.
- فشل أي محلل يعطي `ParseResult.Failure` ولا يرمي استثناءً؛ والواجهة تعرض WebView للرابط نفسه.
- نهاية كل رسالة commit بالسطرين:
  `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`
  `Claude-Session: https://claude.ai/code/session_01RfYjjskNbtK1jwL8RiJ6cF`
- بيئة هذه الجلسة بلا Android SDK (`ANDROID_HOME` فارغ): `:app` لا يُبنى هنا؛ يُتحقق من `:parser` بالاختبارات، ومن `:app` بـ `gradle :app:assembleDebug` على جهاز فيه SDK. لا تدّعِ نجاح بناء `:app` دون تشغيله.

## تركيز المراجعة (حالات لا تغطيها المواصفة)
1. صفحة موضوع بلا `li.postbit` (محذوف/صلاحيات/صفحة خطأ): يجب `Failure` ثم WebView، لا قائمة فارغة صامتة.
2. روابط بـ `&s=<session>` أو بلا `s`: يجب أن تنتج المفتاح نفسه في الكاش والمفضلة.
3. صفحة القسم فيها ترقيم للمواضيع المثبتة (`stickypage`) منفصل عن الترقيم العادي (`page`): التالي يتبع ما في الرابط ولا يُفترض `page`.
4. محتوى منشور فيه `<script>` أو `<iframe>` أو صور بمسارات نسبية: يُنظَّف قبل العرض، وتُحوَّل الروابط النسبية إلى مطلقة.
5. انقطاع الإنترنت: تُعرض النسخة المخزنة إن وُجدت، وإلا رسالة واضحة، لا انهيار.

---

### المهمة 1: هيكل المشروع و`:parser`

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`
- Create: `parser/build.gradle.kts`, `parser/src/test/resources/forumdisplay_f24.html`, `parser/src/test/resources/showthread_p422668.html` (نسخ من `docs/superpowers/fixtures/`)
- Create: `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/org/alyamani/almahdi/AlmahdiApp.kt`, `MainActivity.kt`
- Create: `.gitignore`

**Interfaces:**
- Produces: وحدتا Gradle `:parser` و`:app`؛ `AlmahdiApp` بتعليق `@HiltAndroidApp`؛ `MainActivity` يعرض شاشة Compose فارغة بسمة Material 3 واتجاه RTL.

- [ ] **الخطوة 1:** تحقق من إصدارات حالية لـ AGP وKotlin وCompose BOM وHilt وRoom وOkHttp وJsoup من مصادرها الرسمية (Firecrawl/وثائق)، وضعها في `libs.versions.toml`. لا تعتمد رقماً من الذاكرة.
- [ ] **الخطوة 2:** أنشئ المشروع وفق `android-app-builder` (MVVM + Hilt). `:parser` وحدة `kotlin("jvm")` تعتمد Jsoup فقط.
- [ ] **الخطوة 3:** اختبار دخاني `parser/src/test/kotlin/org/alyamani/almahdi/parser/SmokeTest.kt`: `fixturesAreReadable()` يقرأ الملفين من الـ resources ويتأكد أن كلاً منهما يحوي `"<html"`.
- [ ] **الخطوة 4:** شغّل `gradle :parser:test` ← PASS. (إن تعذّر تنزيل الإضافات عبر الوكيل، أبلغ المستخدم ولا تتجاوز الأمر.)
- [ ] **الخطوة 5:** commit: `chore: scaffold project with :parser and :app`.

---

### المهمة 2: النماذج وبناء الروابط

**Files:**
- Create: `parser/src/main/kotlin/org/alyamani/almahdi/parser/Models.kt`, `SiteUrls.kt`
- Test: `parser/src/test/kotlin/org/alyamani/almahdi/parser/SiteUrlsTest.kt`

**Interfaces:**
- Produces (في `Models.kt`):
  - `data class ForumNode(val id: Int, val title: String, val threadCount: Int?, val postCount: Int?)`
  - `data class ThreadSummary(val id: Int, val title: String, val author: String?, val postTime: String?, val replies: Int?, val views: Int?, val sticky: Boolean, val locked: Boolean)`
  - `data class Post(val id: Int, val number: Int, val date: String, val contentHtml: String)`
  - `data class Page<T>(val items: List<T>, val nextUrl: String?)`
  - `sealed interface ParseResult<out T> { data class Success<T>(val value: T) : ParseResult<T>; data class Failure(val reason: String) : ParseResult<Nothing> }`
- Produces (في `SiteUrls.kt`): `object SiteUrls { const val BASE = "https://nasser-alyamani.org"; fun forum(id: Int): String; fun thread(id: Int): String; fun normalize(url: String): String; fun forumIdOf(url: String): Int?; fun threadIdOf(url: String): Int? }`

- [ ] **الخطوة 1:** اكتب اختبارات `SiteUrlsTest`:
  - `normalizeDropsSessionParam`: `normalize("https://nasser-alyamani.org/forumdisplay.php?f=24&s=979d0e23c1d13c4743b4b4f2bdf703cd&stickypage=2") == "https://nasser-alyamani.org/forumdisplay.php?f=24&stickypage=2"`
  - `normalizeKeepsUrlWithoutSession`: رابط بلا `s` يبقى كما هو.
  - `normalizeMakesRelativeAbsolute`: `normalize("showthread.php?t=5") == "https://nasser-alyamani.org/showthread.php?t=5"`
  - `idsAreExtracted`: `forumIdOf("…forumdisplay.php?f=24&s=x") == 24`، `threadIdOf("…showthread.php?t=46926&s=x&goto=newpost") == 46926`، وكلاهما `null` لرابط لا يحوي المعرّف.
- [ ] **الخطوة 2:** شغّل الاختبارات ← FAIL.
- [ ] **الخطوة 3:** نفّذ الدوال أعلاه (إزالة `s` بمعالجة سلسلة الاستعلام لا regex هشّ).
- [ ] **الخطوة 4:** شغّل الاختبارات ← PASS. commit: `feat(parser): models and URL normalization`.

---

### المهمة 3: محلل الأقسام وتصنيف اللغة

**Files:**
- Create: `parser/src/main/kotlin/org/alyamani/almahdi/parser/ForumListParser.kt`, `Language.kt`
- Test: `ForumListParserTest.kt`, `LanguageTest.kt`

**Interfaces:**
- Consumes: `ForumNode`, `ParseResult`, `SiteUrls.normalize/forumIdOf`.
- Produces: `object ForumListParser { fun parse(html: String): ParseResult<List<ForumNode>> }` (يقرأ `li.forumbit_post` ثم `h2.forumtitle a` والإحصاءات `ul.forumstats_2 li`)؛ `enum class SiteLanguage { AR, EN }`؛ `object LanguageCatalog { val englishRoots: Set<Int>; val excludedRoots: Set<Int>; fun languageOf(rootForumId: Int): SiteLanguage? }` (`null` = مستبعد).

- [ ] **الخطوة 1:** اختبارات:
  - `ForumListParserTest.parsesSubforumsOfEnglishSection`: على `forumdisplay_f24.html` الناتج `Success` ويحوي `ForumNode(155, "Other Translations", 7, 9)`، وحجم القائمة 2.
  - `ForumListParserTest.returnsFailureOnUnrelatedHtml`: `parse("<html><body>x</body></html>")` ← `Failure`.
  - `LanguageTest`: `languageOf(24) == EN`، `languageOf(149) == EN`، `languageOf(54) == null` (فارسي)، `languageOf(33) == AR`.
- [ ] **الخطوة 2:** FAIL. **الخطوة 3:** نفّذ. **الخطوة 4:** PASS. commit: `feat(parser): forum list parser and language catalog`.

---

### المهمة 4: محلل قائمة المواضيع

**Files:**
- Create: `parser/src/main/kotlin/org/alyamani/almahdi/parser/ThreadListParser.kt`
- Test: `ThreadListParserTest.kt`

**Interfaces:**
- Consumes: `ThreadSummary`, `Page`, `ParseResult`, `SiteUrls`.
- Produces: `object ThreadListParser { fun parse(html: String): ParseResult<Page<ThreadSummary>> }`. العنوان من `h3.threadtitle a`، المعرّف من `id="thread_<n>"`، المؤلف من `a.username`، الوقت من `.post_time`، مثبّت إن وُجد `div.sticky` داخل العنصر، مقفل إن حمل `li` الصنف `lock`، والأعداد من `ul.threadstats li` («تعليقات: ٪»، «المشاهدات: ٪»). `nextUrl` = رابط الصفحة التالية بعد `span.selected` داخل `div.pagination` (مُطبَّع).

- [ ] **الخطوة 1:** اختبارات على `forumdisplay_f24.html`:
  - `parsesFortyThreads`: `items.size == 40`.
  - `parsesFirstThreadFields`: العنصر ذو المعرّف 25652 له `author == "راضيه بالنعيم الاعظم"`، `postTime` يحوي `"02-02-2016"`، `locked == true`، `sticky == true`، و`title.isNotBlank()`.
  - `nextUrlFollowsStickyPagination`: `nextUrl` يحوي `"stickypage=2"` ولا يحوي `"s="` كوسيط.
  - `failsWhenNoThreads`: HTML بلا `li.threadbit` ← `Failure`.
- [ ] **الخطوة 2:** FAIL. **الخطوة 3:** نفّذ. **الخطوة 4:** PASS. commit: `feat(parser): thread list parser`.

---

### المهمة 5: محلل الموضوع (المنشورات)

**Files:**
- Create: `parser/src/main/kotlin/org/alyamani/almahdi/parser/ThreadParser.kt`, `HtmlSanitizer.kt`, fixture جديد `parser/src/test/resources/showthread_multipage.html`
- Test: `ThreadParserTest.kt`, `HtmlSanitizerTest.kt`

**Interfaces:**
- Consumes: `Post`, `Page`, `ParseResult`, `SiteUrls`.
- Produces: `object ThreadParser { fun parse(html: String): ParseResult<Page<Post>> }` (المنشور من `li.postbit`، رقمه من `a.postcounter`، تاريخه من `span.date`، محتواه من `div.pz-post-content`)؛ `object HtmlSanitizer { fun clean(html: String, baseUrl: String = SiteUrls.BASE): String }` يحذف `script` و`iframe` و`on*` ويحوّل `src`/`href` النسبية إلى مطلقة.

- [ ] **الخطوة 1:** نزّل بـ Firecrawl (`rawHtml`) صفحة موضوع متعدد الصفحات (مثلاً `showthread.php?t=53529`) واحفظها `showthread_multipage.html`. تحقق فعلياً من وسم الترقيم فيها قبل كتابة اختبار `nextUrl`؛ إن اختلف عن `div.pagination` عدّل المحلل ووثّق الفرق. **لا تخمّن بنية الترقيم.**
- [ ] **الخطوة 2:** اختبارات:
  - `parsesSinglePost`: على `showthread_p422668.html`: منشور واحد `id == 422668`، `number == 1`، `date == "26-07-2023 - 07:46 AM"`، `contentHtml` يحوي `"الإمام المهديّ ناصر محمد اليمانيّ"`، و`nextUrl == null`.
  - `multipageHasNextUrl`: على `showthread_multipage.html`: `nextUrl != null` ويحوي `"page=2"`.
  - `failsWithoutPostbit`: HTML بلا `li.postbit` ← `Failure`.
  - `sanitizerRemovesScriptAndIframe`: `clean("<p>a</p><script>x()</script><iframe src='y'></iframe>")` لا يحوي `script` ولا `iframe`.
  - `sanitizerAbsolutizesRelativeImages`: `clean("<img src='images/a.png'>")` يحوي `"https://nasser-alyamani.org/images/a.png"`.
- [ ] **الخطوة 3:** FAIL. **الخطوة 4:** نفّذ. **الخطوة 5:** PASS. commit: `feat(parser): thread parser and html sanitizer`.

---

### المهمة 6: طبقة الشبكة والمستودع

**Files:**
- Create: `app/src/main/java/org/alyamani/almahdi/data/SiteClient.kt`, `data/ForumRepository.kt`, `di/NetworkModule.kt`
- Test: `app/src/test/java/org/alyamani/almahdi/data/ForumRepositoryTest.kt` (MockWebServer + fakes)

**Interfaces:**
- Consumes: المحللات وـ`ParseResult`.
- Produces: `class SiteClient @Inject constructor(client: OkHttpClient) { suspend fun fetch(url: String): Result<String> }` (يمرّر الرابط عبر `SiteUrls.normalize`، حدّ أدنى بين الطلبات 500ms، `User-Agent` صريح باسم التطبيق)؛ `sealed interface Loaded<out T> { Fresh(value), Cached(value), NeedsWebView(url), Offline }` ؛ `class ForumRepository { suspend fun sections(lang: SiteLanguage): Loaded<List<ForumNode>>; suspend fun threads(url: String): Loaded<Page<ThreadSummary>>; suspend fun thread(url: String): Loaded<Page<Post>> }`.

- [ ] **الخطوة 1:** اختبارات: `parseFailureYieldsNeedsWebView` (HTML بلا بنية متوقعة ← `NeedsWebView(url)`)، `networkErrorWithCacheYieldsCached`، `networkErrorWithoutCacheYieldsOffline`، `urlsWithDifferentSessionShareOneCacheKey`.
- [ ] **الخطوة 2:** FAIL. **الخطوة 3:** نفّذ المستودع؛ الكاش عبر واجهة `PageCache` (تنفّذها Room في المهمة 7؛ استخدم تنفيذاً في الذاكرة في الاختبار). **الخطوة 4:** PASS (على جهاز فيه SDK؛ هنا اكتب الاختبارات وأبلغ أنها لم تُشغَّل). commit: `feat(app): site client and repository`.

---

### المهمة 7: التخزين المحلي والإعدادات

**Files:**
- Create: `app/src/main/java/org/alyamani/almahdi/data/db/AppDatabase.kt`, `CachedPageEntity.kt`, `BookmarkEntity.kt`, `Daos.kt`, `data/SettingsStore.kt`, `di/DbModule.kt`
- Test: `app/src/androidTest/.../DaoTest.kt`

**Interfaces:**
- Produces: `interface PageCache { suspend fun get(url: String): String?; suspend fun put(url: String, html: String) }` (مفتاحه الرابط المطبَّع)؛ `BookmarkEntity(url: String, title: String, savedAt: Long)` مع `observeAll(): Flow<List<BookmarkEntity>>` و`toggle`؛ `SettingsStore { val language: Flow<SiteLanguage>; suspend fun setLanguage(l: SiteLanguage) }` (الافتراضي AR).

- [ ] **الخطوة 1:** اختبارات DAO: `putThenGetReturnsHtml`، `toggleBookmarkTwiceRemoves`، `recentOrderIsNewestFirst`. **الخطوة 2:** FAIL. **الخطوة 3:** نفّذ. **الخطوة 4:** PASS على جهاز/محاكي. commit: `feat(app): room cache, bookmarks, settings`.

---

### المهمة 8: التنقل وشاشتا الأقسام والمواضيع

**Files:**
- Create: `app/.../ui/nav/AppNav.kt`, `ui/sections/SectionsScreen.kt`, `SectionsViewModel.kt`, `ui/threads/ThreadsScreen.kt`, `ThreadsViewModel.kt`, `ui/common/WebViewScreen.kt`, `ui/common/LoadedContent.kt`
- Test: `app/src/test/.../SectionsViewModelTest.kt`

**Interfaces:**
- Consumes: `ForumRepository`, `SettingsStore`, `Loaded`.
- Produces: `data class SectionsUiState(val loading: Boolean, val nodes: List<ForumNode>, val error: String?)`؛ مسارات التنقل: `sections`, `threads/{forumUrl}`, `thread/{threadUrl}`, `web/{url}`, `bookmarks`, `search`, `settings`. `WebViewScreen(url)` يسمح فقط بنطاق `nasser-alyamani.org`.

- [ ] **الخطوة 1:** اختبار `SectionsViewModelTest`: `filtersByLanguageFromSettings` (يغيّر اللغة فتتغير القائمة)، `needsWebViewNavigatesToWeb`. **الخطوة 2:** FAIL. **الخطوة 3:** نفّذ الشاشات (قائمة أقسام، قائمة مواضيع بتحميل الصفحة التالية عبر `nextUrl`، إشارة 📌/🔒). **الخطوة 4:** PASS. commit: `feat(app): navigation, sections and threads screens`.

---

### المهمة 9: شاشة قراءة الموضوع والمفضلة

**Files:**
- Create: `app/.../ui/reader/ReaderScreen.kt`, `ReaderViewModel.kt`, `ui/bookmarks/BookmarksScreen.kt`, `BookmarksViewModel.kt`
- Test: `ReaderViewModelTest.kt`

**Interfaces:**
- Consumes: `ForumRepository.thread`, `HtmlSanitizer`, `PageCache`, `BookmarkEntity`.
- Produces: `data class ReaderUiState(val posts: List<Post>, val hasMore: Boolean, val bookmarked: Boolean, val notice: ReaderNotice?)` حيث `enum class ReaderNotice { Offline, FromCache }`.

- [ ] **الخطوة 1:** اختبارات: `loadsNextPageWhenNextUrlPresent`، `showsCacheNoticeWhenCached`، `toggleBookmarkUpdatesState`. **الخطوة 2:** FAIL. **الخطوة 3:** نفّذ؛ يُعرض `contentHtml` بعد `HtmlSanitizer.clean` عبر `AndroidView` + `TextView` بـ`HtmlCompat` (RTL)، والروابط تُفتح داخل التطبيق إن كانت من النطاق. **الخطوة 4:** PASS. commit: `feat(app): reader and bookmarks`.

---

### المهمة 10: البحث والإعدادات وإنهاء المشروع

**Files:**
- Create: `app/.../ui/search/SearchScreen.kt`, `ui/settings/SettingsScreen.kt`, `app/src/main/res/values/strings.xml`, `values-ar/strings.xml`, `README.md`
- Modify: `AppNav.kt`

**Interfaces:**
- Consumes: `SettingsStore`, `WebViewScreen`.
- Produces: شاشة بحث تفتح `https://nasser-alyamani.org/search.php?search_type=1` في `WebViewScreen`، وتبحث محلياً في عناوين الأقسام المحمّلة.

- [ ] **الخطوة 1 (قرار Claude):** بحث vBulletin للزوار قد يحتاج `securitytoken` ولم أتحقق منه؛ لذلك البحث الأصلي مؤجل، والنسخة الأولى تستعمل بحث الموقع في WebView. تحقق من ذلك بصفحة `search.php?search_type=1` وسجّل النتيجة في README.
- [ ] **الخطوة 2:** نصوص الواجهة بالعربية والإنجليزية (`strings.xml` + `values-ar`)، وزر تبديل اللغة في الإعدادات.
- [ ] **الخطوة 3:** README: البناء، بنية المشروع، حدود النسخة الأولى (قراءة فقط، البحث عبر WebView).
- [ ] **الخطوة 4:** تحقق شامل: `gradle :parser:test` ← PASS كاملاً؛ `gradle :app:assembleDebug` على جهاز فيه SDK. سجّل أي ما لم يُشغَّل في README.
- [ ] **الخطوة 5:** commit: `feat(app): search, settings, docs`.
