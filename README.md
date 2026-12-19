# All Fix Mod (BnT-fix)

Единый jar «всё в одном», собираемый CI этого репозитория из всех фикс-модов
Feks174 + патченных сторонних модов. Артефакты каждого запуска CI:

- **`all-fix-mod-1.0.1`** — главный jar: **все моды сразу**, ставится вместо
  отдельных фиксов;
- `bnt-unified-1.0.24` — подмножество (только BnT CE + Tracks+ + bntfix),
  оставлен для совместимости;
- промежуточные jar'ы удаляются шагом уборки автоматически.

Никакой дополнительной функциональности единый jar не добавляет — он только
объединяет существующие моды (общий jar = меньше jar'ов в mods, один mods.toml,
объединённые теги).

## Состав all-fix-mod

| Мод (modId) | Источник | Что делает |
|---|---|---|
| `bits_n_tracks` (CE 3.1.0) | [bits-n-tracks-ce (Modrinth)](https://modrinth.com/mod/bits-n-tracks-ce), патчится `patch_bnt_ce.py` | Гусеницы; убран блок `type="incompatible"` против Tracks+ |
| `tracks` (Tracks+ 1.0.6b7) | [create-tracks-plus (Modrinth)](https://modrinth.com/mod/create-tracks-plus), патчится `patch_tracks_plus.py` | Регулируемые колёса; `WheelMountBlockMixin` убран, `WheelMountOffsetMixin` заменён патченной копией из bntfix |
| `bntfix` | этот репозиторий (`src/main/java/dev/feks/bntfix`) | Общие фиксы: снапшот физ-реестра, прочность экстендро-грипа, кратеры Explosion Overhaul x Sable, патч wheel-mount mixin'а Tracks+ |
| `copycatscrashfix` | [create-copycats-fix-1-21-1](https://github.com/Feks174/create-copycats-fix-1-21-1) | Фикс краша Copycat+ |
| `cbccompactmountfix` | [creaate-big-cannons-phisic-fix](https://github.com/Feks174/creaate-big-cannons-phisic-fix) | Фикс компакт-креплений CBC |
| `trackstweaks` | [create-tracks-resizeble-](https://github.com/Feks174/create-tracks-resizeble-) | Изменение размера гусениц |
| `vestcrafts` | [vesta_crafts](https://github.com/Feks174/vesta_crafts) | Контент-мод Vestalihy Crafts |
| `cbccontraptiondamage` | [cbc-explosive-plus](https://github.com/Feks174/cbc-explosive-plus) | Урон взрывов по контрапшнам/физ-постройкам Sable, формы разрушения брони, retain-теги |
| `allfixmod` | этот репозиторий (`src/main/java/dev/feks/allfixmod`, едет внутри jar'а bntfix) | Приравнивает урон офизиченных снарядов к снарядам из пушки (см. раздел ниже) |

Лицензии сторонних частей сохраняются: CE — GPL-3.0 (патч бинарника допустим),
Tracks+ — MIT.

> Репозиторий должен называться `All_Fix_Mod` (мод тоже). Переименование
> делается вручную: Settings → General → Repository name → `All_Fix_Mod`.
> GitHub не меняет ссылки старого вида — `BNB-fix` продолжит работать как
> редирект, но CI других репозиториев (`uses: Feks174/BNB-fix/...`) лучше
> после переименования обновить на новое имя.

## Фикс `allfixmod`: урон офизиченных снарядов = урон из пушки

Проблема: снаряд-блок, лежащий на физическом объекте Sable (заряженные пушки
танка/корабля, снаряды на постройке), при столкновении со скоростью > 4 бл/с
детонирует через CBC `ShellSubLevelImpactCallback` → `ShellExplosion`
**без всяких правил брони** (конфиг CBC
`compat.sableFuzedProjectilesCanExplodeAsPhysicsObject`, по умолчанию `true`).
Снаряд из пушки обязан сначала пройти
`AbstractBigCannonProjectile#calculateBlockPenetration`, где тяжёлая и
композитная броня его останавливает (правила `cbccontraptiondamage`). Отсюда
эффект «фугас как физ-объект легко уничтожает блоки, которые из пушки не
пробивает».

Фикс (`ShellSubLevelImpactCallbackMixin`): в `sable$onCollision` при
`HEAD`:
- **композитная** броня (copmosite/composite/nethersteel/netherite) —
  детонация всегда подавляется (`CollisionResult.NONE`, снаряд-блок остаётся
  целым «дохлым»): композит не разрушается снарядными взрывами и из пушки;
- **тяжёлая** броня (hardsteel/nickel) — детонация подавляется только ниже
  `PhysicalShellArmor.HEAVY_DETONATE_VELOCITY` (8 бл/с): катящийся/лежащий
  снаряд не калечит корпус, а жёсткое попадание детонирует, как у снаряда из
  пушки (взрыв обрабатывается общими правилами взрывов, композит защищён в
  `ExplosionEvent.Detonate` у `cbccontraptiondamage`);
- всё остальное (обычная стальная броня SAB, не-броня) — ванильное
  поведение, как у снаряда из пушки.

Правила пробития летящих снарядов-сущностей (в т.ч. «севших» на постройку
после kick'а) обслуживает `CannonArmorPenetrationMixin` из
`cbccontraptiondamage` — дублировать их здесь не нужно.

### Фикс `SubLevelClipMixin`/`SubLevelClipFix`: снаряды сквозь подуровни

Проблема: снаряды из пушек частично не пробивали блоки физ-построек или
попадали «в странных местах». Sable перезаписывает `BlockGetter#clip`
(трассировка с учётом подуровней), но внутри пропускает трассировку
подуровня, если **начало** луча не лежит в плот-области этого подуровня
(проверка по чанкам). Для снаряда, летящего с дистанции, трассировка
выпадает, и снаряд пролетает сквозь постройку или бьёт не туда.

Фикс: `@Redirect` на `Level.clip` внутри
`AbstractCannonProjectile#clipAndDamage` (только ветка `COLLIDER`) —
`SubLevelClipFix.clip` повторяет логику Sable (пред-преобразование
плот-координат сущности на постройке, трассировка основного мира) и
добавляет трассировку **каждого** подуровня, чьи мировые рамки пересекает
луч, без требования «старт внутри плота». Хит принимается только если блок
принадлежит именно этому подуровню (защита от межплотового «загрязнения»).
Возвращается хит в плот-координатах — дальше CBC сам делает
`transformVec3` (плот → мир) и `calculateBlockPenetration` (состояние и
разрушение блока по плот-позиции), т.е. весь нижестоящий пайплайн не меняется.

Ретаргет при обновлении CBC: класс
`rbasamoyai.createbigcannons.munitions.AbstractCannonProjectile`, метод
`clipAndDamage`, вызов `Level.clip(ClipContext)` (владелец в байткоде —
`Level`, `invokevirtual`). Проверка:
`javap -c -p AbstractCannonProjectile.class | grep "Level.clip"`.
`require = 0`: при расхождении игра не упадёт — фикс просто перестанет
работать.

### Если mixin перестал применяться (общий чеклист)

Если CBC обновится и mixin перестанет применяться (в логе нет
`InjectionError`, но поведение вернулось к старому): проверить, что класс
`rbasamoyai.createbigcannons.compat.sable.ShellSubLevelImpactCallback` и метод
`sable$onCollision(BlockPos, BlockPos, Vector3d, double)` ещё существуют
(`unzip -p createbigcannons-<версия>.jar rbasamoyai/createbigcannons/compat/sable/ShellSubLevelImpactCallback.class | strings`),
обновить URL CBC в `build.yml`, `build.gradle` (`libs/createbigcannons-...`)
и при необходимости сигнатуру в mixin'е. `require = 0` означает, что при
расхождении игра не упадёт — фикс просто перестанет работать.

## Как собирается

`.github/workflows/build.yml`:

1. `build` — Gradle собирает `bntfix` (JDK 21, NeoForge 21.1.266, moddev).
2. `patch-bnt-ce` — скачивает CE 3.1.0 c Modrinth и убирает из
   `neoforge.mods.toml` блоки `type="incompatible"`.
3. `patch-tracks-plus` — скачивает Tracks+ 1.0.6b7 c Modrinth и вычищает
   конфликтный mixin из `tracks.mixins.json`.
4. `fix-*` (5 штук) — **переиспользуемые вызовы** CI других репозиториев
   (`uses: Feks174/<repo>/.github/workflows/build.yml@main`). Поэтому в каждом
   из пяти репозиториев в триггер `on:` добавлен `workflow_call:`.
5. `unified` — склеивает CE + Tracks+ + bntfix → `bnt-unified-1.0.24.jar`.
6. `all-fix-mod` — склеивает **все** jar'ы через `build_unified.py` →
   `all-fix-mod-1.0.1.jar`. bntfix передаётся **последним**: его классы
   перекрывают одноимённые классы из CE/Tracks+.
7. Шаг уборки удаляет все артефакты, кроме `bnt-unified-*` и `all-fix-mod-*`
   текущего запуска (нужны `permissions: actions: write`).

Склейка (`build_unified.py`, N jar'ов):
- один `neoforge.mods.toml` с блоком `[[mods]]` на каждый мод;
- все `[[mixins]]` конфиги сохраняются (дубли убираются);
- одинаковые JSON-теги (`data/minecraft/tags/...`) объединяются как union;
- классы bntfix перекрывают классы остальных (поле конфликта — патченный
  `WheelMountOffsetMixin`).

---

# Гайд: как чинить будущие проблемы несовместимости

## Шаг 0. Определить виновника

Откройте crash report (`crash-reports/...` или конец `latest.log`) и смотрите:

- **Stacktrace** — чей класс наверху, тот и виноват. Метка `from mod X` в
  строках mixin'ов (`pl:mixin:APP:xxx.mixins.json:... from mod X`) говорит,
  какой мод применил mixin.
- Crash report часто указывает issue tracker **неправильно** (берёт мод,
  откуда скачан *любой* jar в паке) — верьте стеку, а не шапке отчёта.
- Если в стеке только ваниль + один мод — виноват этот мод или его версия.

## Проблема 1. `ClassCastException: X cannot be cast to Y` при рендере/тике

**Симптом:** чужой мод кастит BlockEntity/класс к своему интерфейсу
(`mixin_interface.*`), а mixin, который добавляет этот интерфейс, не применился
(удалён, или цель изменилась в новой версии мода-хозяина).

**Пример из истории:** `AdjustableWheelMountRenderer` (Tracks+) кастит
`offroad:wheel_mount` BlockEntity к `WheelMountOffsetAccess`; после удаления
`WheelMountOffsetMixin` из `tracks.mixins.json` игра падала при рендере колеса.

**Как чинить:**
1. Найдите интерфейс в стеке (`...mixin_interface.WheelMountOffsetAccess`) и
   grep'ом по исходникам мода (или CFR-декомпилятом jar) найдите mixin,
   который его реализует.
2. Верните mixin в `tracks.mixins.json` (см. `patch_tracks_plus.py`).
3. Если у mixin'а есть конфликтные инъекции — см. проблему 2: пересоберите
   класс патченной копией в bntfix (`src/main/java/dev/qwxon/tracks/mixin/...`)
   и положитесь на override в `build_unified.py`.
4. Помечайте рискованные инъекции `require = 0`, чтобы изменение цели в
   новой версии мода-хозяина деградировало молча, а не роняло игру.

## Проблема 2. `InjectionError: Critical injection failure` при старте

**Симптом:** `@ModifyConstant`/`@Inject` не нашёл цель (`0 targets`), а
`defaultRequire: 1` в mixin-конфиге превращает это в краш.

**Причины:** другой мод уже занял ту же константу/точку (CE 3.1.0 vs
Tracks+), либо целевой метод переименован/исчез в новой версии.

**Как чинить:**
1. Уберите конфликтующую `@ModifyConstant` (константу «забрал» другой мод —
   физику настраивайте тем модом, который её занял).
2. Для `@Inject`/`@ModifyExpressionValue` ставьте `require = 0`, если потеря
   функции не критична.
3. Если правится чужой класс целиком — делайте патченную копию в bntfix и
   переопределяйте класс (см. ниже).

## Проблема 3. Конфликт классов в объединённом jar

**Симптом:** в логе сборки `skip duplicate <path> from <jar>` для **класса**
(`.class`), и мод работает не той версией класса, что ожидалась.

**Правило:** в `build_unified.py` первым берётся первый попавшийся jar.
Поэтому порядок аргументов важен: CE → Tracks+ → фикс-моды → **bntfix
последним** (он перекрывает классы). Если нужно, чтобы другой jar что-то
перекрывал — измените порядок аргументов в джобе `all-fix-mod` или добавьте
аналог правила override для его метки (`label_for`).

**Проверка содержимого jar без IDE:**

```bash
unzip -l all-fix-mod-1.0.1.jar | grep WheelMountOffset   # есть ли класс
unzip -p all-fix-mod-1.0.1.jar tracks.mixins.json        # какие mixin'ы включены
unzip -p all-fix-mod-1.0.1.jar dev/qwxon/tracks/mixin/WheelMountOffsetMixin.class | strings | grep -c ModifyConstant
```

## Проблема 4. Обновление стороннего мода (CE / Tracks+) ломает сборку или игру

1. URL и версии CE/Tracks+ зашиты в **двух местах** `build.yml`: скачивание в
   `build` (для компиляции bntfix) и в `patch-*` джобах. Меняйте синхронно.
2. Имена артефактов (`bits_n_tracks-ce-3.1.0-patched`, `bntfix-1.0.24`, ...)
   зашиты в `find artifacts/...` джобы `all-fix-mod` — при bump'е версии
   обновите и их.
3. После обновления стороннего мода **обязательно** проверьте mixin'ы:
   - декомпилируйте новый jar (CFR: `java -jar cfr.jar mod.jar --outputdir out`)
     и сравните целевые методы/константы;
   - `sable$physicsTick`, `WheelMountBlockEntity`, константы 40.0/10.0/1.75/-0.6 —
     частые точки конфликта между CE и Tracks+.

## Проблема 5. Ошибки рецептов/тегов после обновления (`Unknown registry key`, `No key id/amount`)

- `Unknown registry key in ...: item` — рецепт ссылается на несуществующий
  предмет: виноват датапак чужого мода, не наш; чинится только у автора.
- Create 6.0.10: результат processing-рецептов кодируется
  `{"id": "...", "count": N}` (кодек ItemStack 1.21), а не `{"item": ...}` —
  типичная ошибка чужих compat-датапаков (sab_tfmg_compat и т.п.).
- Теги, которые пишут несколько модов в один файл
  (`data/minecraft/tags/block/mineable/*.json`), объединяются автоматически —
  если один из фикс-модов выпустил тег с `replace: true`, union может
  работать неверно: проверьте `replace` в исходниках.

## Проблема 6. Игра фризится без краша

- Снимите лог: обычно это серверный поток, застрявший в генерации чанков или
  в чужом моде worldgen (в паке были фризы от StreamsReflowing + Terrano —
  это не относится к all-fix-mod).
- Ищите в `latest.log` повторяющиеся строки одного мода прямо перед фризом.

## Как добавить новый фикс-мод в all-fix-mod

1. В репозитории нового мода: добавьте `workflow_call:` в триггер `on:` его
   `.github/workflows/build.yml`.
2. В `build.yml` этого репозитория: добавьте джобу
   `fix-<name>: uses: Feks174/<repo>/.github/workflows/build.yml@main`
   и впишите её в `needs` джобы `all-fix-mod`.
3. В шаге `Assemble all-fix-mod jar` добавьте `find artifacts/...` и передайте
   jar в `build_unified.py` **до** bntfix.
4. Артефакт нового мода должен называться уникально (имя мода + версия) —
   иначе `download-artifact` не найдёт папку.

## Версионирование

- `bntfix`: `gradle.properties` (`mod_version`) + имена артефактов в `build.yml`.
- `allfixmod`: версия задаётся в его `[[mods]]`-блоке в
  `src/main/resources/META-INF/neoforge.mods.toml`; классы едут внутри jar'а
  bntfix, отдельного артефакта нет.
- `all-fix-mod`: имя jar/artifact задаётся в джобе `all-fix-mod` в `build.yml`.
- Версии CE/Tracks+ меняются вместе с URL в `build.yml`.
