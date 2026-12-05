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
package us.bringardner.parley.json.spi;

import us.bringardner.parley.json.JsonArrayBuilder;
import us.bringardner.parley.json.JsonBoolean;
import us.bringardner.parley.json.JsonLimits;
import us.bringardner.parley.json.JsonNull;
import us.bringardner.parley.json.JsonNumber;
import us.bringardner.parley.json.JsonObjectBuilder;
import us.bringardner.parley.json.JsonString;
import us.bringardner.parley.json.JsonValue;

/**
 * An implementation of the JSON API: what parses text to values and makes values. It is found with
 * {@link java.util.ServiceLoader}, so a jar names its provider in
 * {@code META-INF/services/us.bringardner.parley.json.spi.JsonProvider}. If there are several, the one
 * named by the system property {@value #PROPERTY} is used (a class not listed in a services file is made from
 * its name); otherwise the first found.
 * <p>
 * A provider has a public constructor with no parameters, and is used by many threads at once.
 * Values from one provider are not mixed with another's.
 */
public interface JsonProvider {

	/** The system property that names the provider class to use when more than one is on the class path. */
	String PROPERTY = "parley.json.provider";

	/**
	 * Parses a JSON document: one value, with only white space around it.
	 * @throws us.bringardner.parley.json.JsonParseException if the text is not JSON (RFC 8259), repeats a
	 * name in an object, or is beyond the limits
	 */
	JsonValue parse(String text, JsonLimits limits);

	JsonObjectBuilder objectBuilder();

	JsonArrayBuilder arrayBuilder();

	JsonString ofString(String value);

	JsonNumber ofLong(long value);

	/**
	 * @throws IllegalArgumentException if the value is infinite or NaN
	 */
	JsonNumber ofDouble(double value);

	JsonBoolean ofBoolean(boolean value);

	JsonNull ofNull();

	/**
	 * The value as JSON text, indented with indent spaces for each level, one member or element to a line.
	 * An empty object or array is {@code {}} or {@code []}.
	 * @throws IllegalArgumentException if indent is negative
	 */
	String toDisplayString(JsonValue value, int indent);

	/** The text as a JSON string, with its quotes and the escapes JSON needs. */
	String quote(String text);
}
