package de.blablubbabc.commons.data.path;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import de.blablubbabc.commons.data.container.DataContainer;
import de.blablubbabc.commons.util.java.ConversionUtils;
import de.blablubbabc.commons.util.java.Unsafe;
import de.blablubbabc.commons.util.java.Validate;

/**
 * Immutable representation of the location of an element inside the hierarchical structure of some
 * data object.
 * <p>
 * Data objects are often recursively composed of branching elements such as {@link DataContainer}s
 * and {@link List}s. Each segment of a {@link DataPath} represents a 'level of depth' in this
 * hierarchical structure.
 * <p>
 * There is no fixed definition for what constitutes a 'level of depth' for different types of data
 * objects, or how a {@link DataPath} represents these levels. Currently,
 * {@link DataPath#resolve(Object)} supports branching for {@link DataContainer}s and {@link List}s
 * and uses the element key or the String representation of the list index for the respective
 * element lookup.
 * <p>
 * Implementation note: A {@link DataPath} consists of its {@link #getParentPath() parent path} and
 * its {@link #getLastSegment() last segment}. Paths share their parent paths: Appending a segment
 * and getting the parent path are cheap operations that do not copy any segments. Operations that
 * access the path from its start, such as {@link #getFirstSegment()} or {@link #getChildPath()},
 * have to traverse the path.
 */
public final class DataPath {

	// TODO Add a user-friendly string representation and parsing of data paths, maybe using 'dot'
	// as segment separator (and blocking it from being used as key in DataContainers?)
	// TODO Change the representation of list elements from "a.1.c" to "a[1].c"? Introduce segment
	// types ('queries') that can only be resolved against specific types of data objects?

	/**
	 * The empty {@link DataPath}.
	 * <p>
	 * All other {@link DataPath}s have this path as their root parent.
	 */
	public static final DataPath EMPTY = new DataPath();

	/**
	 * Gets a {@link DataPath} that consists of the given segments.
	 * <p>
	 * Each segment must not be <code>null</code> or empty.
	 * <p>
	 * Complexity: O(n). Allocation: One path per segment.
	 * 
	 * @param segments
	 *            the segments, not <code>null</code>
	 * @return the path, not <code>null</code>, {@link #EMPTY} if no segments are given
	 */
	public static DataPath of(@NonNull String... segments) {
		Validate.notNull(segments, "segments is null");
		return of(Arrays.asList(segments));
	}

	/**
	 * Gets a {@link DataPath} that consists of the given segments.
	 * <p>
	 * Each segment must not be <code>null</code> or empty.
	 * <p>
	 * Complexity: O(n). Allocation: One path per segment.
	 * 
	 * @param segments
	 *            the segments, not <code>null</code>
	 * @return the path, not <code>null</code>, {@link #EMPTY} if the given list is empty
	 */
	public static DataPath of(List<? extends String> segments) {
		Validate.notNull(segments, "segments is null");
		DataPath path = EMPTY;
		for (String segment : segments) {
			path = path.append(segment);
		}
		return path;
	}

	// Null only for the empty path:
	private final @Nullable DataPath parent;
	// Empty only for the empty path:
	private final String segment;
	private final int length;
	private final int hash;

	private DataPath() {
		this.parent = null;
		this.segment = "";
		this.length = 0;
		this.hash = 1;
	}

	private DataPath(DataPath parent, String segment) {
		assert parent != null;
		assert segment != null && !segment.isEmpty();
		this.parent = parent;
		this.segment = segment;
		this.length = parent.length + 1;
		this.hash = 31 * parent.hash + segment.hashCode();
	}

	/**
	 * Gets an immutable list of the path segments.
	 * <p>
	 * Complexity: O(n). Allocation: A new list, unless this path is empty.
	 * 
	 * @return the segments, not <code>null</code>, can be empty
	 */
	public List<? extends String> getSegments() {
		if (this.isEmpty()) {
			return Collections.emptyList();
		}

		// Completely filled below:
		@NonNull String[] segments = Unsafe.castNonNull(new String[length]);
		DataPath path = this;
		for (int index = length - 1; index >= 0; index--) {
			segments[index] = path.segment;
			path = Unsafe.assertNonNull(path.parent);
		}
		return Collections.unmodifiableList(Arrays.asList(segments));
	}

	/**
	 * Gets the number of segments in this path.
	 * <p>
	 * Complexity: O(1)
	 * 
	 * @return the number of segments
	 */
	public int getLength() {
		return length;
	}

	/**
	 * Checks if this path is empty, i.e. has a length of {@code 0}.
	 * <p>
	 * Complexity: O(1)
	 * 
	 * @return <code>true</code> if this path is empty
	 */
	public boolean isEmpty() {
		return (length == 0);
	}

	/**
	 * Gets the first segment of this path.
	 * <p>
	 * Complexity: O(n)
	 * 
	 * @return the first segment, or <code>null</code> if this path is empty
	 */
	public @Nullable String getFirstSegment() {
		if (this.isEmpty()) {
			return null;
		}

		return this.getAncestorOfLength(1).segment;
	}

	/**
	 * Gets the last segment of this path.
	 * <p>
	 * Complexity: O(1)
	 * 
	 * @return the last segment, or <code>null</code> if this path is empty
	 */
	public @Nullable String getLastSegment() {
		return this.isEmpty() ? null : segment;
	}

	/**
	 * Gets the parent path.
	 * <p>
	 * Complexity: O(1)
	 * 
	 * @return the parent path, or <code>null</code> if this path is empty
	 */
	public @Nullable DataPath getParentPath() {
		return parent;
	}

	/**
	 * Gets a path that consists of the segments of this path with the first segment removed.
	 * <p>
	 * Complexity: O(n). Allocation: One path per segment of the child path.
	 * 
	 * @return the child path, or <code>null</code> if this path is empty
	 */
	public @Nullable DataPath getChildPath() {
		return this.isEmpty() ? null : this.getSubPath(1, length);
	}

	/**
	 * Gets a path that consists of the segments between the specified {@code fromIndex} (inclusive)
	 * and {@code toIndex} (exclusive).
	 * <p>
	 * If {@code fromIndex} and {@code toIndex} are equal, the returned path is empty.
	 * <p>
	 * Complexity: O(n). Allocation: One path per segment of the sub path, unless {@code fromIndex}
	 * is {@code 0} or equal to {@code toIndex}.
	 * 
	 * @param fromIndex
	 *            the index of the first segment, inclusive
	 * @param toIndex
	 *            the index of the last segment, exclusive
	 * @return the sub path, not <code>null</code>
	 * @throws IndexOutOfBoundsException
	 *             if {@code (fromIndex < 0)} or {@code (toIndex > length)} or
	 *             {@code (fromIndex > toIndex)}
	 */
	public DataPath getSubPath(int fromIndex, int toIndex) {
		if (fromIndex < 0 || toIndex > length || fromIndex > toIndex) {
			throw new IndexOutOfBoundsException("fromIndex: " + fromIndex + ", toIndex: " + toIndex
					+ ", length: " + length);
		}

		return this.getAncestorOfLength(toIndex).withoutFirstSegments(fromIndex);
	}

	// Gets the parent path (or this path itself) with the given length.
	private DataPath getAncestorOfLength(int ancestorLength) {
		assert ancestorLength >= 0 && ancestorLength <= length;
		DataPath path = this;
		while (path.length > ancestorLength) {
			path = Unsafe.assertNonNull(path.parent);
		}
		return path;
	}

	private DataPath withoutFirstSegments(int count) {
		assert count >= 0 && count <= length;
		if (count == 0) {
			return this;
		}

		if (count == length) {
			return EMPTY;
		}

		DataPath parent = Unsafe.assertNonNull(this.parent);
		return new DataPath(parent.withoutFirstSegments(count), segment);
	}

	/**
	 * Gets a path that combines the segments of this path with the given segment.
	 * <p>
	 * Complexity: O(1). Allocation: One path.
	 * 
	 * @param segment
	 *            the segment to append, not <code>null</code> or empty
	 * @return the new path, not <code>null</code>
	 */
	public DataPath append(String segment) {
		Validate.notEmpty(segment, "segment is null or empty");
		return new DataPath(this, segment);
	}

	/**
	 * Gets a path that combines the segments of both this and the given path.
	 * <p>
	 * Complexity: O(m), with m being the length of the given path. Allocation: One path per segment
	 * of the given path, unless one of the paths is empty.
	 * 
	 * @param path
	 *            the path to append, not <code>null</code>
	 * @return the combined path, not <code>null</code>
	 */
	public DataPath append(DataPath path) {
		Validate.notNull(path, "path is null");
		if (path.isEmpty()) {
			return this;
		}

		if (this.isEmpty()) {
			return path;
		}

		DataPath parent = Unsafe.assertNonNull(path.parent);
		return new DataPath(this.append(parent), path.segment);
	}

	/**
	 * Resolves this path against the given data object.
	 * <p>
	 * This returns the object pointed to by this path relative to the given object by traversing
	 * the hierarchical structure of the given object as specified by this path.
	 * <p>
	 * Complexity: O(n)
	 * 
	 * @param dataObject
	 *            the data object to resolve this path against, can be <code>null</code>
	 * @return the resolved data object, or <code>null</code> if no object is found for this path
	 */
	public @Nullable Object resolve(@Nullable Object dataObject) {
		if (dataObject == null) return null;
		if (this.isEmpty()) {
			return dataObject;
		}

		DataPath parent = Unsafe.assertNonNull(this.parent);
		Object parentElement = parent.resolve(dataObject);
		if (parentElement == null) {
			return null;
		}

		DataContainer dataContainer = DataContainer.of(parentElement);
		if (dataContainer != null) {
			return dataContainer.get(segment);
		} else if (parentElement instanceof List list) {
			Integer index = ConversionUtils.parseInt(segment);
			if (index != null) {
				return list.get(index.intValue());
			}
			return null;
		} else {
			// TODO Allow the registration of DataPath resolvers for custom types of data objects?
			return null;
		}
	}

	/**
	 * Gets a string representation of this path for display purposes, with segments joined by
	 * <code>'.'</code>.
	 * <p>
	 * Since segments may themselves contain <code>'.'</code>, different paths can have the same
	 * display string. It is therefore not suitable for identifying or parsing paths.
	 * <p>
	 * Complexity: O(n). Allocation: The display string.
	 * 
	 * @return the display string, not <code>null</code>, empty if this path is empty
	 */
	public String toDisplayString() {
		if (this.isEmpty()) {
			return "";
		}

		StringBuilder builder = new StringBuilder();
		this.appendSegments(builder, ".");
		return builder.toString();
	}

	private void appendSegments(StringBuilder builder, String separator) {
		if (this.isEmpty()) {
			return;
		}

		DataPath parent = Unsafe.assertNonNull(this.parent);
		if (!parent.isEmpty()) {
			parent.appendSegments(builder, separator);
			builder.append(separator);
		}

		builder.append(segment);
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder("[");
		this.appendSegments(builder, ", ");
		return builder.append(']').toString();
	}

	@Override
	public int hashCode() {
		return hash;
	}

	@Override
	public boolean equals(@Nullable Object obj) {
		if (this == obj) return true;
		if (!(obj instanceof DataPath)) return false;
		DataPath other = (DataPath) obj;
		if (length != other.length || hash != other.hash) return false;

		// Paths of the same length reach the shared empty path at the same time:
		DataPath path = this;
		while (path != other) {
			if (!path.segment.equals(other.segment)) return false;
			path = Unsafe.assertNonNull(path.parent);
			other = Unsafe.assertNonNull(other.parent);
		}
		return true;
	}
}
