package de.blablubbabc.commons.config.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Container annotation for multiple instances of {@link WithDefaultValueType}.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface WithDefaultValueTypes {

	/**
	 * The {@link WithDefaultValueType} annotations.
	 * 
	 * @return the annotations
	 */
	public WithDefaultValueType[] value();
}
