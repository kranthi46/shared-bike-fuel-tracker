<div align="center">

# ⛽ Shared Bike Fuel Tracker

### AI-Powered Shared Vehicle Fuel Expense Management System

A full-stack web application designed to simplify shared bike fuel expense management through transparent contributions, multi-member approvals, intelligent receipt scanning, duplicate detection and AI-powered financial insights.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.7-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Gemini](https://img.shields.io/badge/Google_Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white)
![Cloudinary](https://img.shields.io/badge/Cloudinary-3448C5?style=for-the-badge&logo=cloudinary&logoColor=white)
![Cloudflare](https://img.shields.io/badge/Cloudflare-F38020?style=for-the-badge&logo=cloudflare&logoColor=white)
![Render](https://img.shields.io/badge/Render-000000?style=for-the-badge&logo=render&logoColor=white)

**Track Together • Approve Together • Ride Together**

</div>

---

## 📌 Table of Contents

- [Project Overview](#-project-overview)
- [Problem Statement](#-problem-statement)
- [Project Objectives](#-project-objectives)
- [Key Features](#-key-features)
- [AI-Powered Features](#-ai-powered-features)
- [Technology Stack](#-technology-stack)
- [System Architecture](#-system-architecture)
- [Application Workflow](#-application-workflow)
- [User Roles and Permissions](#-user-roles-and-permissions)
- [Database Structure](#-database-structure)
- [Project Structure](#-project-structure)
- [Installation and Setup](#-installation-and-setup)
- [REST API Documentation](#-rest-api-documentation)
- [Security Features](#-security-features)
- [Testing](#-testing)
- [Deployment](#-deployment)
- [Future Enhancements](#-future-enhancements)
- [Author](#-author)

---

## 📖 Project Overview

Shared Bike Fuel Tracker is a full-stack web application developed to manage fuel expenses among multiple individuals sharing a single vehicle.

The application provides a centralized platform where members can record fuel purchases, upload payment receipts, approve expenses, monitor individual contributions and determine whose turn it is to refill petrol.

The project integrates Artificial Intelligence (AI), Optical Character Recognition (OCR), Firebase Authentication, cloud-based storage and automated email notifications to improve transparency, convenience and accountability.

The system also provides an AI-powered chatbot that answers questions using actual application data and generates monthly spending insights with downloadable PDF reports.

The application supports multiple members, individual authentication and role-based administrative controls.

---

## ❗ Problem Statement

When multiple individuals share a bike, managing fuel expenses manually can become difficult.

Common problems include:

- Forgetting who paid for the previous fuel refill.
- Unequal fuel expenditure among members.
- Difficulty tracking individual contributions.
- Lack of payment verification.
- Duplicate payment receipt submissions.
- Manual calculation of monthly expenses.
- Limited visibility into historical transactions.
- Disagreements regarding the next fuel refill.
- Difficulty maintaining accurate financial records.

Shared Bike Fuel Tracker addresses these problems through a centralized, approval-based expense management system.

---

## 🎯 Project Objectives

- Automate shared fuel expense management.
- Maintain transparency among all members.
- Provide individual user authentication.
- Implement multi-member expense approval.
- Reduce incorrect and duplicate receipt submissions.
- Automatically extract payment details using OCR.
- Generate AI-powered financial insights.
- Maintain historical expense records.
- Provide intelligent refill recommendations.
- Deliver a responsive and user-friendly interface.
- Support cloud-based application deployment.

---

## 🚀 Key Features

### 🔐 1. Authentication and Authorization

- Individual user registration.
- Secure email and password authentication.
- Firebase Authentication integration.
- Email verification.
- Role-based access control.
- Active membership verification.
- Secure logout functionality.
- Firebase ID token validation.

### 👥 2. Membership Management

- Membership request submission.
- Administrator approval and rejection.
- New member registration.
- Member status management.
- Member suspension.
- Administrative access control.
- Support for multiple members.

### ⛽ 3. Fuel Expense Management

Members can record fuel purchases with the following details:

| Field | Description |
|---|---|
| Amount | Total fuel expenditure in INR |
| Receipt | UPI payment screenshot |
| Litres | Quantity of fuel purchased |
| Price per litre | Fuel price per litre |
| Station | Petrol station name |
| Purchase date | Date of fuel purchase |
| Description | Additional transaction information |
| Submitted by | Authenticated member |

Additional functionality includes:

- Input validation.
- Receipt image validation.
- Cloud-based receipt storage.
- Automatic expense status assignment.
- Individual contribution tracking.

### ✅ 4. Multi-Member Approval System

Every submitted expense requires approval from all other required active members.

- Members cannot approve their own expenses.
- Each reviewer can record only one decision.
- Expenses remain pending until all required approvals are received.
- Rejection requires a valid reason.
- Only fully approved expenses contribute to confirmed totals.

| Status | Description |
|---|---|
| 🟡 PENDING | Waiting for member approvals |
| 🟠 PARTIALLY APPROVED | Some approvals received, remaining approvals pending |
| 🟢 APPROVED | All required approvals completed |
| 🔴 REJECTED | Rejected by a reviewer |

Partial approval is represented internally through the pending status and approval count.

### 📊 5. Interactive Dashboard

The dashboard provides a consolidated overview of fuel expenditure.

- Total confirmed expenditure.
- Individual member contributions.
- Total recorded fuel quantity.
- Monthly expenditure analysis.
- Pending expense count.
- Approved expense count.
- Rejected expense count.
- Member-wise contribution progress bars.
- Next refill recommendation.
- AI-generated monthly insights.

### 🔄 6. Intelligent Refill Recommendations

The application supports a contribution-based refill recommendation system.

When the LOWEST contribution rule is enabled, the application recommends the active member with the lowest confirmed contribution.

#### Example

| Member | Contribution |
|---|---:|
| Member A | ₹1,500 |
| Member B | ₹1,200 |
| Member C | ₹900 |

**Recommended next refill member:** Member C

This helps members maintain more balanced fuel contributions.

### 📜 7. Expense History

- View previously submitted expenses.
- Search by member name.
- Search by petrol station.
- Search by amount.
- Filter expenses by month.
- Filter by approval status.
- View uploaded receipts.
- Review approval and rejection details.

### 📧 8. Email Notifications

The application integrates the Brevo API for automated email notifications.

Notifications are generated for events such as:

- New fuel expense submissions.
- Pending approval requests.
- Membership requests.
- Expense approvals.
- Expense rejections.
- Relevant administrative updates.

Spring scheduling processes queued email notifications and supports retry handling.

### 🗂️ 9. Dashboard Archive

Administrators can archive existing dashboard records while preserving historical information.

- Clear the current dashboard.
- Preserve previous expense records.
- Maintain historical receipts.
- Exclude archived expenses from current calculations.
- Prevent accidental clearing through confirmation.
- Preserve membership and vehicle settings.

### 🛡️ 10. Administrator Dashboard

The administrator can:

- Manage membership requests.
- Approve or reject new members.
- Suspend members.
- Manage vehicle information.
- Configure refill recommendation rules.
- Monitor fuel expenditure.
- Archive dashboard records.
- Review member contributions.

---

## 🤖 AI-Powered Features

The application integrates Google Gemini AI, Tesseract.js OCR and image fingerprinting techniques to provide intelligent expense management functionality.

### 💬 1. Fuel AI — Intelligent Chatbot

Fuel AI is an integrated conversational assistant powered by Google Gemini.

The chatbot retrieves authorized application statistics through the Spring Boot backend and generates natural language answers.

#### Supported Questions

- How much did we spend on petrol this month?
- Who contributed the most?
- How much have I contributed?
- Whose turn is it to refill petrol?
- How many expenses are pending?
- What is our total confirmed expenditure?
- How many litres of petrol have we purchased?
- Compare this month's expenditure with last month.

#### Example Conversation

**User**

> What is our total confirmed fuel expenditure and total litres purchased?

**Fuel AI**

> Your total confirmed fuel expenditure is ₹220.00, and the total recorded fuel quantity is 2 litres.

#### Chatbot Features

- Floating chatbot interface.
- Suggested questions.
- AI-generated responses.
- Loading animation.
- Clear chat functionality.
- Minimizable chat window.
- Automatic Firebase authentication.
- Mobile-responsive interface.
- Error handling and retry functionality.

The backend calculates financial statistics before sending the relevant information to Gemini.

The chatbot has read-only functionality and cannot approve, reject, delete or modify expenses.

---

### 📸 2. Automatic UPI Receipt Scanning

The application uses Tesseract.js to extract payment information from uploaded UPI screenshots.

Supported screenshot sources include:

- PhonePe
- Google Pay
- Paytm
- Other compatible UPI payment applications

#### Automatically Extracted Information

| Information | Support |
|---|---|
| Payment amount | Automatic detection |
| Transaction date | Automatic detection |
| Fuel quantity | Manual entry |
| Price per litre | Manual entry |
| Petrol station | Manual entry |

#### OCR Processing Features

- Client-side image processing.
- Text recognition.
- Payment amount extraction.
- Transaction date extraction.
- Indian currency format handling.
- Additional image processing for dark-themed receipts.
- PhonePe receipt header recognition.
- Manual correction of detected values.
- Warning messages for potentially unsuccessful payments.

#### Supported Image Formats

| Format | Supported |
|---|---|
| JPEG | Yes |
| JPG | Yes |
| PNG | Yes |
| Maximum file size | 5 MB |

OCR processing takes place within the browser. Users can review and correct extracted information before submitting the expense.

Recognition accuracy depends on screenshot quality, resolution and payment application layout.

---

### 🔍 3. Duplicate Receipt Detection

The application implements multiple techniques to reduce duplicate receipt submissions.

#### SHA-256 Fingerprinting

- Generates a fingerprint from the normalized receipt image.
- Compares it with previously indexed receipts.
- Detects identical receipt submissions.
- Prevents reuse of pending and approved receipts.

#### Perceptual Hashing

- Generates a visual fingerprint of the receipt.
- Compares visually similar payment screenshots.
- Helps identify potentially resized or compressed duplicates.
- Generates reviewer warnings when matching expenses are detected.

#### Firestore Transaction Management

- Reserves receipt fingerprints before uploading.
- Helps prevent simultaneous duplicate submissions.
- Supports corrected submissions after rejection.

| Scenario | System Behaviour |
|---|---|
| Identical pending receipt | Blocked |
| Identical approved receipt | Blocked |
| Same receipt submitted by another member | Blocked |
| Previously rejected receipt | Resubmission allowed |
| Visually similar receipt | Possible duplicate warning |
| Different receipts with the same amount | Allowed |

Perceptual matching is approximate. Reviewers should verify transaction references when a duplicate warning appears.

Receipt fingerprinting applies to indexed submissions made after this feature was introduced.

---

### 📈 4. AI Monthly Insights

The application provides monthly expense analytics integrated with Google Gemini.

Users can select a month and generate personalized group spending insights.

#### Available Analytics

- Monthly approved expenditure.
- Previous month expenditure.
- Percentage increase or decrease.
- Total number of refills.
- Average expenditure per refill.
- Total recorded fuel quantity.
- Individual member contributions.
- Highest and lowest contributors.
- Current next refill recommendation.
- AI-generated spending observations.
- Fuel-saving recommendations.

#### Example Monthly Report

| Metric | Value |
|---|---:|
| Total expenditure | ₹2,400 |
| Previous month expenditure | ₹2,000 |
| Spending increase | 20% |
| Total refills | 6 |
| Average refill expense | ₹400 |
| Recorded fuel quantity | 22 litres |
| Member A contribution | ₹1,400 |
| Member B contribution | ₹1,000 |

*The above values are illustrative.*

AI insights are generated on demand to reduce unnecessary API requests and conserve API usage quotas.

---

### 📄 5. PDF Report Generation

The application supports downloadable monthly reports using jsPDF.

Generated reports include:

- Selected month and year.
- Total approved expenditure.
- Previous month comparison.
- Individual member contributions.
- Total recorded fuel quantity.
- Average refill expenditure.
- Current refill recommendation.
- Optional AI-generated insights.
- Report generation date.

PDF reports are generated directly in the browser and can be downloaded without generating AI commentary.

---

## 🛠️ Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| React.js 19 | Component-based user interface |
| Vite | Development server and production build |
| JavaScript | Client-side application logic |
| HTML5 | Application structure |
| CSS3 | Responsive styling |
| Fetch API | Backend communication |
| Tesseract.js | Optical Character Recognition |
| jsPDF | PDF report generation |

### Backend

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming language |
| Spring Boot 3.5.7 | Application framework |
| Spring Web | REST API development |
| Spring Scheduling | Background notification processing |
| Java HttpClient | External API communication |
| Jackson | JSON serialization and deserialization |
| Maven | Dependency management |
| JUnit 5 | Unit testing |

### Database and Authentication

| Technology | Purpose |
|---|---|
| Firebase Authentication | User authentication |
| Firebase Admin SDK | Backend Firebase integration |
| Cloud Firestore | NoSQL cloud database |
| Firestore Transactions | Consistent approval and receipt operations |

### Artificial Intelligence and Image Processing

| Technology | Purpose |
|---|---|
| Google Gemini API | Conversational AI and monthly insights |
| Tesseract.js | Receipt text extraction |
| SHA-256 | Exact receipt fingerprinting |
| Perceptual Hashing | Visual similarity detection |
| Java ImageIO | Image validation and normalization |

### Cloud Services and Deployment

| Platform | Purpose |
|---|---|
| Cloudflare Pages | Frontend hosting |
| Render | Spring Boot backend hosting |
| Cloudinary | Authenticated receipt image storage |
| Brevo | Transactional email notifications |
| Firebase | Authentication and database |
| GitHub | Version control and source code management |
| Docker | Backend containerization |

### Development Tools

- Visual Studio Code
- Postman
- Git
- GitHub
- Maven
- npm
- Firebase Console
- Google AI Studio
- Chrome Developer Tools

---

## 🏗️ System Architecture

The application follows a client-server architecture with a React frontend, Spring Boot REST backend and cloud-based external services.

```mermaid
flowchart TD
    A[User / Administrator] --> B[React Frontend]

    B --> C[Firebase Authentication]
    B --> D[Spring Boot REST API]
    B --> E[Tesseract.js OCR]
    B --> F[jsPDF Report Generator]

    D --> G[Firebase Admin SDK]
    D --> H[Cloudinary]
    D --> I[Brevo Email API]
    D --> J[Google Gemini API]
    D --> K[Receipt Fingerprinting]

    G --> L[Cloud Firestore]
    K --> L
```

### Architecture Components

| Component | Responsibility |
|---|---|
| Presentation Layer | User interface and interactions |
| API Layer | REST endpoints and request processing |
| Business Logic Layer | Expense validation and approval rules |
| Authentication Layer | Identity verification and access control |
| Data Layer | Firestore document storage |
| AI Layer | Chatbot and monthly insights |
| Image Processing Layer | OCR and duplicate detection |
| Notification Layer | Automated email notifications |

---

## 🔄 Application Workflow

### User Registration Workflow

```mermaid
flowchart TD
    A[Create Account] --> B[Firebase Authentication]
    B --> C[Email Verification]
    C --> D[Submit Membership Request]
    D --> E{Admin Decision}

    E -->|Approved| F[Active Membership]
    E -->|Rejected| G[Request Rejected]

    F --> H[Access Dashboard]
```

### Fuel Expense Approval Workflow

```mermaid
flowchart TD
    A[Upload UPI Receipt] --> B[OCR Processing]
    B --> C[Extract Amount and Date]
    C --> D[Review and Complete Form]
    D --> E{Duplicate Receipt}

    E -->|Exact Duplicate| F[Block Submission]
    E -->|Valid Submission| G[Save Pending Expense]

    G --> H[Notify Other Members]
    H --> I{Review Decision}

    I -->|All Approved| J[Update Confirmed Dashboard]
    I -->|Rejected| K[Record Rejection Reason]
    I -->|Waiting for Others| L[Remain Pending]

    L --> I
    K --> M[Allow Corrected Submission]
```

### AI Chatbot Workflow

```mermaid
sequenceDiagram
    participant U as User
    participant R as React
    participant S as Spring Boot
    participant F as Firestore
    participant G as Gemini AI

    U->>R: Ask a question
    R->>S: Send question and Firebase token
    S->>S: Verify authentication and membership
    S->>F: Retrieve authorized expense data
    F-->>S: Return expense records
    S->>S: Calculate financial statistics
    S->>G: Send question and relevant statistics
    G-->>S: Generate response
    S-->>R: Return AI answer
    R-->>U: Display response
```

---

## 👤 User Roles and Permissions

The application supports two primary user roles.

### Administrator

The administrator manages the shared vehicle, membership requests and application-level settings.

### Member

Members can submit expenses, review other members' submissions and access authorized dashboard information.

| Feature | Administrator | Member |
|---|:---:|:---:|
| Login | ✅ | ✅ |
| View dashboard | ✅ | ✅ |
| Add fuel expenses | ✅ | ✅ |
| Upload payment receipts | ✅ | ✅ |
| Approve assigned expenses | ✅ | ✅ |
| Reject assigned expenses | ✅ | ✅ |
| Approve own expense | ❌ | ❌ |
| View transaction history | ✅ | ✅ |
| View contributions | ✅ | ✅ |
| Access AI chatbot | ✅ | ✅ |
| Scan UPI receipts | ✅ | ✅ |
| Generate AI insights | ✅ | ✅ |
| Download PDF reports | ✅ | ✅ |
| Manage membership requests | ✅ | ❌ |
| Suspend members | ✅ | ❌ |
| Manage vehicle settings | ✅ | ❌ |
| Configure refill rules | ✅ | ❌ |
| Clear and archive dashboard | ✅ | ❌ |

---

## 🗄️ Database Structure

The application uses Google Cloud Firestore as its NoSQL database.

### Main Collections

| Collection | Description |
|---|---|
| `users` | User profiles, roles and membership status |
| `membership_requests` | Membership approval requests |
| `bikes` | Vehicle information and refill rules |
| `expenses` | Fuel expense records |
| `expense_approvals` | Individual approval decisions |
| `notifications` | User notifications and email queue |
| `receiptFingerprints` | Duplicate receipt detection records |

### Users Collection

```json
{
  "userId": "user_001",
  "name": "Member A",
  "email": "member@example.com",
  "role": "MEMBER",
  "status": "ACTIVE",
  "createdAt": "2026-12-01T10:00:00Z"
}
```

### Expenses Collection

```json
{
  "expenseId": "expense_001",
  "submittedBy": "user_001",
  "paise": 50000,
  "litres": 5,
  "pricePaise": 10000,
  "station": "Example Fuel Station",
  "date": "2026-12-15",
  "description": "Regular petrol refill",
  "image": "fuel/expense_001",
  "status": "PENDING",
  "approvedCount": 0,
  "requiredApproverIds": [
    "user_002"
  ],
  "possibleDuplicate": false,
  "createdAt": "2026-12-15T10:00:00Z"
}
```

### Expense Approvals Collection

```json
{
  "expenseId": "expense_001",
  "approverId": "user_002",
  "status": "APPROVED",
  "reason": "",
  "decidedAt": "2026-12-15T11:00:00Z"
}
```

### Notifications Collection

```json
{
  "userId": "user_002",
  "message": "New fuel receipt awaiting your approval",
  "target": "expense_001",
  "mail": "WAITING",
  "attempts": 0,
  "createdAt": "2026-12-15T10:00:00Z"
}
```

### Receipt Fingerprints Collection

```json
{
  "expenseId": "expense_001",
  "paise": 50000,
  "date": "2026-12-15",
  "visual": 123456789
}
```

The exact receipt fingerprint is used as the document identifier.

> All monetary values are stored as integer paise to reduce floating-point rounding errors during financial calculations.

---

## 📂 Project Structure

```text
shared-bike-fuel-tracker/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/
│   │   │   │       └── fueltracker/
│   │   │   │           ├── Fuel.java
│   │   │   │           ├── Rules.java
│   │   │   │           ├── Services.java
│   │   │   │           ├── AiController.java
│   │   │   │           ├── AiService.java
│   │   │   │           ├── ReceiptService.java
│   │   │   │           └── InsightsService.java
│   │   │   │
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   │
│   │   └── test/
│   │
│   ├── Dockerfile
│   ├── pom.xml
│   ├── start.example.ps1
│   └── start.local.ps1          # Local only
│
├── frontend/
│   ├── public/
│   │   └── upi-ocr/             # Automatically generated
│   │
│   ├── src/
│   │   ├── main.jsx
│   │   ├── FuelChat.jsx
│   │   ├── MonthlyInsights.jsx
│   │   ├── UpiReceipt.jsx
│   │   ├── saveReport.js
│   │   ├── upi.mjs
│   │   ├── chat.css
│   │   └── style.css
│   │
│   ├── .env.example
│   ├── .env.local               # Local only
│   ├── index.html
│   ├── ocr-assets.mjs
│   ├── upi-test.mjs
│   ├── package.json
│   └── package-lock.json
│
├── .gitignore
├── firestore.rules
└── README.md
```

### Backend File Responsibilities

| File | Responsibility |
|---|---|
| `Fuel.java` | Application entry point, REST APIs and Firestore operations |
| `Rules.java` | Business rules and validation |
| `Services.java` | Cloudinary integration, image processing and email services |
| `AiController.java` | AI chatbot REST API and authorized data preparation |
| `AiService.java` | Google Gemini API integration |
| `ReceiptService.java` | Receipt fingerprinting and similarity detection |
| `InsightsService.java` | Monthly expense analysis and AI insights |

### Frontend File Responsibilities

| File | Responsibility |
|---|---|
| `main.jsx` | Main application and dashboard |
| `FuelChat.jsx` | AI chatbot interface |
| `MonthlyInsights.jsx` | Monthly analytics and insights |
| `UpiReceipt.jsx` | Receipt scanning interface |
| `upi.mjs` | Payment text parsing |
| `saveReport.js` | PDF report generation |
| `ocr-assets.mjs` | OCR asset preparation |
| `upi-test.mjs` | OCR parsing tests |
| `style.css` | Application styling |
| `chat.css` | Chatbot styling |

---

## ⚙️ Installation and Setup

### Prerequisites

Ensure the following tools are installed.

| Software | Recommended Version |
|---|---|
| Java JDK | 17 |
| Maven | 3.9+ |
| Node.js | 22 |
| npm | Compatible with Node.js |
| Git | Recent stable version |
| VS Code | Latest stable version |

### Required External Services

- Firebase
- Cloud Firestore
- Google AI Studio
- Cloudinary
- Brevo

---

### Step 1 — Clone the Repository

```bash
git clone https://github.com/kranthi46/shared-bike-fuel-tracker.git
```

```bash
cd shared-bike-fuel-tracker
```

---

### Step 2 — Configure Firebase

1. Open [Firebase Console](https://console.firebase.google.com/).
2. Create a Firebase project.
3. Register a web application.
4. Enable Email/Password Authentication.
5. Create a Cloud Firestore database.
6. Configure authorized domains.
7. Review and deploy the Firestore security rules.
8. Generate Firebase Admin SDK service account credentials.
9. Store the service account JSON file outside the repository.
10. Create an administrator account and copy its Firebase UID.

---

### Step 3 — Configure External Services

| Service | Required Configuration |
|---|---|
| [Google AI Studio](https://aistudio.google.com/apikey) | Gemini API key |
| [Cloudinary](https://cloudinary.com/) | Cloudinary connection URL |
| [Brevo](https://www.brevo.com/) | API key and verified sender email |
| [Firebase](https://console.firebase.google.com/) | Authentication and service account credentials |

---

### Step 4 — Backend Configuration

Navigate to the backend directory.

```bash
cd backend
```

Create a local file named `start.local.ps1`.

```powershell
$ErrorActionPreference = "Stop"

Set-Location $PSScriptRoot

$env:GOOGLE_APPLICATION_CREDENTIALS = "C:\Secrets\fuel.json"

$env:ADMIN_UID = "YOUR_FIREBASE_ADMIN_UID"

$env:CLOUDINARY_URL = "cloudinary://API_KEY:API_SECRET@CLOUD_NAME"

$env:BREVO_KEY = "YOUR_BREVO_API_KEY"

$env:BREVO_SENDER = "your-email@example.com"

$env:FRONTEND_URL = "http://localhost:5173"

$env:GEMINI_API_KEY = "YOUR_GEMINI_API_KEY"

$env:GEMINI_MODEL = "gemini-3.5-flash-lite"

mvn clean test

if ($LASTEXITCODE -eq 0) {
    mvn spring-boot:run
}
```

Replace the placeholder values with your own credentials.

### Application Properties

File location:

`backend/src/main/resources/application.properties`

```properties
server.port=${PORT:8082}

spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=6MB
spring.servlet.multipart.file-size-threshold=6MB

gemini.api.key=${GEMINI_API_KEY:}
gemini.model=${GEMINI_MODEL:gemini-3.5-flash-lite}
```

Use a Gemini model supported by your Google AI project.

### Start the Backend

```powershell
.\start.local.ps1
```

The backend runs on:

```text
http://localhost:8082
```

---

### Step 5 — Frontend Configuration

Open a new terminal from the project root.

```bash
cd frontend
```

Install the required dependencies.

```bash
npm ci
```

Create a `.env.local` file inside the frontend directory.

```env
VITE_API=http://localhost:8082/api

VITE_FIREBASE_KEY=YOUR_FIREBASE_WEB_API_KEY

VITE_FIREBASE_DOMAIN=YOUR_PROJECT.firebaseapp.com

VITE_FIREBASE_PROJECT=YOUR_FIREBASE_PROJECT_ID
```

### Start the Frontend

```bash
npm run dev
```

The application runs on:

```text
http://localhost:5173
```

Open the following URL in your browser:

[http://localhost:5173](http://localhost:5173)

---

### Step 6 — Initial Administrator Setup

1. Log in using the account matching the configured administrator UID.
2. Verify the registered email address.
3. Complete the administrator profile.
4. Configure the shared bike information.
5. Allow additional members to request membership.
6. Approve membership requests through the administrator dashboard.

At least two active members are required to submit and approve fuel expenses.

---

## 🔌 REST API Documentation

### Base URL

```text
http://localhost:8082/api
```

### Authentication

Protected endpoints require a valid Firebase ID token.

```http
Authorization: Bearer YOUR_FIREBASE_ID_TOKEN
```

Use the appropriate content type for each request.

### Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register user profile |
| GET | `/auth/me` | Retrieve authenticated user details |

### Expense Management APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/expenses` | Retrieve fuel expenses |
| GET | `/expenses/pending` | Retrieve pending expenses |
| GET | `/expenses/{key}` | Retrieve an individual expense |
| POST | `/expenses` | Submit a new fuel expense |
| POST | `/expenses/{key}/approve` | Approve an expense |
| POST | `/expenses/{key}/reject` | Reject an expense |
| GET | `/expenses/{key}/receipt` | Retrieve a payment receipt |

### Dashboard APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/dashboard/summary` | Retrieve dashboard statistics |
| GET | `/contributions` | Retrieve member contributions |
| GET | `/members` | Retrieve active members |
| GET | `/notifications` | Retrieve user notifications |

### Administrator APIs

| Method | Endpoint | Description |
|---|---|---|
| PUT | `/admin/membership-requests/{uid}/{action}` | Manage membership requests |
| PUT | `/admin/bike` | Update bike settings |
| POST | `/admin/dashboard/clear` | Archive dashboard records |

### Artificial Intelligence APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/ai/chat` | Generate chatbot responses |
| POST | `/ai/insights` | Generate monthly AI insights |

---

### Example 1 — AI Chatbot API

**Method:** POST

**Endpoint:**

```text
http://localhost:8082/api/ai/chat
```

**Request Body**

```json
{
  "question": "How much did we spend on petrol?"
}
```

**Example Response**

```json
{
  "question": "How much did we spend on petrol?",
  "answer": "Your total confirmed fuel expenditure is INR 220.00."
}
```

---

### Example 2 — Monthly AI Insights API

**Method:** POST

**Endpoint:**

```text
http://localhost:8082/api/ai/insights
```

**Request Body**

```json
{
  "month": "2026-12"
}
```

**Example Response**

```json
{
  "answer": "Your approved fuel expenditure increased by 20% compared with the previous month. Recording odometer readings could help you monitor fuel efficiency."
}
```

---

### Example 3 — Submit Fuel Expense

**Method:** POST

**Endpoint:**

```text
http://localhost:8082/api/expenses
```

**Content Type:** `multipart/form-data`

| Key | Example Value |
|---|---|
| amount | 500 |
| receipt | payment.jpeg |
| litres | 5 |
| price | 100 |
| station | Example Fuel Station |
| date | 2026-12-15 |
| description | Regular fuel refill |

**Example Response**

```json
{
  "expenseId": "expense_001"
}
```

---

## 🔒 Security Features

The application implements multiple security and validation mechanisms.

- Firebase Authentication.
- Firebase ID token verification.
- Email verification.
- Role-based authorization.
- Active membership validation.
- Administrator-only operations.
- Prevention of self-approval.
- Prevention of repeated approval decisions.
- Firestore transaction-based operations.
- Receipt image format validation.
- Receipt file size restrictions.
- Image dimension validation.
- Authenticated Cloudinary image storage.
- SHA-256 receipt fingerprinting.
- Environment-based credential management.
- Backend-controlled Gemini API access.
- Configurable CORS restrictions.
- Administrative audit logging.
- Dashboard clearing confirmation.

### Sensitive File Protection

The following files and directories should be excluded from Git.

```gitignore
# Dependencies
node_modules/

# Build directories
dist/
target/

# Environment variables
.env
.env.local
.env.*.local

# Backend credentials
start.local.ps1
fuel.json
serviceAccountKey.json

# Generated OCR assets
frontend/public/upi-ocr/
```

> Never commit private API keys, Firebase service account credentials or production secrets to GitHub.

> Credentials exposed through screenshots, logs or public repositories should be rotated.

### Data Privacy

- Firebase authentication tokens are verified by the backend.
- Gemini API credentials remain on the server.
- Receipt OCR is processed locally in the browser.
- Ordinary chatbot requests use authorized application statistics and member names.
- Monthly AI insights use aggregate expense statistics.
- Receipt images are stored through authenticated Cloudinary uploads.
- Generated PDF reports may contain member contribution information.

---

## 🧪 Testing

### Backend Unit Testing

The backend uses JUnit 5.

Run the following command inside the backend directory.

```bash
mvn clean test
```

### Frontend OCR Testing

Run the following command inside the frontend directory.

```bash
node upi-test.mjs
```

### Production Build Testing

```bash
npm run build
```

### Dependency Audit

```bash
npm audit
```

Review dependency advisories and test updates before production deployment.

### Functional Testing

The following functionality can be verified through manual and API testing.

| Test Scenario | Expected Result |
|---|---|
| Valid user login | User authentication succeeds |
| Invalid credentials | Access denied |
| Unverified email | Verification required |
| Pending membership | Dashboard access restricted |
| New expense submission | Pending expense created |
| Self-approval attempt | Request rejected |
| All required approvals | Expense confirmed |
| Expense rejection | Rejection reason recorded |
| Duplicate receipt submission | Submission blocked |
| Receipt OCR | Available payment details extracted |
| AI chatbot | Relevant application-based response |
| Monthly AI insights | Monthly spending analysis generated |
| PDF generation | Report downloaded |
| Dashboard archive | Historical records preserved |

### API Testing Tools

- Postman
- Chrome Developer Tools
- JUnit
- Node.js assertion tests

Use a separate test environment when verifying submissions, approval workflows and email notifications.

---

## ☁️ Deployment

The application uses separate frontend and backend hosting environments.

### Deployment Architecture

```mermaid
flowchart TD
    A[GitHub Repository] --> B[Cloudflare Pages]
    A --> C[Render]

    B --> D[React Application]
    C --> E[Spring Boot Application]

    D -->|HTTPS REST API| E

    E --> F[Firebase Firestore]
    E --> G[Cloudinary]
    E --> H[Google Gemini]
    E --> I[Brevo]
```

### Frontend Deployment — Cloudflare Pages

| Configuration | Value |
|---|---|
| Framework | React with Vite |
| Root directory | `frontend` |
| Build command | `npm run build` |
| Output directory | `dist` |
| Production branch | `main` |

#### Frontend Environment Variables

```env
VITE_API=https://your-backend.onrender.com/api

VITE_FIREBASE_KEY=YOUR_FIREBASE_WEB_API_KEY

VITE_FIREBASE_DOMAIN=YOUR_PROJECT.firebaseapp.com

VITE_FIREBASE_PROJECT=YOUR_FIREBASE_PROJECT_ID
```

The OCR assets are automatically prepared through the prebuild script.

### Backend Deployment — Render

| Configuration | Value |
|---|---|
| Runtime | Docker |
| Root directory | `backend` |
| Dockerfile | `Dockerfile` |
| Production branch | `main` |
| Port | Provided through `PORT` |

#### Backend Environment Variables

| Variable | Purpose |
|---|---|
| `GOOGLE_APPLICATION_CREDENTIALS` | Firebase service account file path |
| `ADMIN_UID` | Administrator Firebase UID |
| `CLOUDINARY_URL` | Cloudinary configuration |
| `BREVO_KEY` | Email API authentication |
| `BREVO_SENDER` | Verified sender email |
| `FRONTEND_URL` | Allowed frontend origin |
| `GEMINI_API_KEY` | Gemini API authentication |
| `GEMINI_MODEL` | Selected Gemini model |

Configure Firebase Admin credentials through a protected secret file or supported credential mechanism.

Set `FRONTEND_URL` to the exact production frontend origin without a trailing slash.

### Production Build

```bash
npm run build
```

```bash
mvn clean package
```

### Continuous Deployment

When Git-based automatic deployments are enabled, pushing changes to the configured production branch can trigger new frontend and backend builds.

```bash
git add .
git commit -m "Update Shared Bike Fuel Tracker"
git push origin main
```

Review staged changes before committing to ensure that private credentials and generated files are excluded.

---

## 📋 Project Development Roadmap

### Phase 1 — Core Application

- [x] Firebase Authentication
- [x] User registration
- [x] Email verification
- [x] Membership management
- [x] Administrator dashboard
- [x] Fuel expense submission
- [x] Payment receipt uploads
- [x] Multi-member approval system
- [x] Email notifications
- [x] Contribution tracking
- [x] Expense history
- [x] Dashboard archiving
- [x] Refill recommendations

### Phase 2 — Artificial Intelligence Integration

- [x] Gemini API integration
- [x] AI-powered chatbot
- [x] Automatic UPI receipt scanning
- [x] Payment amount extraction
- [x] Transaction date extraction
- [x] Duplicate receipt detection
- [x] Perceptual image hashing
- [x] AI monthly insights
- [x] Monthly expenditure comparison
- [x] Month selection
- [x] Downloadable PDF reports

### Phase 3 — Mobile Experience

- [ ] Progressive Web App (PWA)
- [ ] Mobile application installation
- [ ] Push notifications
- [ ] Offline expense entry
- [ ] Offline synchronization
- [ ] Mobile navigation improvements
- [ ] Application icon and splash screen

---

## 🔮 Future Enhancements

### Artificial Intelligence

- Fuel consumption prediction.
- Monthly expense forecasting.
- Advanced spending anomaly detection.
- Multilingual AI chatbot.
- Automatic UPI transaction reference extraction.
- Personalized fuel-saving recommendations.

### Vehicle Management

- Multiple vehicle support.
- Mileage calculation.
- Odometer tracking.
- Vehicle maintenance history.
- Service reminders.
- Insurance expiry reminders.
- Pollution certificate expiry notifications.
- Shared vehicle booking system.

### Expense Management

- Automatic expense settlement.
- Individual usage-based expense splitting.
- Maintenance expense tracking.
- Excel and CSV report export.
- Custom monthly spending budgets.
- Yearly expenditure analytics.

### User Experience

- Dark and light themes.
- Interactive financial charts.
- Advanced dashboard customization.
- Real-time push notifications.
- Android application support.

---

## 📚 Key Learning Outcomes

This project demonstrates practical implementation of:

- Full-stack web application development.
- Java and Spring Boot development.
- RESTful API design and integration.
- React component-based architecture.
- Firebase Authentication.
- NoSQL database management.
- Firestore transactions.
- Role-based access control.
- Generative AI integration.
- Optical Character Recognition.
- Image processing and fingerprinting.
- Cloud-based image management.
- Automated email notifications.
- PDF report generation.
- Docker containerization.
- Cloud application deployment.
- Git and GitHub version control.
- API testing using Postman.

---

## ⚠️ Limitations

- OCR accuracy depends on screenshot quality and layout.
- Payment screenshots cannot independently establish payment authenticity.
- Perceptual hashing can produce false positives or miss modified images.
- AI-generated responses should be verified against dashboard records.
- AI functionality depends on Gemini API availability and usage quotas.
- Fuel quantity must be entered manually when it is unavailable on the receipt.
- Archived expenses are excluded from current dashboard analytics.
- External cloud services may impose storage, request and resource limits.
- Backend cold starts may occur depending on the selected hosting plan.

---

## 🤝 Contributing

Contributions, suggestions and improvements are welcome.

1. Fork the repository.
2. Create a new feature branch.

```bash
git checkout -b feature/new-feature
```

3. Commit your changes.

```bash
git commit -m "Add new feature"
```

4. Push your branch.

```bash
git push origin feature/new-feature
```

5. Open a Pull Request.

Please ensure that existing functionality is preserved and sensitive credentials are excluded from all commits.

---

## 👨‍💻 Author

### Potnuru Sai Kranthi Kumar

**B.Tech — Computer Science and Engineering**

**SRM University AP**

Full Stack Development | Java | Spring Boot | React.js | Artificial Intelligence | Machine Learning

[![GitHub](https://img.shields.io/badge/GitHub-kranthi46-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/kranthi46)

### Repository

[Shared Bike Fuel Tracker](https://github.com/kranthi46/shared-bike-fuel-tracker)

---

## 🙏 Acknowledgements

- [Spring Boot](https://spring.io/projects/spring-boot)
- [React.js](https://react.dev/)
- [Vite](https://vite.dev/)
- [Firebase](https://firebase.google.com/)
- [Google Gemini API](https://ai.google.dev/)
- [Tesseract.js](https://github.com/naptha/tesseract.js)
- [jsPDF](https://github.com/parallax/jsPDF)
- [Cloudinary](https://cloudinary.com/)
- [Brevo](https://www.brevo.com/)
- [Cloudflare Pages](https://pages.cloudflare.com/)
- [Render](https://render.com/)

---

<div align="center">

### ⭐ If you find this project useful, consider giving it a star!

Developed with ❤️ by **Potnuru Sai Kranthi Kumar**

**Making shared journeys simpler, smarter and more transparent.**

[⬆ Back to Top](#-shared-bike-fuel-tracker)

</div>
