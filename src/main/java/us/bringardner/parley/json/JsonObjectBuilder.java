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
 * Makes a {@link JsonObject}. The members keep the order they are put in (an implementation may promise
 * less; Parley's does not). Putting a name again replaces its value and keeps its place. Not shared between
 * threads.
 * <p>
 * Building values is Parley's addition to the shape of JEP 540; see {@link ParleyJson}.
 */
public interface JsonObjectBuilder {

	JsonObjectBuilder put(String name, JsonValue value);

	JsonObjectBuilder put(String name, String value);

	JsonObjectBuilder put(String name, long value);

	/**
	 * @throws IllegalArgumentException if the value is infinite or NaN, which JSON cannot hold
	 */
	JsonObjectBuilder put(String name, double value);

	JsonObjectBuilder put(String name, boolean value);

	JsonObjectBuilder putNull(String name);

	/** The object. The builder can go on, and does not change the object it made. */
	JsonObject build();
}
