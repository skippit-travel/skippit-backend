package com.tnt.skipper.utils;

import java.io.File;

/**
 *
 * @author TnT
 *
 */
public class FileUtils {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private FileUtils() {}

	/**
	 * Get file path by it's uuid
	 *
	 * @param uuid Files uuid
	 * @return The file's path
	 */
	public static String getPath(String uuid) {
		String[] pathChars = uuid.split("");
		return pathChars[0] + "/" + pathChars[1] + "/" + pathChars[2] + "/";
	}

	/**
	 * Create directory to write images
	 *
	 * @param basePath The base images path
	 * @param uuid File uuid to create path for
	 * @return The directory created
	 */
	public static String createDirectory(String basePath, String uuid) {
		String path = FileUtils.getPath(uuid);
		String dirPath = basePath + "/" + path;
		File directory = new File(dirPath);
		if ( !directory.exists() ) {
			directory.mkdirs();
		}
		return dirPath;
	}
}
