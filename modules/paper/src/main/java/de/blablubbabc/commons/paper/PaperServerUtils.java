package de.blablubbabc.commons.paper;

import de.blablubbabc.commons.util.java.Unsafe;
import io.papermc.paper.ServerBuildInfo;

/**
 * Server related utilities for Paper servers.
 */
public final class PaperServerUtils {

	/**
	 * Gets the server's Minecraft version, as provided by Paper's {@link ServerBuildInfo}.
	 * 
	 * @return the server's Minecraft version
	 */
	public static String getMinecraftVersion() {
		return Unsafe.assertNonNull(ServerBuildInfo.buildInfo().minecraftVersionId());
	}

	private PaperServerUtils() {
	}
}
