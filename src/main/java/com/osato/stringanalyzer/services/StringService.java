package com.osato.stringanalyzer.services;

import com.osato.stringanalyzer.models.StoredString;
import com.osato.stringanalyzer.utils.ConvertString;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class StringService {
	private final ConcurrentHashMap<String, StoredString> store = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, String> valueToSha = new ConcurrentHashMap<>();

	public Optional<StoredString> findByValue(String rawValue) {
		String sha = valueToSha.get(rawValue);
		if (sha == null) return Optional.empty();
		return Optional.ofNullable(store.get(sha));
	}

	public Optional<StoredString> findById(String sha){
		return Optional.ofNullable(store.get(sha));
	}

	public StoredString analyzeAndStore(String rawValue) {
		String sha = ConvertString.hash(rawValue);
		if (store.containsKey(sha)) {
			// return existing (caller should treat as conflict)
			return store.get(sha);
		}
		// compute
		Map<String,Integer> freq = new LinkedHashMap<>();
		for (int i=0;i<rawValue.length();i++){
			String ch = String.valueOf(rawValue.charAt(i));
			freq.put(ch, freq.getOrDefault(ch, 0)+1);
		}
		int length = rawValue.length();
		// palindrome check: consider only characters (or full string?) spec says case-insensitive. We'll use full characters and ignore case.
		String lowered = rawValue.toLowerCase().replaceAll("\\s+","");
		boolean palindrome = new StringBuilder(lowered).reverse().toString().equals(lowered);
		int uniqueChars = freq.size();
		int wordCount = rawValue.trim().isEmpty() ? 0 : rawValue.trim().split("\\s+").length;
		StoredString s = StoredString.builder()
										  .id(sha)
										  .value(rawValue)
										  .sha256Hash(sha)
										  .characterFrequencyMap(freq)
										  .length(length)
										  .isPalindrome(palindrome)
										  .uniqueCharacters(uniqueChars)
										  .wordCount(wordCount)
										  .createdAt(Instant.now().toString())
										  .build();

		store.put(sha, s);
		valueToSha.put(rawValue, sha);
		return s;
	}

	public boolean deleteByValue(String rawValue) {
		String sha = valueToSha.remove(rawValue);
		if (sha == null) return false;
		return store.remove(sha) != null;
	}

	public List<StoredString> findAllWithFilters(Boolean isPalindrome, Integer minLength, Integer maxLength, Integer wordCount, String containsCharacter) {
		return store.values().stream()
					.filter(s -> isPalindrome == null || s.isPalindrome() == isPalindrome)
					.filter(s -> minLength == null || s.getLength() >= minLength)
					.filter(s -> maxLength == null || s.getLength() <= maxLength)
					.filter(s -> wordCount == null || s.getWordCount() == wordCount)
					.filter(s -> containsCharacter == null || s.getValue().indexOf(containsCharacter) >= 0)
					.collect(Collectors.toList());
	}
}
