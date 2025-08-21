# File Upload & Download API (Spring Boot)

This project provides a simple REST API for uploading and downloading
files using **Spring Boot**.\
It demonstrates best practices such as validation, error handling, and
logging.

------------------------------------------------------------------------

## 🚀 Features

-   Upload files (`.pdf`, `.docx`, `.png`, `.jpg`) up to **5 MB**
-   Save uploaded files locally under `/uploads` directory
-   Generate **download URL** for each uploaded file
-   Secure validation of file type and size
-   Detailed error handling (invalid file type, size exceeded, file not
    found, etc.)
-   Logging with SLF4J / Lombok

------------------------------------------------------------------------

## ⚙️ Technology Stack

-   **Java 17+**
-   **Spring Boot** (Spring Web + Spring MVC)
-   **Maven** (or Gradle)
-   **Lombok** (optional, for logging)
-   **SLF4J** (logging)
-   **Local File System Storage**

------------------------------------------------------------------------

## 🛠️ Setup & Run Locally

1.  **Clone the repository**

    ``` bash
    git clone https://github.com/your-username/file-api.git
    cd file-api
    ```

2.  **Build the project**

    ``` bash
    mvn clean install
    ```

3.  **Run the Spring Boot application**

    ``` bash
    mvn spring-boot:run
    ```

    The application will start on <http://localhost:8080>.

4.  **Uploads Directory**\
    A folder named `/uploads` will be created in the project root to
    store uploaded files.

------------------------------------------------------------------------

## 📡 API Endpoints

### 1. File Upload

-   **Endpoint:** `POST /api/files/upload`\
-   **Accepts:** Multipart file (`file` parameter in form-data)\
-   **Validations:**
    -   Allowed types: `.pdf`, `.docx`, `.png`, `.jpg`\
    -   Max size: 5 MB

#### Example using `curl`

``` bash
curl -X POST http://localhost:8080/api/files/upload   -F "file=@/path/to/sample.pdf"
```

#### Example Success Response

``` json
{
  "fileName": "sample_20250820_223010.pdf",
  "downloadUrl": "http://localhost:8080/api/files/download/sample_20250820_223010.pdf",
  "fileType": "application/pdf",
  "fileSize": "120.45 KB",
  "message": "File uploaded successfully at 2025-08-20T22:30:10.123"
}
```

#### Example Error Response (Invalid file type)

``` json
{
  "fileName": null,
  "downloadUrl": null,
  "fileType": null,
  "fileSize": null,
  "message": "Invalid file type. Only PDF, DOCX, PNG, JPG are allowed."
}
```

------------------------------------------------------------------------

### 2. File Download

-   **Endpoint:** `GET /api/files/download/{filename}`\
-   **Retrieves:** The file from `/uploads` directory\
-   **Returns:** File as downloadable resource

#### Example using `curl`

``` bash
curl -X GET http://localhost:8080/api/files/download/sample_20250820_223010.pdf -o downloaded.pdf
```

#### Example Error (File Not Found)

``` json
{
  "status": 404,
  "error": "File not found"
}
```

------------------------------------------------------------------------

## 🧪 Testing with Postman

1.  Open Postman.
2.  Create a **POST request** to
    `http://localhost:8080/api/files/upload`.
3.  In **Body \> form-data**, add a key `file` of type **File** and
    choose a file.
4.  Hit **Send** → You should get a JSON response with download URL.
5.  Use that URL in a **GET request** to download the file.

------------------------------------------------------------------------

## ⚠️ Error Handling

-   `400 BAD REQUEST` → Invalid file type or size exceeded.
-   `404 NOT FOUND` → File not found in `/uploads` directory.
-   `500 INTERNAL SERVER ERROR` → Unexpected server issues.

------------------------------------------------------------------------

## ✅ Example Validations

-   File extension + MIME type checked
-   Max size enforced (5 MB)
-   Duplicate files handled (by renaming with timestamp)

------------------------------------------------------------------------

## 📚 Notes

-   This project stores files **locally** (no database or cloud
    integration).
-   Extendable to AWS S3, Azure Blob, or DB storage if needed.
-   Requires **Java 17+** installed.

------------------------------------------------------------------------
