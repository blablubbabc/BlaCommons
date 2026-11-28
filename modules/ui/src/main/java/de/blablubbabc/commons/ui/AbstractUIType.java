package de.blablubbabc.commons.ui;

import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.util.java.Validate;

/**
 * A base class for {@link UIType} implementations.
 * <p>
 * The library itself only requires {@link UIType}. Host plugins can use this class as the base
 * class of their own UI types, or implement {@link UIType} differently.
 */
public abstract class AbstractUIType implements UIType {

	private final String identifier;

	protected AbstractUIType(String identifier) {
		Validate.notEmpty(identifier, "identifier is null or empty");
		this.identifier = identifier;
	}

	@Override
	public final String getIdentifier() {
		return identifier;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append(this.getClass().getName());
		builder.append(" [identifier=");
		builder.append(identifier);
		builder.append("]");
		return builder.toString();
	}

	// hashCode and equals: Instances are compared by identity.

	@Override
	public final int hashCode() {
		return super.hashCode();
	}

	@Override
	public final boolean equals(@Nullable Object obj) {
		return super.equals(obj);
	}
}
