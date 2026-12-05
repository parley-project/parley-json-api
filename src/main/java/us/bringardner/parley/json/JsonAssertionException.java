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
 * A value is not what the code asked of it: a member that is not there, a string read as a number, a number
 * that is not exactly an int. The message gives the value's path from the root of the document
 * ({@code $.items[2].id}) and, for a value that was parsed, where it is in the text.
 */
public class JsonAssertionException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final String path;

	/**
	 * @param message what is wrong
	 * @param path the path of the value, from the root ({@code $})
	 * @param line the line in the parsed text, or 0 if the value was not parsed
	 * @param column the column in the line, or 0 if the value was not parsed
	 */
	public JsonAssertionException(String message, String path, int line, int column) {
		super(message+" at "+path+(line > 0 ? " (line "+line+", column "+column+")" : ""));
		this.path = path;
	}

	/** The path of the value from the root of the document, such as {@code $.items[2].id}. */
	public String getPath() {
		return path;
	}
}
