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

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * JSON as plain Java objects, for code that builds and reads messages with maps and lists rather than
 * with the {@link JsonValue} tree: an object is a {@code Map<String,Object>} that keeps its order, an array a
 * {@code List<Object>}, and the other values are a {@code String}, a {@code Long} (a number without a
 * decimal point or exponent), a {@code Double} (any other number), a {@code Boolean} or null.
 * <p>
 * Reading is done by the parser the API finds (see {@link Json}), so it follows the same rules and limits.
 * Writing needs no implementation. Like the rest of the Parley additions, this is not part of JEP 540.
 */
public class PlainJson {

	/** The depth beyond which writing gives up, to stop a value that contains itself. */
	public static final int MAX_WRITE_DEPTH = JsonLimits.DEFAULT_MAX_DEPTH;

	protected PlainJson() {
	}

	// ------------------------------------------------------------------ reading text

	/**
	 * Parses text into plain objects. A number beyond the range of a long or a double is an error.
	 */
	public static Object parse(String text) throws JsonException {
		JsonValue v;
		try {
			v = Json.parse(text);
		} catch (JsonParseException e) {
			throw new JsonException(e.getMessage(), e.getPosition(), e.getLine(), e.getColumn());
		}
		return convert(v);
	}

	@SuppressWarnings("unchecked")
	public static Map<String,Object> parseObject(String text) throws JsonException {
		Object o = parse(text);
		if (!(o instanceof Map)) {
			throw new JsonException("Not a JSON object", 0);
		}
		return (Map<String,Object>) o;
	}

	/**
	 * Turns a value of the tree into plain objects.
	 */
	public static Object convert(JsonValue v) throws JsonException {
		if (v instanceof JsonObject) {
			Map<String,Object> ret = new LinkedHashMap<>();
			for(Map.Entry<String,JsonValue> e : v.members().entrySet()) {
				ret.put(e.getKey(), convert(e.getValue()));
			}
			return ret;
		}
		if (v instanceof JsonArray) {
			List<JsonValue> in = v.elements();
			List<Object> ret = new ArrayList<>(in.size());
			for(JsonValue e : in) {
				ret.add(convert(e));
			}
			return ret;
		}
		if (v instanceof JsonString) {
			return v.string();
		}
		if (v instanceof JsonBoolean) {
			return v.bool();
		}
		if (v instanceof JsonNull) {
			return null;
		}
		if (v instanceof JsonNumber) {
			String text = v.toString();
			try {
				if (text.indexOf('.') >= 0 || text.indexOf('e') >= 0 || text.indexOf('E') >= 0) {
					return v.toDouble();
				}
				return v.toLong();
			} catch (JsonAssertionException e) {
				throw new JsonException("The number "+(text.length() > 40 ? text.substring(0, 40)+"..." : text)+" is out of range");
			}
		}
		throw new JsonException("Not a value of the JSON API: "+v.getClass().getName());
	}

	// ------------------------------------------------------------------ reading plain objects

	@SuppressWarnings("unchecked")
	public static Map<String,Object> object(Object value, String what) throws JsonException {
		if (value instanceof Map) {
			return (Map<String,Object>) value;
		}
		throw new JsonException(what+" must be a JSON object, not "+describe(value));
	}

	public static String string(Object value, String what) throws JsonException {
		if (value == null || value instanceof String) {
			return (String) value;
		}
		throw new JsonException(what+" must be a string, not "+describe(value));
	}

	/**
	 * An int; a whole number written with a decimal point (5.0) is accepted.
	 */
	public static Integer integer(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		if (value instanceof Number) {
			Number n = (Number) value;
			double d = n.doubleValue();
			if (d != Math.rint(d) || d > Integer.MAX_VALUE || d < Integer.MIN_VALUE) {
				throw new JsonException(what+" must be an integer, not "+value);
			}
			return n.intValue();
		}
		throw new JsonException(what+" must be an integer, not "+describe(value));
	}

	public static Double number(Object value, String what) throws JsonException {
		if (value == null) {
			return null;
		}
		if (value instanceof Number) {
			return ((Number) value).doubleValue();
		}
		throw new JsonException(what+" must be a number, not "+describe(value));
	}

	public static Boolean bool(Object value, String what) throws JsonException {
		if (value == null || value instanceof Boolean) {
			return (Boolean) value;
		}
		throw new JsonException(what+" must be true or false, not "+describe(value));
	}

	/** Reads one item of a list or map. */
	public interface Reader<T> {
		T read(Object value, String what) throws JsonException;
	}

	public static <T> List<T> list(Object value, String what, Reader<T> item) throws JsonException {
		if (value == null) {
			return null;
		}
		if (!(value instanceof List)) {
			throw new JsonException(what+" must be an array, not "+describe(value));
		}
		List<?> in = (List<?>) value;
		List<T> ret = new ArrayList<>(in.size());
		for(int i=0; i < in.size(); i++) {
			ret.add(item.read(in.get(i), what+"["+i+"]"));
		}
		return ret;
	}

	public static <T> Map<String,T> map(Object value, String what, Reader<T> item) throws JsonException {
		if (value == null) {
			return null;
		}
		Map<String,Object> in = object(value, what);
		Map<String,T> ret = new LinkedHashMap<>();
		for(Map.Entry<String,Object> e : in.entrySet()) {
			ret.put(e.getKey(), item.read(e.getValue(), what+"."+e.getKey()));
		}
		return ret;
	}

	/** Any value as it is. */
	public static Object any(Object value, String what) {
		return value;
	}

	// ------------------------------------------------------------------ building plain objects

	public static <T> List<Object> toJson(List<T> list, Function<T,Object> item) {
		if (list == null) {
			return null;
		}
		List<Object> ret = new ArrayList<>(list.size());
		for(T t : list) {
			ret.add(item.apply(t));
		}
		return ret;
	}

	public static <T> Map<String,Object> toJson(Map<String,T> map, Function<T,Object> item) {
		if (map == null) {
			return null;
		}
		Map<String,Object> ret = new LinkedHashMap<>();
		for(Map.Entry<String,T> e : map.entrySet()) {
			ret.put(e.getKey(), item.apply(e.getValue()));
		}
		return ret;
	}

	public static Object toJson(JsonConvertible v) {
		return v == null ? null : v.toJson();
	}

	/** Puts a member unless the value is null, so an optional member is left out. */
	public static void put(Map<String,Object> json, String name, Object value) {
		if (value != null) {
			json.put(name, value);
		}
	}

	static String describe(Object value) {
		if (value == null) {
			return "null";
		}
		if (value instanceof Map) {
			return "an object";
		}
		if (value instanceof List) {
			return "an array";
		}
		if (value instanceof String) {
			return "a string";
		}
		return value.toString();
	}

	// ------------------------------------------------------------------ writing

	/**
	 * Writes plain objects as compact JSON. Besides the types parse gives, it writes a JsonConvertible
	 * (through toJson), any CharSequence, Character or enum (as a string), any Number, any Collection or array
	 * (as an array) and a Map (as an object). A Double or Float is written with its decimal point (5.0). The
	 * line and paragraph separators U+2028 and U+2029 are escaped, as are control characters and a lone
	 * surrogate.
	 */
	public static String write(Object value) {
		StringBuilder b = new StringBuilder();
		write(b, value, 0);
		return b.toString();
	}

	private static void write(StringBuilder b, Object value, int depth) {
		if (depth > MAX_WRITE_DEPTH) {
			throw new IllegalArgumentException("Value nested too deeply (a cycle?)");
		}
		if (value == null) {
			b.append("null");
		} else if (value instanceof JsonConvertible) {
			write(b, ((JsonConvertible) value).toJson(), depth+1);
		} else if (value instanceof CharSequence || value instanceof Character || value instanceof Enum) {
			quote(b, value.toString());
		} else if (value instanceof Boolean) {
			b.append(value.toString());
		} else if (value instanceof Double || value instanceof Float) {
			double d = ((Number) value).doubleValue();
			if (Double.isNaN(d) || Double.isInfinite(d)) {
				throw new IllegalArgumentException("JSON has no "+d);
			}
			b.append(Double.toString(d));
		} else if (value instanceof BigDecimal) {
			b.append(((BigDecimal) value).toString());
		} else if (value instanceof Number) {
			b.append(value.toString());
		} else if (value instanceof Map) {
			b.append('{');
			boolean first = true;
			for(Map.Entry<?,?> e : ((Map<?,?>) value).entrySet()) {
				if (!first) {
					b.append(',');
				}
				first = false;
				if (e.getKey() == null) {
					throw new IllegalArgumentException("JSON object member names can't be null");
				}
				quote(b, e.getKey().toString());
				b.append(':');
				write(b, e.getValue(), depth+1);
			}
			b.append('}');
		} else if (value instanceof Collection) {
			b.append('[');
			boolean first = true;
			for(Object o : (Collection<?>) value) {
				if (!first) {
					b.append(',');
				}
				first = false;
				write(b, o, depth+1);
			}
			b.append(']');
		} else if (value.getClass().isArray()) {
			b.append('[');
			int len = java.lang.reflect.Array.getLength(value);
			for(int i=0; i < len; i++) {
				if (i > 0) {
					b.append(',');
				}
				write(b, java.lang.reflect.Array.get(value, i), depth+1);
			}
			b.append(']');
		} else {
			throw new IllegalArgumentException("No JSON form for "+value.getClass().getName());
		}
	}

	/**
	 * Appends s as a JSON string, quotes included. Text that needs no escaping is copied in one piece, so the
	 * usual case (a log line, a protocol message) costs one pass over the characters.
	 */
	public static void quote(StringBuilder b, String s) {
		b.append('"');
		int start = 0;
		int n = s.length();
		for(int i=0; i < n; i++) {
			char c = s.charAt(i);
			if (c >= 0x20 && c != '"' && c != '\\' && c != '\u2028' && c != '\u2029' && !Character.isSurrogate(c)) {
				continue;
			}
			if (Character.isSurrogate(c) && (Character.isHighSurrogate(c) ? i+1 < n && Character.isLowSurrogate(s.charAt(i+1)) : i > 0 && Character.isHighSurrogate(s.charAt(i-1)))) {
				// half of a valid pair: written as it is
				continue;
			}
			b.append(s, start, i);
			start = i+1;
			switch (c) {
			case '"': b.append("\\\""); break;
			case '\\': b.append("\\\\"); break;
			case '\n': b.append("\\n"); break;
			case '\r': b.append("\\r"); break;
			case '\t': b.append("\\t"); break;
			case '\b': b.append("\\b"); break;
			case '\f': b.append("\\f"); break;
			default:
				// a control character, a line separator JavaScript can't take in a string, or a lone surrogate
				// (which has no UTF-8 form)
				b.append("\\u");
				String hex = Integer.toHexString(c);
				for(int pad = hex.length(); pad < 4; pad++) {
					b.append('0');
				}
				b.append(hex);
			}
		}
		b.append(s, start, n);
		b.append('"');
	}
}
