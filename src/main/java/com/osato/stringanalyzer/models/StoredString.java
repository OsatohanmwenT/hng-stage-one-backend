package com.osato.stringanalyzer.models;

import lombok.*;

import java.time.Instant;
import java.util.Map;

@Getter
@Builder
@AllArgsConstructor
public class StoredString {
	private final String id; // sha256
	private final String value;
	private final Map<String,Integer> characterFrequencyMap;
	private final int length;
	private final boolean isPalindrome;
	private final int uniqueCharacters;
	private final int wordCount;
	private final String sha256Hash;
	private final String createdAt;
}
