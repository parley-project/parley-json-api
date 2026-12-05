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

import java.io.IOException;

/**
 * Text or a value that is not the JSON the caller needs, as {@link PlainJson} reports it. Unlike the
 * exceptions of the JEP 540 shaped API this one is checked, so code that reads JSON from a connection can
 * treat bad input as an I/O problem. The position, line and column are -1 when they are not known.
 */
public class JsonException extends IOException {

	private static final long serialVersionUID = 1L;
	private final int position;
	private final int line;
	private final int column;

	public JsonException(String message, int position) {
		this(message, position, -1, -1);
	}

	public JsonException(String message, int position, int line, int column) {
		super(message);
		this.position = position;
		this.line = line;
		this.column = column;
	}

	public JsonException(String message) {
		this(message, -1);
	}

	public int getPosition() {
		return position;
	}

	public int getLine() {
		return line;
	}

	public int getColumn() {
		return column;
	}
}
