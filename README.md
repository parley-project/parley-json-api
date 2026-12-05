# parley-json-api

The JSON API for Parley: parse JSON text, read it, build it and write it.

## This module is expected to go away

**JEP 540 (Simple JSON API, incubating in `jdk.incubator.json`) is expected to replace this module.**
The author fully expects it to, and this module exists only to bridge the time until it can be used.

To make that swap cheap:

1. The package, class names and method names follow JEP 540: `Json.parse`, `Json.toDisplayString`, `JsonValue`
   (`get`, `getOrAbsent`, `element`, `valueOrNull`, `string`, `toInt`, `toLong`, `toDouble`, `bool`, `members`,
   `elements`), `JsonObject`, `JsonArray`, `JsonString`, `JsonNumber`, `JsonBoolean`, `JsonNull`,
   `JsonParseException` and `JsonAssertionException`. Moving to the JDK is mostly an import change.
2. Everything Parley adds that JEP 540 does not have (limits, reading from a `Reader` or bytes, building,
   `number()`, `decimal()`, `quote()`) is kept in `ParleyJson` and the builder types, so the code that must change
   is easy to find.
3. The module has no dependencies and the implementation is found with `ServiceLoader`, so a provider backed by the
   JDK's classes (`parley-json-jdk`) can be added without touching the code that uses this API.

Differences from JEP 540 that matter today: this API is for Java 11 (the value types are interfaces that are not
sealed, so there is no pattern matching over them), insertion order of object members is kept, and parsing from
bytes or a `Reader` is available.

## Use

Add this module to compile against and an implementation to run with:

```xml
<dependency>
  <groupId>us.bringardner.parley</groupId>
  <artifactId>parley-json-api</artifactId>
</dependency>
<dependency>
  <groupId>us.bringardner.parley</groupId>
  <artifactId>parley-json</artifactId>
  <scope>runtime</scope>
</dependency>
```

```java
JsonValue v = Json.parse("{\"name\":\"a\",\"size\":5,\"ratio\":5.0}");
String name = v.get("name").string();
int size = v.get("size").toInt();
Number ratio = ParleyJson.number(v.get("ratio"));   // Double: a decimal point means a double
```

Without an implementation on the class path the first call throws an `IllegalStateException` that says what to add.
A provider can be forced with `-Dparley.json.provider=<class name>`.

## Rules every implementation follows

1. Strict RFC 8259. Duplicate member names are a parse error.
2. Nesting deeper than 512 and numbers longer than 1000 characters are errors; both can be changed with `JsonLimits`.
3. A number keeps its exact text. `ParleyJson.number()` gives an `Integer`, then a `Long`, and an error beyond that;
   a decimal point or an exponent always gives a `Double` (`5.0` and `1e3` are doubles on purpose).
   `ParleyJson.decimal()` gives the exact `BigDecimal`.
4. Members keep the order they were written in.
5. A parse error says where (line and column); an access error says the path from the root.

## Build

`mvn clean install` (Java 11).

## Plain objects (`PlainJson`)

Code that already builds and reads messages with `Map`, `List`, `String`, `Long`, `Double` and `Boolean` (the
Debug Adapter Protocol model is one) can use `PlainJson`: `parse`, `parseObject`, `write`, the typed readers
(`string`, `integer`, `list`, `map`, ...) and `put`. An object that can turn itself into those implements
`JsonConvertible`. Errors are the checked `JsonException`. `PlainJson` is a Parley addition, not part of JEP 540.
