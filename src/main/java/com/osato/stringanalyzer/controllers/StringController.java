package com.osato.stringanalyzer.controllers;

import com.osato.stringanalyzer.models.CreateRequest;
import com.osato.stringanalyzer.models.StoredString;
import com.osato.stringanalyzer.models.StoredStringResponse;
import com.osato.stringanalyzer.nlp.NaturalLanguageParser;
import com.osato.stringanalyzer.services.StringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/strings")
@RequiredArgsConstructor
public class StringController {
	private final StringService stringService;

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> createString(@RequestBody CreateRequest req) {
		if (req == null || req.getValue() == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Missing 'value' field"));
		}

		String v = req.getValue();
		// compute sha to check quickly
		Optional<StoredString> existing = stringService.findByValue(v);
		if (existing.isPresent()) {
			StoredString s = existing.get();
			return ResponseEntity.status(HttpStatus.CONFLICT).body(toResponse(s));
		}
		StoredString s = stringService.analyzeAndStore(v);
		// Best practice: include Location header pointing to resource (by id)
		return ResponseEntity.status(HttpStatus.CREATED)
							 .header("Location", "/strings/id/" + s.getId())
							 .body(toResponse(s));
	}

	@GetMapping(value = "/{value}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> getByValue(@PathVariable("value") String value) {
		Optional<StoredString> maybe = stringService.findByValue(value);
		if (maybe.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "String not found"));
		return ResponseEntity.ok(toResponse(maybe.get()));
	}

	// Safer: get by id (sha)
	@GetMapping(value = "/id/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> getById(@PathVariable("id") String id) {
		Optional<StoredString> maybe = stringService.findById(id);
		if (maybe.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "String not found"));
		return ResponseEntity.ok(toResponse(maybe.get()));
	}

	@DeleteMapping("/{value}")
	public ResponseEntity<?> deleteByValue(@PathVariable("value") String value) {
		boolean removed = stringService.deleteByValue(value);
		if (!removed) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "String not found"));
		return ResponseEntity.noContent().build();
	}

	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> listAll(
			@RequestParam(name = "is_palindrome", required = false) Boolean isPalindrome,
			@RequestParam(name = "min_length", required = false) Integer minLength,
			@RequestParam(name = "max_length", required = false) Integer maxLength,
			@RequestParam(name = "word_count", required = false) Integer wordCount,
			@RequestParam(name = "contains_character", required = false) String containsCharacter
	) {
		if (containsCharacter != null && containsCharacter.length() != 1) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "contains_character must be a single character"));
		}
		List<StoredString> results = stringService.findAllWithFilters(isPalindrome, minLength, maxLength, wordCount, containsCharacter);
		List<Object> data = results.stream().map(this::toResponse).collect(Collectors.toList());
		Map<String, Object> resp = new HashMap<>();
		resp.put("data", data);
		resp.put("count", data.size());
		Map<String, Object> filters = new HashMap<>();
		filters.put("is_palindrome", isPalindrome);
		filters.put("min_length", minLength);
		filters.put("max_length", maxLength);
		filters.put("word_count", wordCount);
		filters.put("contains_character", containsCharacter);
		resp.put("filters_applied", filters);
		return ResponseEntity.ok(resp);
	}

	@GetMapping(value = "/filter-by-natural-language", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> naturalLanguageFilter(@RequestParam(name = "query") String query) {
		var parsed = NaturalLanguageParser.parse(query);
		if (parsed == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Unable to parse natural language query"));

		// check for simple conflicts
		if (parsed.containsKey("min_length") && parsed.containsKey("max_length")) {
			Integer min = (Integer) parsed.get("min_length");
			Integer max = (Integer) parsed.get("max_length");
			if (min != null && max != null && min > max) {
				return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("error", "Conflicting filters"));
			}
		}

		Boolean isPalindrome = (Boolean) parsed.getOrDefault("is_palindrome", null);
		Integer minLength = (Integer) parsed.getOrDefault("min_length", null);
		Integer maxLength = (Integer) parsed.getOrDefault("max_length", null);
		Integer wordCount = (Integer) parsed.getOrDefault("word_count", null);
		String containsCharacter = (String) parsed.getOrDefault("contains_character", null);

		List<StoredString> results = stringService.findAllWithFilters(isPalindrome, minLength, maxLength, wordCount, containsCharacter);
		List<Object> data = results.stream().map(this::toResponse).collect(Collectors.toList());

		Map<String, Object> resp = new HashMap<>();
		resp.put("data", data);
		resp.put("count", data.size());
		resp.put("interpreted_query", Map.of(
				"original", query,
				"parsed_filters", parsed
		));
		return ResponseEntity.ok(resp);
	}

	private StoredStringResponse toResponse(StoredString s) {
		if (s == null) {
			return null;
		}

		StoredStringResponse.Properties p = StoredStringResponse.Properties.builder()
																		   .length(s.getLength())
																		   .isPalindrome(s.isPalindrome())
																		   .uniqueCharacters(s.getUniqueCharacters())
																		   .wordCount(s.getWordCount())
																		   .sha256Hash(s.getId())
																		   .characterFrequencyMap(s.getCharacterFrequencyMap())
																		   .build();

		return StoredStringResponse.builder()
								   .id(s.getId())
								   .value(s.getValue())
								   .properties(p)
								   .createdAt(s.getCreatedAt())
								   .build();
	}
}
