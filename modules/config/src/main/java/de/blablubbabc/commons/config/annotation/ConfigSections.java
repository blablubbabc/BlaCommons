package de.blablubbabc.commons.config.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Container annotation for multiple instances of {@link ConfigSection}.
 */
@Target({ ElementType.TYPE, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface ConfigSections {

	/**
	 * The {@link ConfigSection} annotations.
	 * 
	 * @return the annotations
	 */
	public ConfigSection[] value();
}
