package de.blablubbabc.commons.testing.proxy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Base class for {@link InvocationHandler}s that implement an interface via {@link Proxy proxies}
 * by delegating method calls to registered {@link MethodHandler}s.
 * <p>
 * By default, {@link Object#equals(Object)}, {@link Object#hashCode()} and
 * {@link Object#toString()} are based on the identity of the proxy. Calls of any other methods
 * without a registered handler throw an {@link UnsupportedOperationException}.
 * 
 * @param <T>
 *            the proxied interface
 */
public abstract class ProxyHandler<@NonNull T> implements InvocationHandler {

	/**
	 * Handles calls of a method of the proxy.
	 * 
	 * @param <T>
	 *            the proxied interface
	 */
	@FunctionalInterface
	public interface MethodHandler<@NonNull T> {

		/**
		 * Handles a method call.
		 * 
		 * @param proxy
		 *            the proxy, not <code>null</code>
		 * @param args
		 *            the arguments, or <code>null</code> if the method has no parameters
		 * @return the return value
		 */
		public @Nullable Object handle(T proxy, @Nullable Object @Nullable [] args);
	}

	private final Map<Method, MethodHandler<T>> methodHandlers = new HashMap<>();
	private final Class<T> proxiedInterface;

	/**
	 * Creates a new {@link ProxyHandler}.
	 * <p>
	 * This invokes {@link #setupMethodHandlers()}.
	 * 
	 * @param proxiedInterface
	 *            the proxied interface, not <code>null</code>
	 */
	public ProxyHandler(Class<T> proxiedInterface) {
		Validate.notNull(proxiedInterface, "proxiedInterface is null");
		Validate.isTrue(proxiedInterface.isInterface(), "proxiedInterface is not an interface");
		this.proxiedInterface = proxiedInterface;
		try {
			ProxyHandler<T> self = Unsafe.initialized(this);
			self.addHandler(Object.class.getMethod("equals", Object.class), (proxy, args) -> {
				return (args != null && proxy == args[0]);
			});
			self.addHandler(Object.class.getMethod("hashCode"), (proxy, args) -> {
				return System.identityHashCode(proxy);
			});
			self.addHandler(Object.class.getMethod("toString"), (proxy, args) -> {
				return proxiedInterface.getSimpleName() + "Proxy@"
						+ Integer.toHexString(System.identityHashCode(proxy));
			});
			self.setupMethodHandlers();
		} catch (Exception e) {
			throw new IllegalStateException("Failed to set up the method handlers!", e);
		}
	}

	/**
	 * Registers the method handlers via {@link #addHandler(Method, MethodHandler)}.
	 * <p>
	 * This is invoked by the constructor, i.e. the fields of subclasses are not yet initialized.
	 * 
	 * @throws Exception
	 *             if the setup fails, e.g. if a method cannot be found
	 */
	protected void setupMethodHandlers() throws Exception {
	}

	/**
	 * Registers the given handler for calls of the given method, replacing any previously
	 * registered handler.
	 * <p>
	 * Calls are matched by the {@link Method#getDeclaringClass() declaring class} of the method.
	 * Retrieve the method from the proxied interface, e.g. via {@link Class#getMethod}, not from an
	 * implementing class.
	 * 
	 * @param method
	 *            the method, not <code>null</code>
	 * @param handler
	 *            the handler, not <code>null</code>
	 */
	protected final void addHandler(Method method, MethodHandler<T> handler) {
		Validate.notNull(method, "method is null");
		Validate.notNull(handler, "handler is null");
		methodHandlers.put(method, handler);
	}

	/**
	 * Creates a new proxy that delegates its method calls to this handler.
	 * 
	 * @return the proxy, not <code>null</code>
	 */
	public final T newProxy() {
		return Unsafe.castNonNull(Proxy.newProxyInstance(
				proxiedInterface.getClassLoader(),
				new Class<?>[] { proxiedInterface },
				this
		));
	}

	@Override
	public final @Nullable Object invoke(
			Object proxy,
			Method method,
			@Nullable Object @Nullable [] args
	) {
		MethodHandler<T> handler = methodHandlers.get(method);
		if (handler != null) {
			return handler.handle(Unsafe.castNonNull(proxy), args);
		}

		throw new UnsupportedOperationException(String.valueOf(method));
	}
}
