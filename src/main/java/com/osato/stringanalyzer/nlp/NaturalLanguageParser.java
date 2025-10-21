package com.osato.stringanalyzer.nlp;

import java.util.HashMap;
import java.util.Map;

public class NaturalLanguageParser {
	public static Map<String,Object> parse(String query) {
		if (query == null || query.isBlank()) return null;
		String q = query.toLowerCase().trim();

		Map<String,Object> parsed = new HashMap<>();
		// example: "all single word palindromic strings"
		if (q.contains("single word") || q.contains("single-word") || q.contains("one word") ) {
			parsed.put("word_count", 1);
		}
		if (q.contains("palindrom") || q.contains("palindromic")) {
			parsed.put("is_palindrome", true);
		}
		if (q.startsWith("strings longer than")) {
			// "strings longer than 10 characters" -> min_length=11
			String[] parts = q.split(" ");
			for (int i = 0; i < parts.length; i++) {
				if (parts[i].equals("than") && i+1 < parts.length) {
					try {
						int n = Integer.parseInt(parts[i+1].replaceAll("[^0-9]",""));
						parsed.put("min_length", n+1);
					} catch (NumberFormatException ignored) {}
				}
			}
		}
		if (q.contains("contain") && q.contains("letter")) {
			// "strings containing the letter z" -> contains_character=z
			String[] tokens = q.split("\\s+");
			for (int i = 0; i < tokens.length; i++) {
				if (tokens[i].equals("letter") && i+1 < tokens.length) {
					parsed.put("contains_character", tokens[i+1].replaceAll("[^a-z]",""));
				}
			}
		}
		// "strings containing the letter z" shorter phrase:
		if (q.contains("containing the letter")) {
			int idx = q.indexOf("containing the letter");
			if (idx >= 0 && idx + 20 < q.length()) {
				String rem = q.substring(idx + "containing the letter".length()).trim();
				if (!rem.isEmpty()) parsed.put("contains_character", rem.substring(0,1));
			}
		}

		if (parsed.isEmpty()) return null;
		return parsed;
	}
}
