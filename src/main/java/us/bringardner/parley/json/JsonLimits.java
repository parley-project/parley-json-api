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
 * What a parser accepts, so a document from outside cannot use up the stack or the memory. RFC 8259 lets a
 * parser set such limits. This is Parley's addition to the shape of JEP 540, which has none, so code that
 * must work with another implementation cannot rely on being able to change them.
 * <ul>
 * <li>{@link #getMaxDepth() depth}: how deeply objects and arrays are nested. {@value #DEFAULT_MAX_DEPTH}
 * nested arrays are accepted by default, one more is not.</li>
 * <li>{@link #getMaxNumberLength() number length}: how many characters one number is written with
 * ({@value #DEFAULT_MAX_NUMBER_LENGTH} by default).</li>
 * </ul>
 * A JsonLimits does not change; the {@code with} methods make another.
 */
public class JsonLimits {

	/** The depth accepted when nothing says otherwise. */
	public static final int DEFAULT_MAX_DEPTH = 512;
	/** The longest number, in characters, accepted when nothing says otherwise. */
	public static final int DEFAULT_MAX_NUMBER_LENGTH = 1000;

	private static final JsonLimits DEFAULTS = new JsonLimits(DEFAULT_MAX_DEPTH, DEFAULT_MAX_NUMBER_LENGTH);

	private final int maxDepth;
	private final int maxNumberLength;

	private JsonLimits(int maxDepth, int maxNumberLength) {
		this.maxDepth = maxDepth;
		this.maxNumberLength = maxNumberLength;
	}

	/** The limits used when none are given. */
	public static JsonLimits defaults() {
		return DEFAULTS;
	}

	/**
	 * @param maxDepth how many levels of objects and arrays are accepted, at least 1
	 * @return limits with this depth and this one's number length
	 * @throws IllegalArgumentException if maxDepth is less than 1
	 */
	public JsonLimits withMaxDepth(int maxDepth) {
		if( maxDepth < 1 ) {
			throw new IllegalArgumentException("The depth must be at least 1: "+maxDepth);
		}
		return new JsonLimits(maxDepth, maxNumberLength);
	}

	/**
	 * @param maxNumberLength the longest number accepted, in characters, at least 1
	 * @return limits with this number length and this one's depth
	 * @throws IllegalArgumentException if maxNumberLength is less than 1
	 */
	public JsonLimits withMaxNumberLength(int maxNumberLength) {
		if( maxNumberLength < 1 ) {
			throw new IllegalArgumentException("The number length must be at least 1: "+maxNumberLength);
		}
		return new JsonLimits(maxDepth, maxNumberLength);
	}

	public int getMaxDepth() {
		return maxDepth;
	}

	public int getMaxNumberLength() {
		return maxNumberLength;
	}

	@Override
	public String toString() {
		return "JsonLimits[maxDepth="+maxDepth+", maxNumberLength="+maxNumberLength+"]";
	}
}
