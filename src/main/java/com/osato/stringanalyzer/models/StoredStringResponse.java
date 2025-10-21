package com.osato.stringanalyzer.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoredStringResponse {
	private String id;
	private String value;
	private Properties properties;

	@JsonProperty("created_at")
	private String createdAt;

	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Properties {
		private int length;

		@JsonProperty("is_palindrome")
		private boolean isPalindrome;

		@JsonProperty("unique_characters")
		private int uniqueCharacters;

		@JsonProperty("word_count")
		private int wordCount;

		@JsonProperty("sha256_hash")
		private String sha256Hash; // Consider removing if redundant; set to id in toResponse

		@JsonProperty("character_frequency_map")
		private Map<String, Integer> characterFrequencyMap;
	}
}