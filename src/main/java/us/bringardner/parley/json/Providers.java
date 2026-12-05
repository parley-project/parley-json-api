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

import java.util.Iterator;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;

import us.bringardner.parley.json.spi.JsonProvider;

/**
 * Finds the {@link JsonProvider} the API uses, once.
 */
class Providers {

	private static volatile JsonProvider provider;

	private Providers() {
	}

	/**
	 * @throws IllegalStateException if there is no provider, or the one the system property names cannot be made
	 */
	static JsonProvider get() {
		JsonProvider ret = provider;
		if( ret == null ) {
			synchronized (Providers.class) {
				ret = provider;
				if( ret == null ) {
					ret = find();
					provider = ret;
				}
			}
		}
		return ret;
	}

	/** Forgets the provider found, so the next use looks again. For tests. */
	static void reset() {
		synchronized (Providers.class) {
			provider = null;
		}
	}

	private static JsonProvider find() {
		String name = System.getProperty(JsonProvider.PROPERTY);
		JsonProvider first = null;
		for(ClassLoader loader : loaders()) {
			Iterator<JsonProvider> it = ServiceLoader.load(JsonProvider.class, loader).iterator();
			while( true ) {
				JsonProvider p;
				try {
					if( !it.hasNext()) {
						break;
					}
					p = it.next();
				} catch (ServiceConfigurationError e) {
					throw new IllegalStateException("A JSON provider on the class path cannot be made: "+e.getMessage(), e);
				}
				if( name == null || name.isBlank()) {
					return p;
				}
				if( p.getClass().getName().equals(name.trim())) {
					return p;
				}
				if( first == null ) {
					first = p;
				}
			}
		}
		if( name != null && !name.isBlank()) {
			// (named, but not listed in a services file: made from its class)
			for(ClassLoader loader : loaders()) {
				try {
					Object o = Class.forName(name.trim(), true, loader).getConstructor().newInstance();
					if( o instanceof JsonProvider ) {
						return (JsonProvider) o;
					}
				} catch (ReflectiveOperationException | LinkageError e) {
					// the next loader, or the message below
				}
			}
			throw new IllegalStateException("The system property "+JsonProvider.PROPERTY+" names "+name.trim()
					+", which is not a JSON provider that can be made"+(first == null ? "" : " (found "+first.getClass().getName()+")"));
		}
		throw new IllegalStateException("No JSON implementation is on the class path. Add parley-json (or another jar"
				+ " that provides "+JsonProvider.class.getName()+") beside parley-json-api.");
	}

	private static ClassLoader[] loaders() {
		ClassLoader context = Thread.currentThread().getContextClassLoader();
		ClassLoader own = Providers.class.getClassLoader();
		if( context == null || context == own ) {
			return new ClassLoader[] {own};
		}
		return new ClassLoader[] {context, own};
	}
}
