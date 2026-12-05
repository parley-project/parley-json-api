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
 * The text is not JSON, or is more than the parser accepts (see {@link JsonLimits}). The message says what
 * and where.
 */
public class JsonParseException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final int position;
	private final int line;
	private final int column;

	/**
	 * @param message what is wrong
	 * @param position the offset in the text, counting from 0
	 * @param line the line, counting from 1
	 * @param column the column in the line, counting from 1
	 */
	public JsonParseException(String message, int position, int line, int column) {
		super(message+" at line "+line+", column "+column);
		this.position = position;
		this.line = line;
		this.column = column;
	}

	/**
	 * For text that is wrong before it is characters at all (bytes that are not UTF-8): there is no line.
	 * @param message what is wrong
	 * @param position the offset in the input, counting from 0
	 */
	public JsonParseException(String message, int position) {
		super(message+" at offset "+position);
		this.position = position;
		this.line = 0;
		this.column = 0;
	}

	/** The offset in the text where the parser stopped, counting from 0. */
	public int getPosition() {
		return position;
	}

	/** The line where the parser stopped, counting from 1 (0 if the text was not read as characters). */
	public int getLine() {
		return line;
	}

	/** The column in the line where the parser stopped, counting from 1 (0 if the text was not read as characters). */
	public int getColumn() {
		return column;
	}
}
