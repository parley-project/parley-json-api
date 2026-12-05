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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import us.bringardner.parley.json.spi.JsonProvider;

/**
 * How the API finds its implementation. (This module has none of its own and lists none in a services file, so
 * what is found is what the system property names.)
 */
public class TestProviders {

	@BeforeEach
	public void before() {
		System.clearProperty(JsonProvider.PROPERTY);
		Providers.reset();
		StubProvider.clear();
	}

	@AfterEach
	public void after() {
		System.clearProperty(JsonProvider.PROPERTY);
		Providers.reset();
	}

	@Test
	public void noImplementationSaysWhatToAdd() {
		IllegalStateException e = assertThrows(IllegalStateException.class, () -> Json.parse("1"));
		assertTrue(e.getMessage().contains("parley-json"), e.getMessage());
		assertTrue(e.getMessage().contains(JsonProvider.class.getName()), e.getMessage());
	}

	@Test
	public void theSystemPropertyNamesAProviderThatIsNotListed() {
		System.setProperty(JsonProvider.PROPERTY, StubProvider.class.getName());
		JsonValue v = Json.parse("[1,2]");
		assertEquals("[1,2]", v.toString());
		assertEquals(1, StubProvider.TEXTS.size());
		assertSame(JsonLimits.defaults(), StubProvider.LIMITS.get(0));
	}

	@Test
	public void theProviderIsFoundOnce() {
		System.setProperty(JsonProvider.PROPERTY, StubProvider.class.getName());
		JsonProvider first = Providers.get();
		assertSame(first, Providers.get());
	}

	@Test
	public void aNameThatIsNotAProviderIsAnError() {
		System.setProperty(JsonProvider.PROPERTY, "no.such.Provider");
		IllegalStateException e = assertThrows(IllegalStateException.class, () -> Json.parse("1"));
		assertTrue(e.getMessage().contains("no.such.Provider"), e.getMessage());
		System.setProperty(JsonProvider.PROPERTY, String.class.getName());
		Providers.reset();
		e = assertThrows(IllegalStateException.class, () -> Json.parse("1"));
		assertTrue(e.getMessage().contains("java.lang.String"), e.getMessage());
	}

	@Test
	public void parseOfCharsAndDisplayGoToTheProvider() {
		System.setProperty(JsonProvider.PROPERTY, StubProvider.class.getName());
		assertEquals("[1]", Json.parse("[1]".toCharArray()).toString());
		assertEquals("display:3:[1]", Json.toDisplayString(Json.parse("[1]"), 3));
		assertThrows(IllegalArgumentException.class, () -> Json.toDisplayString(Json.parse("[1]"), -1));
	}
}
