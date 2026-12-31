# Changelog
Date format: (YYYY-MM-DD)  

## v3.0.0 (TBA)
### Lowest supported MC version: 1.21.5

* Core: `MathUtils`: Add `EPSILON_SQUARED` and `FLOAT_EPSILON_SQUARED`.
* Bukkit: Add `ChunkCoords.fromLocation(double)`, which converts a precise location coordinate to a chunk coordinate.
* Bukkit: `VectorUtils`: Add `ZERO_D` and `FORWARD_D` with double precision.
  * API break: Rename `ZERO` and `FORWARD` to `ZERO_F` and `FORWARD_F`.
* Bukkit: `VectorUtils`: Add `getYaw` and `getPitch`, which get the yaw and pitch of a direction.
* Data: Add `EntrySerializer` and `ListSerializers.fromEntries`, which (de)serializes list elements as the entries of a data container.

## v2.1.4 (2026-12-29)
### Lowest supported MC version: 1.21.5

* Add the `testing` module (`blacommons-testing`) with reusable helpers for the tests of plugins.
  * `ProxyHandler`: Implements an interface via proxies that delegate method calls to registered handlers.
  * `RandomTestUtils`, `CommandTestUtils` and the `IsDataFuzzyEqual` matcher, moved from the library's own tests.
  * Depends on all library modules, JUnit and Hamcrest.
* Bukkit: Add `TransformationUtils.getRotation(yaw, pitch, roll)`.
* Data: Add `BlockDataSerializers.DEFAULT`, which stores block data in Minecraft's command format, e.g. `minecraft:redstone_lamp[lit=true]`.
* Data: Add `ItemStackSerializers.COMMAND_FORMAT`, which stores the type and components of an item in Minecraft's command format, e.g. `minecraft:diamond_sword[minecraft:damage=5]`. The amount is not stored.
  * `ItemStackSerializers.Unmodifiable.COMMAND_FORMAT` does the same for `UnmodifiableItemStack` values.
* Data: Add `DoubleRangeValidators` and `IntRangeValidators` with `POSITIVE`, `NON_NEGATIVE` and `bounded` validators for `DoubleRange` and `IntRange` values.

## v2.1.3 (2026-12-28)
### Lowest supported MC version: 1.21.5

* Bukkit: Add `SoftLocation` and `MutableSoftLocation`: Like `BlockLocation`, but with precise coordinates, yaw and pitch.

## v2.1.2 (2026-12-23)
### Lowest supported MC version: 1.21.5

* Data: Fix an `UnsupportedOperationException` when writing to a data container that was created via `createContainer` and then retrieved again via `getContainer`, e.g. when saving a config whose missing section contains multiple settings.
  * `MapBasedDataContainer.serialize` returns the underlying modifiable map instead of an unmodifiable view.
  * `UnmodifiableDataContainer.serialize` still returns an unmodifiable view of map data.
  * `ConfigBasedDataContainer.createContainer` creates a config section.
* Data: Fix `UnmodifiableDataContainer.remove` modifying the underlying data container.
* Config: The settings of config section fields are ordered according to the position of the field.

## v2.1.1 (2026-12-22)
### Lowest supported MC version: 1.21.5

* Bukkit: `TextUtils.colorize` also translates hex colors in the format `&#aabbcc`.
* Bukkit: Fix `TextUtils.wrap` not preserving hex colors on wrapped lines.

## v2.1.0 (2026-12-21)
### Lowest supported MC version: 1.21.5

* Bukkit: Add `ServerUtils.getMinecraftVersion`, which gets the Minecraft version from Paper's `ServerBuildInfo` on Paper, and otherwise derives it from the Bukkit version.
* Paper: Add `PaperServerUtils`, which provides the Minecraft version via Paper's `ServerBuildInfo`.

## v2.0.0 (2026-12-21)
### Lowest supported MC version: 1.21.5

* External annotations: Add the external annotations of the Sprites project (e.g. for Netty, JOML and creative).
* Add the `paper` module (`blacommons-paper`) for Paper specific code, which the `DefaultCompatProvider` uses on Paper servers.
  * Add `PaperRegistries`: Gets registries via Paper's registry keys instead of the deprecated lookup by type.
* Core:
  * Add `SequentialExecutor`, `CompletableFutureTask`, `WorkerPool`, `ImageUtils` and `HashUtils` (SHA-1 hash helpers).
  * Add `DoubleRange` and `IntRange`.
  * `ConversionUtils`: Add `toIntegerExact` and `toLongExact`, which do not truncate numbers.
  * `MathUtils`: Add `clamp`, `lerp`, `lerpIndex` and `roundToDecimals`.
  * `FileUtils`: Add `getFileNameWithoutExtension`, `getRelativePath`, `getRelativeDirectoryPath`, `tryDeleteIfExists` and `tryDeleteEmptyDirectory`.
  * `FileUtils`: Add a `getRelativePath` variant that is relative to the working directory (e.g. the server folder).
  * `TimeUtils`: Add `getDurationSince`. `getDurationString` supports milliseconds as minimum unit now, and a new overload uses them by default.
  * Add `PrefixedLog`: Logs messages via `Log` with a `[name]` prefix, e.g. to differentiate the log output of different sub-components of a plugin.
  * Fix: `ClassUtils.loadAllClassesFromJar` skips module descriptors now.
  * Fix: `FileUtils.DATE_TIME_FORMATTER` used the day of the year instead of the day of the month.
  * API break: `Validate.error` and `Validate.State.error` consistently return the exception now instead of throwing it. Callers need to throw it themselves: `throw Validate.error(..)`.
* Bukkit:
  * Add `TransformationUtils`, `ImmutableTransformation`, `VectorUtils`, `DisplayUtils` and `PluginJarUtils`.
  * Add `TextRendering` with font pixel sizes and conversions for text displays and signs.
  * Add `VectorRange`.
  * Add `DefaultCompatProvider`: A `CompatProvider` that supports both Spigot and Paper. Plugins can use it instead of implementing their own `CompatProvider`, or extend it.
  * `BlaCommons`: Add an `onLoad` variant without a `CompatProvider` parameter, which uses the `DefaultCompatProvider`.
  * `NamespacedKeyUtils`: Add `of`, `fromString`, `toValidKey` and `format`.
  * `ColorUtils`: Add `TRANSPARENT`.
  * `Ticks`: Add `toRatePerSecond`. `toSeconds` and `toMinutes` accept fractional ticks now. The results of these conversions are rounded to 6 decimals, so that they can be stored or displayed without any floating point imprecision.
  * `EquipmentUtils`: Add support for the frostbite (MC 26.4).
  * Fix: `SoundEffect.equals` returned inverted results.
  * API break: `SoundEffect` only stores the key of its sound now. A sound effect created from a `Sound` is equal to one created from its key. `getSound` and `getSoundName` are replaced by `getSoundKey` (`null` for `EMPTY`), and the String constructor by a `NamespacedKey` constructor.
  * Fix: `ConfigUtils.loadConfigSafely` was not thread-safe, also across plugins that shade this library. Concurrent calls are supported now, and log messages of other threads are no longer suppressed while a config is loaded.
  * API break: `SchedulerUtils`: The executors created by `createSyncExecutor` and `createAsyncExecutor` reject tasks with a `RejectedExecutionException` now if the plugin is not enabled, instead of silently omitting them. `isRejectedDueToDisabledPlugin` can be used to detect such rejections, e.g. to ignore them if needed.
* Data:
  * Add `OptionalSerializers.orEmptyString`: Represents empty `Optional`s as empty Strings, e.g. to differentiate between missing data and an explicitly empty value.
  * Add `ListSerializers`, `DoubleRangeSerializers`, `IntRangeSerializers`, `TicksSerializers`, `Vector3dSerializers`, `VectorRangeSerializers` and `DoubleValidators`.
  * Add `ColorSerializers`: Stores colors as hex strings (`#RRGGBB` or `#AARRGGBB`), and also reads ARGB numbers.
  * Add `BrightnessSerializers` for the brightness of display entities.
  * Add `Vector3fSerializers` and `QuaternionfSerializers`.
  * Add `TransformationSerializers` for the transformations of display entities. Components of the identity transformation are omitted, and missing components default to them.
  * Add lower case enum serializer variants to `EnumSerializers` and `MinecraftEnumSerializers`.
  * `DataContainerSerializers`: Add `shortForm`: Allows a single value to stand for a data container that only contains this value under a specific key. The key can also be taken from a property.
  * `NumberSerializers`: Add `FINITE_FLOAT` and `FINITE_DOUBLE`.
  * `NumberSerializers.INTEGER`: Fractions and numbers outside the integer range are considered invalid now, instead of being silently truncated.
  * `NamespacedKeySerializers`: Add `STRICT`, `NAMESPACE_REQUIRED` and `withDefaultNamespace`.
  * `SoundEffectSerializers`: Sound keys are loaded as is now, without normalization or a lookup in the sound registry. Invalid sound keys and a missing sound are reported as invalid data.
  * Fix: The error message of `IntegerValidators` lacked a `=` after `value`.
* Config:
  * `IntegerValue` and `LongValue`: Fractions and numbers outside the value range are considered invalid now, instead of being silently truncated.
* Commands:
  * Child command suggestions use the original spelling of the command names and aliases now, instead of their lower case variants.
  * The limit on the number of completion suggestions of arguments is configurable now via `CommandArgument.withMaxSuggestions`, up to `CommandArgument.MAX_SUGGESTIONS_LIMIT` (200).
    * API break: Rename `CommandArgument.MAX_SUGGESTIONS` to `DEFAULT_MAX_SUGGESTIONS`.
    * Arguments that delegate the completion to a single argument, either a wrapped or an internally created one (e.g. `OptionalArgument`, `NamedArgument`, `DefaultValueFallback` and `PlayerArgument`), apply their limit to this argument.
    * Arguments that combine the suggestions of several given arguments (e.g. `FirstOfArgument`, `AnyFallbackArgument` and `TypedFallbackArgument`) only limit their own suggestions, and use `MAX_SUGGESTIONS_LIMIT` as their default limit: They no longer cut the suggestions of their wrapped arguments at 20.
  * Clicking the usage of a help entry inserts its command into the chat now. `Command.setHelpEntriesClickable` disables this for a command and its child commands.
  * Fix: `BoundedDoubleArgument` accepted NaN.

## v1.0.0 (2026-12-02)
### Lowest supported MC version: 1.21.5

* Initial version: Move common utilities out of the Shopkeepers project into this library, split into the modules:
  * `core`
  * `bukkit`
  * `text`
  * `data`
  * `config`
  * `commands`
  * `ui`
  * `input`
  * `external-annotations`
* Host plugins call `BlaCommons.onLoad`, `onEnable` and `onDisable` of the `bukkit` module.
* Config: Add support for config sections that include their settings.
