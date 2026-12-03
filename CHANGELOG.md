# Changelog
Date format: (YYYY-MM-DD)  

## v1.0.1 (TBA)
### Lowest supported MC version: 1.21.5

* External annotations: Add the external annotations of the Sprites project (e.g. for Netty, JOML and creative).
* Core:
  * Fix: `ClassUtils.loadAllClassesFromJar` skips module descriptors now.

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
