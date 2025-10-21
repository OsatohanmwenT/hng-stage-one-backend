# 🧠 String Analyzer Service (Spring Boot)

A RESTful API built with **Spring Boot** that analyzes and stores strings, computing details like their length, palindrome status, unique characters, word count, SHA-256 hash, and character frequency.  
All data is stored **in memory**, making it ideal for testing or initial project stages.

---

## 🚀 Features

- Analyze and store any string  
- Retrieve by value or unique SHA-256 ID  
- Filter by length, palindrome, word count, or containing character  
- Use **natural language** queries (e.g. “single-word palindromic strings”)  
- Delete stored strings  
- Simple in-memory persistence (no database required)

---

## 📦 Project Structure

```

string-analyzer/
├─ pom.xml
├─ README.md
├─ src/
│  ├─ main/java/com/osato/stringanalyzer/
│  │  ├─ StringAnalyzerApplication.java
│  │  ├─ controllers/StringController.java
│  │  ├─ services/StringService.java
│  │  ├─ utils/ConvertString.java
│  │  ├─ nlp/NaturalLanguageParser.java
│  │  └─ models/
│  │      ├─ CreateRequest.java
│  │      ├─ StoredString.java
│  │      └─ StoredStringResponse.java
│  └─ resources/application.properties

````

---

## ⚙️ Setup & Run Locally

### Requirements
- Java 17 or later  
- Maven 3+

### Steps

```bash
# 1️⃣ Clone this repo
git clone <your-repo-url>
cd string-analyzer

# 2️⃣ Build the app
mvn clean package

# 3️⃣ Run
java -jar target/string-analyzer-0.0.1-SNAPSHOT.jar
````

The app will start on **[http://localhost:8080](http://localhost:8080)** (or the port set in your environment).

---

## 🧩 API Endpoints

### ➕ Create / Analyze a String

**POST** `/strings`

**Body**

```json
{
  "value": "A man a plan a canal Panama"
}
```

**Responses**

* ✅ `201 Created` – new string analyzed
* ⚠️ `409 Conflict` – already exists
* ❌ `400 Bad Request` – invalid body

---

### 🔍 Get String by Value

**GET** `/strings/{value}`
Example:

```
/strings/A%20man%20a%20plan%20a%20canal%20Panama
```

**Responses**

* ✅ `200 OK`
* ❌ `404 Not Found`

---

### 🧾 Get String by ID

**GET** `/strings/id/{id}`
Example:

```
/strings/id/7e240de74fb1ed08fa08d38063f6a6a91462a815
```

**Responses**

* ✅ `200 OK`
* ❌ `404 Not Found`

---

### 🧹 Delete String

**DELETE** `/strings/{value}`

Deletes the string by its **exact value**.

**Responses**

* ✅ `204 No Content`
* ❌ `404 Not Found`

---

### 🔎 Filter Strings

**GET** `/strings`

**Query Parameters**

| Parameter            | Type    | Description                       |
| -------------------- | ------- | --------------------------------- |
| `is_palindrome`      | boolean | Filter palindromes                |
| `min_length`         | int     | Minimum string length             |
| `max_length`         | int     | Maximum string length             |
| `word_count`         | int     | Filter by exact word count        |
| `contains_character` | string  | Strings containing this character |

**Example**

```
GET /strings?is_palindrome=true&min_length=5
```

**Response**

```json
{
  "data": [...],
  "count": 3,
  "filters_applied": {
    "is_palindrome": true,
    "min_length": 5
  }
}
```

---

### 💬 Natural Language Filter

**GET** `/strings/filter-by-natural-language?query=...`

Examples:

```
/strings/filter-by-natural-language?query=all%20single%20word%20palindromic%20strings
/strings/filter-by-natural-language?query=strings%20longer%20than%205%20characters
/strings/filter-by-natural-language?query=strings%20containing%20the%20letter%20z
```

**Response**

```json
{
  "data": [...],
  "count": 2,
  "interpreted_query": {
    "original": "all single word palindromic strings",
    "parsed_filters": {
      "word_count": 1,
      "is_palindrome": true
    }
  }
}
```

---

## 🧠 Example cURL Commands

```bash
# Create
curl -X POST http://localhost:8080/strings \
  -H "Content-Type: application/json" \
  -d '{"value":"A man a plan a canal Panama"}'

# Get by value
curl http://localhost:8080/strings/A%20man%20a%20plan%20a%20canal%20Panama

# Get by ID
curl http://localhost:8080/strings/id/<sha256>

# Filter
curl "http://localhost:8080/strings?is_palindrome=true&min_length=5"

# Natural language filter
curl "http://localhost:8080/strings/filter-by-natural-language?query=single%20word%20palindromic%20strings"

# Delete
curl -X DELETE http://localhost:8080/strings/hello
```

---

## 🪵 Logging

Basic logging is configured in `application.properties`:

```properties
logging.level.root=INFO
logging.level.com.osato.stringanalyzer=DEBUG
```

Logs will appear in your console as requests are handled.

---

## 🧰 Tech Stack

* **Java 17**
* **Spring Boot 3**
* **Maven**
* **Lombok**
* **SLF4J Logging**
