# JSON to Excel Converter

A Spring Boot application that converts multi-level JSON data to Excel (.xlsx) files.

## Features

- Converts JSON objects and arrays to Excel format
- Handles nested/multi-level JSON structures using dot notation
- Supports JSON arrays, objects, and mixed data
- Creates separate Excel sheets for different arrays in the root object
- Beautiful Excel output with styled headers
- RESTful API endpoints for easy integration

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## How to Build

1. Clone or download this project
2. Navigate to the project directory
3. Build the project using Maven:
   ```bash
   mvn clean install
   ```

## How to Run

1. Run the application:
   ```bash
   mvn spring-boot:run
   ```
   
   Or run the JAR file:
   ```bash
   java -jar target/json-to-excel-1.0.0.jar
   ```

2. The application will start on `http://localhost:8080`

## API Endpoints

### 1. Convert JSON String to Excel (POST)
- **URL**: `/api/convert`
- **Method**: POST
- **Content-Type**: `application/json`
- **Request Body**: JSON string
- **Response**: Excel file (.xlsx)

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/convert \
  -H "Content-Type: application/json" \
  -d '{"name":"John","age":30,"address":{"street":"123 Main St","city":"New York"}}' \
  --output output.xlsx
```

### 2. Convert JSON File to Excel (POST)
- **URL**: `/api/convert/file`
- **Method**: POST
- **Content-Type**: `multipart/form-data`
- **Request Parameter**: `file` (JSON file)
- **Response**: Excel file (.xlsx)

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/convert/file \
  -F "file=@data.json" \
  --output output.xlsx
```

### 3. Health Check (GET)
- **URL**: `/api/health`
- **Method**: GET
- **Response**: Status message

## Example JSON Inputs

### Simple JSON Object
```json
{
  "name": "John Doe",
  "age": 30,
  "email": "john@example.com"
}
```

### Nested JSON Object
```json
{
  "id": 1,
  "user": {
    "name": "John",
    "profile": {
      "age": 30,
      "city": "New York"
    }
  },
  "tags": ["developer", "java", "spring"]
}
```

### JSON Array
```json
[
  {
    "id": 1,
    "name": "John",
    "details": {
      "age": 30,
      "city": "NYC"
    }
  },
  {
    "id": 2,
    "name": "Jane",
    "details": {
      "age": 25,
      "city": "LA"
    }
  }
]
```

### Complex Multi-level JSON
```json
{
  "employees": [
    {
      "id": 1,
      "name": "John",
      "department": {
        "name": "Engineering",
        "location": "Building A"
      },
      "skills": ["Java", "Spring", "SQL"]
    },
    {
      "id": 2,
      "name": "Jane",
      "department": {
        "name": "Design",
        "location": "Building B"
      },
      "skills": ["UI/UX", "Photoshop"]
    }
  ],
  "company": "Tech Corp"
}
```

## Output Format

- Nested JSON properties are flattened using dot notation (e.g., `user.profile.age`)
- Arrays are converted to comma-separated values
- Excel sheets are automatically created for arrays in the root object
- Headers are styled with blue background and white text
- Columns are auto-sized for better readability

## Project Structure

```
src/
├── main/
│   ├── java/com/example/jsontoexcel/
│   │   ├── JsonToExcelApplication.java    # Main Spring Boot application
│   │   ├── controller/
│   │   │   └── JsonToExcelController.java # REST controller
│   │   └── service/
│   │       └── JsonToExcelService.java    # Conversion logic
│   └── resources/
│       └── application.properties          # Application configuration
└── pom.xml                                 # Maven dependencies
```

## Technologies Used

- **Spring Boot 3.2.0**: Framework for building REST APIs
- **Apache POI 5.2.5**: Library for Excel file generation
- **Jackson**: JSON processing library
- **Java 17**: Programming language

## License

This project is open source and available for personal and commercial use.

