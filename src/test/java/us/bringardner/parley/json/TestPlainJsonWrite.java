/**
 *	Copyright 2026 Tony Bringardner
 *
 *	Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the License.
 *	You may obtain a copy of the License at
 *
 *	http://www.apache.org/licenses/LICENSE-2.0
 *
 *	Unless required by applicable law or agreed to in writing, software distributed under the License is distributed
 *	on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for
 *	the specific language governing permissions and limitations under the License.
 */
package us.bringardner.parley.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Writing and reading plain objects. Nothing here needs an implementation of the API.
 */
public class TestPlainJsonWrite {

	enum Kind { METHOD, other }

	private static Map<String,Object> map(Object... kv) {
		Map<String,Object> ret = new LinkedHashMap<>();
		for(int i=0; i < kv.length; i+=2) {
			ret.put((String) kv[i], kv[i+1]);
		}
		return ret;
	}

	@Test
	public void writesEachKindInOrder() {
		Object v = map("b", 1L, "a", Arrays.asList("x", 2, 3.5, true, null), "c", map(), "d", Collections.emptyList(),
				"e", Kind.METHOD, "f", 'c', "g", new StringBuilder("sb"), "h", new int[] {1, 2}, "i", new BigInteger("123456789012345678901234567890"),
				"j", new BigDecimal("0.10"), "k", 7, "l", (short) 8, "m", 2.5f);
		assertEquals("{\"b\":1,\"a\":[\"x\",2,3.5,true,null],\"c\":{},\"d\":[],\"e\":\"METHOD\",\"f\":\"c\",\"g\":\"sb\",\"h\":[1,2],"
				+ "\"i\":123456789012345678901234567890,\"j\":0.10,\"k\":7,\"l\":8,\"m\":2.5}", PlainJson.write(v));
	}

	@Test
	public void aDoubleKeepsItsDecimalPoint() {
		assertEquals("5.0", PlainJson.write(5.0));
		assertEquals("1.0E20", PlainJson.write(1e20));
		assertEquals("-0.0", PlainJson.write(-0.0));
		assertThrows(IllegalArgumentException.class, () -> PlainJson.write(Double.NaN));
		assertThrows(IllegalArgumentException.class, () -> PlainJson.write(Float.POSITIVE_INFINITY));
	}

	@Test
	public void aConvertibleWritesWhatItReturns() {
		JsonConvertible inner = () -> map("n", 1L);
		JsonConvertible outer = () -> Arrays.asList(inner, null, "s");
		assertEquals("[{\"n\":1},null,\"s\"]", PlainJson.write(outer));
		assertNull(PlainJson.toJson((JsonConvertible) null));
		assertEquals(5L, PlainJson.toJson(() -> 5L));
	}

	@Test
	public void stringsAreEscaped() {
		assertEquals("\"\\\"\\\\\\n\\r\\t\\b\\f\\u0001\\u2028\\u2029\"", PlainJson.write("\"\\\n\r\t\b\f\u0001\u2028\u2029"));
		assertEquals("\"\uD83D\uDE00\u00e9/\u007f\"", PlainJson.write("\uD83D\uDE00\u00e9/\u007f"));
		assertEquals("\"\\ud800\"", PlainJson.write("\uD800"));
		assertEquals("\"\\udc00x\"", PlainJson.write("\uDC00x"));
		assertEquals("\"a\\ud800b\"", PlainJson.write("a\uD800b"));
		StringBuilder b = new StringBuilder("[");
		PlainJson.quote(b, "q");
		assertEquals("[\"q\"", b.toString());
	}

	@Test
	public void whatCannotBeWrittenIsRefused() {
		assertThrows(IllegalArgumentException.class, () -> PlainJson.write(new Object()));
		Map<String,Object> nullKey = new LinkedHashMap<>();
		nullKey.put(null, 1);
		assertThrows(IllegalArgumentException.class, () -> PlainJson.write(nullKey));
		List<Object> cycle = new ArrayList<>();
		cycle.add(cycle);
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> PlainJson.write(cycle));
		assertTrue(e.getMessage().contains("too deeply"), e.getMessage());
	}

	@Test
	public void readersAcceptTheRightKindAndNull() throws Exception {
		assertEquals("s", PlainJson.string("s", "x"));
		assertNull(PlainJson.string(null, "x"));
		assertEquals(5, PlainJson.integer(5L, "x"));
		assertEquals(5, PlainJson.integer(5.0, "x"));
		assertNull(PlainJson.integer(null, "x"));
		assertEquals(2.5, PlainJson.number(2.5, "x"));
		assertEquals(3.0, PlainJson.number(3L, "x"));
		assertEquals(Boolean.TRUE, PlainJson.bool(true, "x"));
		assertNull(PlainJson.bool(null, "x"));
		Map<String,Object> m = map("a", 1L);
		assertSame(m, PlainJson.object(m, "x"));
		assertEquals(Arrays.asList("a", "b"), PlainJson.list(Arrays.asList("a", "b"), "x", PlainJson::string));
		assertNull(PlainJson.list(null, "x", PlainJson::string));
		assertEquals(map("k", 1), PlainJson.map(map("k", 1L), "x", PlainJson::integer));
		assertNull(PlainJson.map(null, "x", PlainJson::integer));
		assertEquals("any", PlainJson.any("any", "x"));
		assertEquals(Arrays.asList("A"), PlainJson.toJson(Arrays.asList("a"), String::toUpperCase));
		assertEquals(map("k", "V"), PlainJson.toJson(map("k", "v"), o -> o.toString().toUpperCase()));
		assertNull(PlainJson.toJson((List<String>) null, String::toUpperCase));
		Map<String,Object> into = new LinkedHashMap<>();
		PlainJson.put(into, "a", null);
		PlainJson.put(into, "b", 1L);
		assertEquals(map("b", 1L), into);
	}

	@Test
	public void readersSayWhatWasWrongAndWhere() {
		JsonException e = assertThrows(JsonException.class, () -> PlainJson.string(5L, "name"));
		assertEquals("name must be a string, not 5", e.getMessage());
		assertEquals(-1, e.getPosition());
		assertEquals("name must be an integer, not 5.5", assertThrows(JsonException.class, () -> PlainJson.integer(5.5, "name")).getMessage());
		assertThrows(JsonException.class, () -> PlainJson.integer(3000000000L, "name"));
		assertThrows(JsonException.class, () -> PlainJson.integer("5", "name"));
		assertThrows(JsonException.class, () -> PlainJson.number("5", "name"));
		assertEquals("flag must be true or false, not a string", assertThrows(JsonException.class, () -> PlainJson.bool("yes", "flag")).getMessage());
		assertEquals("a must be a JSON object, not an array", assertThrows(JsonException.class, () -> PlainJson.object(new ArrayList<>(), "a")).getMessage());
		assertEquals("items must be an array, not an object", assertThrows(JsonException.class, () -> PlainJson.list(map(), "items", PlainJson::string)).getMessage());
		assertEquals("items[1] must be a string, not 2", assertThrows(JsonException.class, () -> PlainJson.list(Arrays.asList("a", 2L), "items", PlainJson::string)).getMessage());
		assertEquals("m.k must be a string, not null".replace("null", "true"), assertThrows(JsonException.class, () -> PlainJson.map(map("k", true), "m", PlainJson::string)).getMessage());
		assertEquals("x must be a JSON object, not null", assertThrows(JsonException.class, () -> PlainJson.object(null, "x")).getMessage());
	}
}
