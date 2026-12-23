package de.blablubbabc.commons.config.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import de.blablubbabc.commons.config.Config;

/**
 * Includes the settings of another class or object into a {@link Config}.
 * <p>
 * On a config class, this includes the settings of the specified {@link #type()}. Since there is no
 * instance of this type, all of its settings have to be static fields.
 * <p>
 * On a field of a config class, this includes the settings of the field's value. This annotation
 * can only be specified once per field.
 * <p>
 * The settings of the included type are determined by the same rules as the settings of the config
 * itself, including the settings of its parent classes and its own config sections. The included
 * type does not need to inherit from {@link Config} itself. The included settings are stored under
 * the specified {@link #path()}, relative to the parent settings. The path can be empty to include
 * the settings at the same level as the parent settings.
 * <p>
 * Config sections specified by parent config classes are included as well.
 * <p>
 * The settings of a config section field are ordered according to the position of the field, like
 * any other setting. The settings of a config section type are ordered after all other settings of
 * the annotated class.
 * <p>
 * Default value types specified by the class that declares a setting, or by its parent classes,
 * take precedence over the default value types specified by the config.
 */
@Target({ ElementType.TYPE, ElementType.FIELD })
@Repeatable(ConfigSections.class)
@Retention(RetentionPolicy.RUNTIME)
public @interface ConfigSection {

	/**
	 * The type whose settings are included.
	 * <p>
	 * Required on config classes. Not supported on fields: The settings of the field's value are
	 * included instead.
	 * 
	 * @return the type
	 */
	public Class<?> type() default Void.class;

	/**
	 * The segments of the config section path, relative to the parent settings.
	 * <p>
	 * If no path is specified, the settings of a field's value are stored under the field's config
	 * key, and the settings of a type are stored at the same level as the parent settings.
	 * <p>
	 * A single empty segment stores the settings at the same level as the parent settings.
	 * Otherwise, for any non-empty path, all segments must be non-empty.
	 * 
	 * @return the path segments
	 */
	public String[] path() default {};
}
