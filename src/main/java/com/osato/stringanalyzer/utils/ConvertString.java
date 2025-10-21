package com.osato.stringanalyzer.utils;

import java.security.MessageDigest;

public class ConvertString {
	public static String hash(String input) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(input.getBytes());
			StringBuffer hexString = new StringBuffer();
			for (byte b : hash) { hexString.append(String.format("%02x", b)); }
			return hexString.toString();
		} catch (Exception ex) {
			throw new RuntimeException(ex);
		}
	}
}
