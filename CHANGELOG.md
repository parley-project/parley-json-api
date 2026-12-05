# Changelog

## 2.0.1 (unreleased)

### Added

1. The JEP 540 shaped API: `Json`, `JsonValue` and its subtypes, `JsonParseException`, `JsonAssertionException`.
2. Parley additions: `ParleyJson` (Reader and byte input, `number`, `decimal`, `quote`, value factories),
   `JsonLimits`, `JsonObjectBuilder`, `JsonArrayBuilder`.
3. `spi.JsonProvider`, found with `ServiceLoader` or `-Dparley.json.provider`.
