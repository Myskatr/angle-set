package com.myskat;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Общие константы и утилиты мода.
 */
public final class AngleSet {
	public static final String MOD_ID = "angle-set";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private AngleSet() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
