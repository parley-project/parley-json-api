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

/**
 * Reads JSON text into values and writes them out. This class, and {@link JsonValue} and its subtypes, have
 * the shape of the JDK's {@code jdk.incubator.json} API (JEP 540): the same names and methods, in package
 * {@code us.bringardner.parley.json} instead. What JEP 540 does not have is in {@link ParleyJson}.
 * <p>
 * Parsing is strict: the text must be RFC 8259 JSON, with no comments, no trailing commas and no repeated
 * names in an object. Text that is not is a {@link JsonParseException}. The limits are
 * {@link JsonLimits#defaults()}; {@link ParleyJson} can set others.
 * <p>
 * The work is done by the {@link us.bringardner.parley.json.spi.JsonProvider} on the class path (parley-json
 * is one).
 */
public class Json {

	private Json() {
	}

	/**
	 * @param text a JSON document
	 * @return its value
	 * @throws JsonParseException if the text is not JSON
	 * @throws IllegalStateException if there is no JSON implementation on the class path
	 */
	public static JsonValue parse(String text) {
		return Providers.get().parse(text, JsonLimits.defaults());
	}

	/**
	 * @param text a JSON document
	 * @return its value
	 * @throws JsonParseException if the text is not JSON
	 * @throws IllegalStateException if there is no JSON implementation on the class path
	 */
	public static JsonValue parse(char[] text) {
		return parse(new String(text));
	}

	/**
	 * The value as JSON text with indentation, one member or element to a line.
	 * @param value the value
	 * @param indent how many spaces to indent each level by, 0 or more
	 * @throws IllegalArgumentException if indent is negative
	 */
	public static String toDisplayString(JsonValue value, int indent) {
		return Providers.get().toDisplayString(value, indent);
	}
}
