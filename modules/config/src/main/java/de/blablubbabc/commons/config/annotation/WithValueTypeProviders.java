package de.blablubbabc.commons.config.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Container annotation for multiple instances of {@link WithValueTypeProvider}.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface WithValueTypeProviders {

	/**
	 * The {@link WithValueTypeProvider} annotations.
	 * 
	 * @return the annotations
	 */
	public WithValueTypeProvider[] value();
}
