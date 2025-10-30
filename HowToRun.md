# How to Run - JSON to Excel Converter

This guide provides detailed step-by-step instructions on how to set up, build, and run the JSON to Excel Converter Spring Boot application.

## Prerequisites

Before running the application, ensure you have the following installed:

### 1. Java Development Kit (JDK)
- **Required Version**: JDK 17 or higher
- **Check Installation**:
  ```bash
  java -version
  ```
  You should see output like:
  ```
  java version "17.0.x" or higher
  ```
- **Installation**:
  - Download from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
  - For Windows: Install and set `JAVA_HOME` environment variable
  - For macOS: Use Homebrew: `brew install openjdk@17`
  - For Linux: Use package manager: `sudo apt-get install openjdk-17-jdk`

### 2. Apache Maven
- **Required Version**: Maven 3.6 or higher
- **Check Installation**:
  ```bash
  mvn -version
  ```
  You should see output like:
  ```
  Apache Maven 3.6.x or higher
  ```
- **Installation**:
  - Download from [Apache Maven](https://maven.apache.org/download.cgi)
  - Extract and add to `PATH`
  - For Windows: Add Maven `bin` directory to system PATH
  - For macOS: Use Homebrew: `brew install maven`
  - For Linux: Use package manager: `sudo apt-get install maven`

## Step-by-Step Setup Instructions

### Step 1: Navigate to Project Directory

Open a terminal/command prompt and navigate to the project root directory:

**Windows (PowerShell):**
```powershell
cd C:\learningJava\jsontoexcel\springboot
```

**Windows (Command Prompt):**
```cmd
cd C:\learningJava\jsontoexcel\springboot
```

**macOS/Linux:**
```bash
cd /path/to/jsontoexcel/springboot
```

### Step 2: Verify Project Structure

Ensure you have the following structure:
```
springboot/
├── pom.xml
├── README.md
├── HowToRun.md
├── sample-data.json
└── src/
    └── main/
        ├── java/
        │   └── com/example/jsontoexcel/
        │       ├── JsonToExcelApplication.java
        │       ├── controller/
        │       │   └── JsonToExcelController.java
        │       └── service/
        │           └── JsonToExcelService.java
        └── resources/
            └── application.properties
```

### Step 3: Build the Project

Build the project using Maven. This will download dependencies and compile the code.

**Command:**
```bash
mvn clean install
```

**What this does:**
- `clean`: Removes previous build artifacts
- `install`: Downloads dependencies, compiles code, runs tests, and packages the JAR file

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

**Troubleshooting:**
- If you see "mvn: command not found", ensure Maven is in your PATH
- If you see Java version errors, ensure JDK 17+ is installed
- If dependency download fails, check your internet connection

### Step 4: Run the Application

You have two options to run the application:

#### Option A: Run with Maven (Recommended for Development)

```bash
mvn spring-boot:run
```

**Expected Output:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

...
Started JsonToExcelApplication in X.XXX seconds
```

#### Option B: Run from JAR File

First, build the JAR:
```bash
mvn clean package
```

Then run the JAR:
```bash
java -jar target/json-to-excel-1.0.0.jar
```

### Step 5: Verify Application is Running

The application starts on **port 8080** by default.

**Check if it's running:**

1. **Health Check Endpoint:**
   ```bash
   curl http://localhost:8080/api/health
   ```
   
   Or open in browser: `http://localhost:8080/api/health`
   
   Expected response: `JSON to Excel Converter is running!`

2. **Check Console Output:**
   You should see:
   ```
   Tomcat started on port(s): 8080 (http)
   ```

## Testing the Application

### Test 1: Convert JSON String

**Using cURL:**
```bash
curl -X POST http://localhost:8080/api/convert ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"NYC\"}}" ^
  --output output.xlsx
```

**Using PowerShell:**
```powershell
$json = '{"name":"John","age":30,"address":{"city":"NYC"}}'
Invoke-RestMethod -Uri "http://localhost:8080/api/convert" `
  -Method POST `
  -ContentType "application/json" `
  -Body $json `
  -OutFile "output.xlsx"
```

### Test 2: Convert JSON File

**Using cURL:**
```bash
curl -X POST http://localhost:8080/api/convert/file ^
  -F "file=@sample-data.json" ^
  --output output.xlsx
```

**Using PowerShell:**
```powershell
$filePath = ".\sample-data.json"
$uri = "http://localhost:8080/api/convert/file"

$formData = @{
    file = Get-Item -Path $filePath
}

Invoke-RestMethod -Uri $uri `
  -Method POST `
  -Form $formData `
  -OutFile "output.xlsx"
```

### Test 3: Using Postman or Any REST Client

1. **For JSON String:**
   - Method: `POST`
   - URL: `http://localhost:8080/api/convert`
   - Headers: `Content-Type: application/json`
   - Body (raw JSON):
     ```json
     {
       "name": "John Doe",
       "age": 30,
       "address": {
         "street": "123 Main St",
         "city": "New York"
       }
     }
     ```
   - Click "Send" and save the response as `.xlsx` file

2. **For JSON File:**
   - Method: `POST`
   - URL: `http://localhost:8080/api/convert/file`
   - Body: `form-data`
   - Key: `file` (type: File)
   - Value: Select your JSON file
   - Click "Send" and save the response as `.xlsx` file

## Running on Different Port

If port 8080 is already in use, change it:

1. Edit `src/main/resources/application.properties`
2. Change:
   ```properties
   server.port=8080
   ```
   To:
   ```properties
   server.port=8081
   ```
3. Restart the application

## Stopping the Application

- **If running with Maven**: Press `Ctrl + C` in the terminal
- **If running as JAR**: Press `Ctrl + C` in the terminal
- **If running in background**: Find the process and kill it:
  - Windows: `taskkill /F /IM java.exe`
  - Linux/macOS: `pkill -f json-to-excel`

## Common Issues and Solutions

### Issue 1: Port Already in Use
**Error:** `Port 8080 is already in use`

**Solution:**
- Change port in `application.properties` (see above)
- Or kill the process using port 8080:
  - Windows: `netstat -ano | findstr :8080` then `taskkill /PID <PID> /F`
  - Linux/macOS: `lsof -ti:8080 | xargs kill`

### Issue 2: Maven Build Fails
**Error:** `Dependency resolution failed`

**Solution:**
- Check internet connection
- Clear Maven cache: `mvn dependency:purge-local-repository`
- Rebuild: `mvn clean install -U`

### Issue 3: Java Version Error
**Error:** `Unsupported class file major version`

**Solution:**
- Ensure JDK 17+ is installed
- Check JAVA_HOME: `echo $JAVA_HOME` (Linux/macOS) or `echo %JAVA_HOME%` (Windows)
- Set JAVA_HOME if needed

### Issue 4: Out of Memory
**Error:** `OutOfMemoryError`

**Solution:**
- Increase heap size:
  ```bash
  mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx512m"
  ```
- Or for JAR:
  ```bash
  java -Xmx512m -jar target/json-to-excel-1.0.0.jar
  ```

### Issue 5: File Upload Size Limit
**Error:** `File size exceeds limit`

**Solution:**
- Edit `src/main/resources/application.properties`:
  ```properties
  spring.servlet.multipart.max-file-size=50MB
  spring.servlet.multipart.max-request-size=50MB
  ```

## Development Mode

### Running with Hot Reload (Optional)

If using an IDE like IntelliJ IDEA or Eclipse:
1. Import project as Maven project
2. Run `JsonToExcelApplication.java` directly
3. Changes to code will require restart (or use Spring Boot DevTools)

To enable DevTools (auto-restart):
1. Add to `pom.xml`:
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-devtools</artifactId>
       <scope>runtime</scope>
       <optional>true</optional>
   </dependency>
   ```
2. Rebuild and run

## Next Steps

- Read `README.md` for API documentation and usage examples
- Try converting different JSON structures using `sample-data.json`
- Explore the code in `src/main/java/com/example/jsontoexcel/`
- Customize the Excel formatting in `JsonToExcelService.java`

## Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Apache POI Documentation](https://poi.apache.org/)
- [Jackson JSON Documentation](https://github.com/FasterXML/jackson)

---

**Happy Converting!** 🚀

