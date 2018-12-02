package com.tnt.skipper.utils;

import java.util.Collection;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public class ListUtils {

	public static boolean isEmpty(List<?> list) {
		return list == null || list.isEmpty();
	}

	public static boolean isEmpty(Collection<?> list) {
		return list == null || list.isEmpty();
	}
}