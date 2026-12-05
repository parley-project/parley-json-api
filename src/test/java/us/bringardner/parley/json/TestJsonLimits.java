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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TestJsonLimits {

	@Test
	public void theDefaultsAreDecided() {
		JsonLimits d = JsonLimits.defaults();
		assertEquals(512, d.getMaxDepth());
		assertEquals(1000, d.getMaxNumberLength());
		assertEquals(512, JsonLimits.DEFAULT_MAX_DEPTH);
		assertEquals(1000, JsonLimits.DEFAULT_MAX_NUMBER_LENGTH);
		assertSame(d, JsonLimits.defaults());
	}

	@Test
	public void withMakesAnotherAndLeavesThisOneAlone() {
		JsonLimits d = JsonLimits.defaults();
		JsonLimits a = d.withMaxDepth(10);
		assertNotSame(d, a);
		assertEquals(10, a.getMaxDepth());
		assertEquals(1000, a.getMaxNumberLength());
		JsonLimits b = a.withMaxNumberLength(20);
		assertEquals(10, b.getMaxDepth());
		assertEquals(20, b.getMaxNumberLength());
		assertEquals(512, d.getMaxDepth());
		assertEquals(10, a.getMaxDepth());
		assertEquals(1000, a.getMaxNumberLength());
	}

	@Test
	public void aLimitBelowOneIsRefused() {
		assertThrows(IllegalArgumentException.class, () -> JsonLimits.defaults().withMaxDepth(0));
		assertThrows(IllegalArgumentException.class, () -> JsonLimits.defaults().withMaxNumberLength(0));
		assertThrows(IllegalArgumentException.class, () -> JsonLimits.defaults().withMaxDepth(-5));
		assertEquals(1, JsonLimits.defaults().withMaxDepth(1).getMaxDepth());
	}

	@Test
	public void exceptionsSayWhere() {
		JsonParseException p = new JsonParseException("bad", 7, 2, 3);
		assertEquals(7, p.getPosition());
		assertEquals(2, p.getLine());
		assertEquals(3, p.getColumn());
		assertTrue(p.getMessage().contains("line 2, column 3"), p.getMessage());
		JsonParseException raw = new JsonParseException("not UTF-8", 9);
		assertEquals(0, raw.getLine());
		assertTrue(raw.getMessage().contains("offset 9"), raw.getMessage());
		JsonAssertionException a = new JsonAssertionException("no member", "$.a[2]", 4, 5);
		assertEquals("$.a[2]", a.getPath());
		assertTrue(a.getMessage().contains("$.a[2]"), a.getMessage());
		assertTrue(a.getMessage().contains("line 4, column 5"), a.getMessage());
		JsonAssertionException built = new JsonAssertionException("no member", "$", 0, 0);
		assertTrue(!built.getMessage().contains("line"), built.getMessage());
	}
}
