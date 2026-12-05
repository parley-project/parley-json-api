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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import us.bringardner.parley.json.spi.JsonProvider;

/**
 * Reading from a Reader and from bytes: the API turns them to text for the provider.
 */
public class TestParleyJsonInput {

	@BeforeEach
	public void before() {
		System.setProperty(JsonProvider.PROPERTY, StubProvider.class.getName());
		Providers.reset();
		StubProvider.clear();
	}

	@AfterEach
	public void after() {
		System.clearProperty(JsonProvider.PROPERTY);
		Providers.reset();
	}

	private static InputStream bytes(byte[] b) {
		return new ByteArrayInputStream(b);
	}

	@Test
	public void aReaderIsReadToItsEnd() throws Exception {
		StringBuilder big = new StringBuilder("\"");
		for(int i=0; i < 20000; i++) {
			big.append('x');
		}
		big.append('"');
		try (StringReader in = new StringReader(big.toString())) {
			assertEquals(big.toString(), ParleyJson.parse(in).toString());
		}
	}

	@Test
	public void bytesAreUtf8() throws Exception {
		String text = "[\"café € 😀\"]";
		try (InputStream in = bytes(text.getBytes(StandardCharsets.UTF_8))) {
			assertEquals(text, ParleyJson.parse(in).toString());
		}
	}

	@Test
	public void aByteOrderMarkIsSkipped() throws Exception {
		byte[] body = "[1]".getBytes(StandardCharsets.UTF_8);
		byte[] all = new byte[body.length+3];
		all[0] = (byte) 0xEF;
		all[1] = (byte) 0xBB;
		all[2] = (byte) 0xBF;
		System.arraycopy(body, 0, all, 3, body.length);
		try (InputStream in = bytes(all)) {
			assertEquals("[1]", ParleyJson.parse(in).toString());
		}
	}

	@Test
	public void bytesThatAreNotUtf8AreAParseErrorThatSaysWhere() throws Exception {
		byte[] bad = {'[', '"', 'a', (byte) 0xC3, '"', ']'};
		try (InputStream in = bytes(bad)) {
			JsonParseException e = assertThrows(JsonParseException.class, () -> ParleyJson.parse(in));
			assertTrue(e.getMessage().contains("UTF-8"), e.getMessage());
			assertEquals(3, e.getPosition());
			assertEquals(0, e.getLine());
		}
		// (a lone continuation byte, and a truncated sequence at the end)
		try (InputStream in = bytes(new byte[] {(byte) 0x80})) {
			assertThrows(JsonParseException.class, () -> ParleyJson.parse(in));
		}
		try (InputStream in = bytes(new byte[] {'1', (byte) 0xE2, (byte) 0x82})) {
			assertThrows(JsonParseException.class, () -> ParleyJson.parse(in));
		}
	}

	@Test
	public void limitsGoToTheProvider() throws Exception {
		JsonLimits limits = JsonLimits.defaults().withMaxDepth(3).withMaxNumberLength(7);
		ParleyJson.parse("[]", limits);
		try (StringReader in = new StringReader("[]")) {
			ParleyJson.parse(in, limits);
		}
		try (InputStream in = bytes("[]".getBytes(StandardCharsets.UTF_8))) {
			ParleyJson.parse(in, limits);
		}
		assertEquals(3, StubProvider.LIMITS.size());
		for(JsonLimits l : StubProvider.LIMITS) {
			assertEquals(3, l.getMaxDepth());
			assertEquals(7, l.getMaxNumberLength());
		}
	}

	@Test
	public void aFailingStreamIsAnIoException() throws Exception {
		InputStream broken = new InputStream() {
			@Override
			public int read() throws IOException {
				throw new IOException("broken");
			}
		};
		IOException e = assertThrows(IOException.class, () -> ParleyJson.parse(broken));
		assertEquals("broken", e.getMessage());
	}

	@Test
	public void valuesAreMadeByTheProvider() {
		assertEquals("\"a\"", ParleyJson.of("a").toString());
		assertEquals("5", ParleyJson.of(5L).toString());
		assertEquals("5.0", ParleyJson.of(5.0).toString());
		assertEquals("true", ParleyJson.of(true).toString());
		assertEquals("null", ParleyJson.nullValue().toString());
		assertEquals("\"q\"", ParleyJson.quote("q"));
		assertThrows(NullPointerException.class, () -> ParleyJson.of((String) null));
	}
}
