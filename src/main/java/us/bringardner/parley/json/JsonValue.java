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

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A JSON value: an object, array, string, number, boolean or null. It has the shape of the JDK's
 * {@code jdk.incubator.json.JsonValue} (JEP 540), so code written against it moves to the JDK's by
 * changing imports.
 * <p>
 * A value read from JSON is immutable. A navigation or conversion that does not fit the value (a
 * {@link #get(String) get} on an array, {@link #string()} on a number) throws a
 * {@link JsonAssertionException} that says where in the document the value is.
 */
public interface JsonValue {

	/**
	 * The member of this object with the name.
	 * @throws JsonAssertionException if this is not an object, or it has no such member
	 */
	JsonValue get(String name);

	/**
	 * The member of this object with the name, if there is one.
	 * @throws JsonAssertionException if this is not an object
	 */
	Optional<JsonValue> getOrAbsent(String name);

	/**
	 * The element of this array at the index.
	 * @throws JsonAssertionException if this is not an array, or the index is outside it
	 */
	JsonValue element(int index);

	/**
	 * This value, or empty if it is JSON null.
	 */
	Optional<JsonValue> valueOrNull();

	/**
	 * The text of this string.
	 * @throws JsonAssertionException if this is not a string
	 */
	String string();

	/**
	 * This number as an {@code int}, if it is exactly one: {@code 123.0} and {@code 2E2} are, {@code 345.6}
	 * and {@code 2147483648} are not.
	 * @throws JsonAssertionException if this is not a number, or is not exactly an int
	 */
	int toInt();

	/**
	 * This number as a {@code long}, if it is exactly one.
	 * @throws JsonAssertionException if this is not a number, or is not exactly a long
	 */
	long toLong();

	/**
	 * This number as the nearest {@code double}. Negative zero stays negative zero; infinity and NaN
	 * are never returned.
	 * @throws JsonAssertionException if this is not a number, or is too large for a double
	 */
	double toDouble();

	/**
	 * @throws JsonAssertionException if this is not a boolean
	 */
	boolean bool();

	/**
	 * The members of this object, by name, unmodifiable.
	 * @throws JsonAssertionException if this is not an object
	 */
	Map<String,JsonValue> members();

	/**
	 * The elements of this array, unmodifiable.
	 * @throws JsonAssertionException if this is not an array
	 */
	List<JsonValue> elements();

	/**
	 * This value as compact JSON text (no white space). Parsing it gives an equal value.
	 */
	@Override
	String toString();
}
