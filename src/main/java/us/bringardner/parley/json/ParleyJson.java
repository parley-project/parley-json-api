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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/**
 * What Parley needs that JEP 540 (the JDK's JSON API, which {@link Json} and the {@link JsonValue} types
 * mirror) does not have. Anything here may have no equivalent in the JDK's API, so code that must move to it
 * without a change is limited to {@link Json} and the value types; this class is the list of what a move has
 * to replace.
 * <ul>
 * <li>Parsing from a {@link Reader} or from UTF-8 bytes, and with other {@link JsonLimits}.</li>
 * <li>Making values: {@link #object()}, {@link #array()}, {@link #of(String)} and the others.</li>
 * <li>{@link #number(JsonValue)}: a number as the Java type its text asks for.</li>
 * <li>{@link #decimal(JsonValue)}: a number exactly, as a BigDecimal.</li>
 * <li>{@link #quote(String)}: text as a JSON string.</li>
 * </ul>
 */
public class ParleyJson {

	private static final String BOM = "﻿";

	private ParleyJson() {
	}

	// ---- parsing

	/**
	 * @param text a JSON document
	 * @param limits what to accept
	 * @throws JsonParseException if the text is not JSON, or is beyond the limits
	 */
	public static JsonValue parse(String text, JsonLimits limits) {
		return Providers.get().parse(text, limits);
	}

	/**
	 * Reads all of the reader (which is not closed) and parses it.
	 * @throws IOException if the reader fails
	 * @throws JsonParseException if the text is not JSON
	 */
	public static JsonValue parse(Reader in) throws IOException {
		return parse(in, JsonLimits.defaults());
	}

	/**
	 * Reads all of the reader (which is not closed) and parses it.
	 * @throws IOException if the reader fails
	 * @throws JsonParseException if the text is not JSON, or is beyond the limits
	 */
	public static JsonValue parse(Reader in, JsonLimits limits) throws IOException {
		StringBuilder b = new StringBuilder();
		char[] buf = new char[8192];
		int n;
		while( (n = in.read(buf)) >= 0 ) {
			b.append(buf, 0, n);
		}
		return parse(b.toString(), limits);
	}

	/**
	 * Reads all of the stream (which is not closed) as UTF-8, the encoding RFC 8259 requires, and parses it.
	 * A byte order mark at the start is skipped (RFC 8259 allows a parser to).
	 * @throws IOException if the stream fails
	 * @throws JsonParseException if the bytes are not UTF-8, or the text is not JSON
	 */
	public static JsonValue parse(InputStream in) throws IOException {
		return parse(in, JsonLimits.defaults());
	}

	/**
	 * Reads all of the stream (which is not closed) as UTF-8 and parses it.
	 * @throws IOException if the stream fails
	 * @throws JsonParseException if the bytes are not UTF-8, or the text is not JSON, or is beyond the limits
	 */
	public static JsonValue parse(InputStream in, JsonLimits limits) throws IOException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		byte[] buf = new byte[8192];
		int n;
		while( (n = in.read(buf)) >= 0 ) {
			bytes.write(buf, 0, n);
		}
		return parse(decode(bytes.toByteArray()), limits);
	}

	private static String decode(byte[] bytes) {
		CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
				.onMalformedInput(CodingErrorAction.REPORT)
				.onUnmappableCharacter(CodingErrorAction.REPORT);
		ByteBuffer in = ByteBuffer.wrap(bytes);
		try {
			String text = decoder.decode(in).toString();
			return text.startsWith(BOM) ? text.substring(1) : text;
		} catch (CharacterCodingException e) {
			// (decode stops where the bytes go wrong: position tells where)
			int at = in.position();
			throw new JsonParseException("The bytes are not UTF-8", at);
		}
	}

	// ---- making values

	/** An object being built. */
	public static JsonObjectBuilder object() {
		return Providers.get().objectBuilder();
	}

	/** An array being built. */
	public static JsonArrayBuilder array() {
		return Providers.get().arrayBuilder();
	}

	public static JsonString of(String value) {
		if( value == null ) {
			throw new NullPointerException("value");
		}
		return Providers.get().ofString(value);
	}

	public static JsonNumber of(long value) {
		return Providers.get().ofLong(value);
	}

	/**
	 * A number written with a decimal point (5.0, not 5), so it reads as a double.
	 * @throws IllegalArgumentException if the value is infinite or NaN, which JSON cannot hold
	 */
	public static JsonNumber of(double value) {
		return Providers.get().ofDouble(value);
	}

	public static JsonBoolean of(boolean value) {
		return Providers.get().ofBoolean(value);
	}

	/** JSON null. */
	public static JsonNull nullValue() {
		return Providers.get().ofNull();
	}

	// ---- numbers

	/**
	 * The number as the Java type its text asks for: written with a decimal point or an exponent
	 * ({@code 5.0}, {@code 1e3}), it is a {@link Double}; written without, it is an {@link Integer}, or a
	 * {@link Long} if it does not fit an int. (So {@code 5.0} is a double even though its value is whole:
	 * writing it that way asks for a decimal.) Only the text is looked at; it does not matter how the value
	 * was made.
	 * @throws JsonAssertionException if the value is not a number, a decimal is too large for a double, or an
	 * integer is too large for a long. {@link #decimal(JsonValue)} reads such a number exactly.
	 */
	public static Number number(JsonValue value) {
		if( !(value instanceof JsonNumber) ) {
			// (a conversion that fails says where the value is)
			value.toDouble();
			throw new IllegalStateException("Not a number: "+value);
		}
		String text = value.toString();
		if( text.indexOf('.') >= 0 || text.indexOf('e') >= 0 || text.indexOf('E') >= 0 ) {
			return value.toDouble();
		}
		try {
			return value.toInt();
		} catch (JsonAssertionException e) {
			return value.toLong();
		}
	}

	/**
	 * The number exactly, as written.
	 * @throws JsonAssertionException if the value is not a number
	 */
	public static BigDecimal decimal(JsonValue value) {
		if( !(value instanceof JsonNumber) ) {
			value.toDouble();
			throw new IllegalStateException("Not a number: "+value);
		}
		return new BigDecimal(value.toString());
	}

	// ---- text

	/**
	 * The text as a JSON string: in quotes, with the escapes JSON needs.
	 */
	public static String quote(String text) {
		return Providers.get().quote(text);
	}
}
