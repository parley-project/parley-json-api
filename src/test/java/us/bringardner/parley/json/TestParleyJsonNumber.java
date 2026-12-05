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

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/**
 * number() and decimal(): the types a number's text asks for. They work on any value that converts as the
 * API says (here a stand-in), so they work with any implementation.
 */
public class TestParleyJsonNumber {

	private static JsonNumber n(String text) {
		return StubProvider.value(JsonNumber.class, text);
	}

	private static void is(Class<?> type, Object value, String text) {
		Number got = ParleyJson.number(n(text));
		assertEquals(type, got.getClass(), text);
		assertEquals(value, got, text);
	}

	@Test
	public void noDecimalPointIsAnIntThenALong() {
		is(Integer.class, 5, "5");
		is(Integer.class, 0, "0");
		is(Integer.class, -17, "-17");
		is(Integer.class, Integer.MAX_VALUE, "2147483647");
		is(Integer.class, Integer.MIN_VALUE, "-2147483648");
		is(Long.class, 2147483648L, "2147483648");
		is(Long.class, -2147483649L, "-2147483649");
		is(Long.class, Long.MAX_VALUE, "9223372036854775807");
		is(Long.class, Long.MIN_VALUE, "-9223372036854775808");
	}

	@Test
	public void anIntegerTooLargeForALongIsAnError() {
		JsonAssertionException e = assertThrows(JsonAssertionException.class, () -> ParleyJson.number(n("9223372036854775808")));
		assertTrue(e.getMessage().contains("long"), e.getMessage());
		assertThrows(JsonAssertionException.class, () -> ParleyJson.number(n("-9223372036854775809")));
		// (but it is still there to read exactly)
		assertEquals(new BigDecimal("9223372036854775808"), ParleyJson.decimal(n("9223372036854775808")));
	}

	@Test
	public void aDecimalPointOrExponentIsADoubleEvenWhenTheValueIsWhole() {
		is(Double.class, 345.6, "345.6");
		is(Double.class, 5.0, "5.0");
		is(Double.class, 0.0, "0.0");
		is(Double.class, -0.0, "-0.0");
		is(Double.class, 1000.0, "1e3");
		is(Double.class, 1000.0, "1E3");
		is(Double.class, 0.015, "1.5e-2");
		is(Double.class, 25.0, "2.5E+1");
	}

	@Test
	public void aDecimalTooLargeForADoubleIsAnError() {
		assertThrows(JsonAssertionException.class, () -> ParleyJson.number(n("1e999")));
		assertThrows(JsonAssertionException.class, () -> ParleyJson.number(n("-1.0e400")));
	}

	@Test
	public void decimalReadsExactly() {
		assertEquals(new BigDecimal("0.1"), ParleyJson.decimal(n("0.1")));
		assertEquals(new BigDecimal("1E+999"), ParleyJson.decimal(n("1e999")));
		assertEquals(new BigDecimal("12345678901234567890.123456789"), ParleyJson.decimal(n("12345678901234567890.123456789")));
	}

	@Test
	public void aValueThatIsNotANumberIsAnAssertionError() {
		JsonValue s = StubProvider.value(JsonString.class, "\"5\"");
		assertThrows(JsonAssertionException.class, () -> ParleyJson.number(s));
		assertThrows(JsonAssertionException.class, () -> ParleyJson.decimal(s));
	}
}
