# Shared Bike Fuel Tracker

One private group shares one bike. Amounts use integer paise, purchase dates default to India time, and only approved rows count. The owner also participates in voting. A later joiner can see the shared history but cannot vote on earlier entries.

## 1. Open the project

Extract the entire ZIP. Keep these paths together. All source files are already in place.

- README.md, .gitignore and firestore.rules sit at the root.
- backend/pom.xml defines Java 17 and Spring Boot dependencies.
- backend/Dockerfile builds the Render container.
- backend/start.example.ps1 is the Windows startup template.
- backend/src/main/resources/application.properties sets the port and upload limits.
- backend/src/main/java/com/fueltracker/Fuel.java starts the API and handles authentication, membership, Firestore transactions, reports and the mail queue.
- The same folder contains Rules.java for voting and totals and Services.java for images and Brevo.
- backend/src/test/java/com/fueltracker/RulesTest.java contains five unit tests.
- frontend/ contains package.json, package-lock.json, .env.example and index.html.
- frontend/src/main.jsx holds Firebase login, the API client and dashboard components. Edit src/style.css for layout and colours.

Install JDK 17, Maven 3.9, Node 22 and Git. Put Maven's bin directory on PATH and set JAVA_HOME to the JDK folder. Open a new PowerShell window. Check java -version, mvn -version, node -v and npm -v. Maven should report Java 17. In Eclipse choose File → Import → Maven → Existing Maven Projects, select backend and finish. Open frontend in VS Code. Use the two terminals below to run both processes.

## 2. Prepare Firebase

1. Create a dedicated Firebase project. Under Authentication enable Email/Password. Under Authentication settings add localhost to authorized domains if absent. Set the minimum password length to eight or more.
2. Create a default Cloud Firestore database in production mode. Choose a nearby region. In Rules paste the entire firestore.rules file and publish. This blocks client database access. The server uses Admin SDK credentials. Do this only in the new dedicated project.
3. Open Project settings → General → Your apps, register a Web app and copy apiKey, authDomain and projectId. In the frontend terminal run the following.

    Copy-Item .env.example .env.local

4. Edit .env.local. Map apiKey to VITE_FIREBASE_KEY, authDomain to VITE_FIREBASE_DOMAIN and projectId to VITE_FIREBASE_PROJECT. Leave VITE_API at http://localhost:8082/api. Never put server secrets in VITE variables.
5. Under Project settings → Service accounts generate a private key. Save the JSON outside the project as C:\Secrets\fuel.json. Restrict access to your Windows account. Never upload this file to GitHub or send it in chat.

## 3. Create your owner identity first

In the frontend terminal run these commands from frontend.

    npm ci
    npm run dev -- --port 5173 --strictPort

Open http://localhost:5173. Select Request membership. Create your account with your own email and a strong password. Open the verification link in your inbox. Leave the app open. Before starting Spring Boot, copy your account UID from Firebase Authentication → Users. The UID is the owner key. Registration order alone gives no privileges. Wait until step 4 before clicking Refresh.

## 4. Start Spring Boot

1. In Cloudinary copy your Cloudinary environment URL with the real API key, secret and cloud name. Use a dedicated environment. Keep authenticated assets protected. No unsigned upload preset is needed.
2. In Brevo verify your sender address, create a transactional API key and check the current daily allowance in your account before deployment.
3. In the backend PowerShell terminal run the following.

    Copy-Item start.example.ps1 start.local.ps1

4. Edit start.local.ps1. Fill in ADMIN_UID from step 3, CLOUDINARY_URL, BREVO_KEY and BREVO_SENDER. Verify the JSON path. Keep the local script private. Run the following in backend.

    .\start.local.ps1

If script execution is disabled, paste the environment assignment lines directly into PowerShell, then run mvn clean test and mvn spring-boot:run in that terminal. Wait for port 8082. Eclipse Run Configurations → Environment can also hold the same variables when running Fuel.java directly.

5. Click Refresh in the app. Enter your name and submit the form. Only the configured UID activates immediately. Open Admin and save your bike details. The optional next-turn suggestion selects the active member with the lowest all-time confirmed contribution. Ties use earliest registration. It starts off and never changes approval requirements.

## 5. Try the real workflow

- With only the owner active, submission must fail. In a second browser profile create another user, verify the email, refresh and submit their name. The owner clicks Refresh → Admin → approve. The friend clicks Refresh.
- Submit ₹500 with a small JPEG or PNG. Verify that the owner cannot vote on their own entry, pending totals are zero and the assigned friend can view the receipt.
- Before the vote, approve a third account. They should see the old entry without vote buttons. The original friend approves. Refresh and check ₹500 confirmed.
- Submit ₹300 with three members active. Have the two reviewers approve nearly simultaneously. Expect exactly ₹800 overall. Try a second vote from an old tab. It should fail. On another expense reject with a reason and verify the total remains ₹800.
- Test rejecting a new membership request. Suspend a member and confirm a fresh receipt request fails. An already displayed receipt cannot be recalled. Restore suspended reviewers to complete outstanding decisions. No administrator override exists.
- Check Inbox and Brevo. The scheduler processes up to 20 queued notifications per minute while the server runs. After five failures check notifications in Firestore, fix credentials and reset mail to WAITING and attempts to 0. Use one backend instance to avoid duplicate mail workers.

## 6. API and troubleshooting

Firebase handles login and logout in the browser. The API uses Authorization with a Bearer Firebase ID token. GET /api/auth/me returns profile state. POST /api/auth/register creates the membership request after verification. GET /api/dashboard/summary returns rows, votes, member contributions, monthly totals and notifications. POST /api/expenses takes multipart amount and receipt, plus optional litres, price, station, date and description. POST /api/expenses/{id}/approve accepts an empty body. For /reject send JSON such as {"reason":"Wrong amount"}. GET /api/expenses/{id}/receipt streams JPEG bytes through Spring Boot. All decision records use expenseId_approverId. Firestore collections appear automatically on first write.

- Failed to fetch usually means the backend is stopped or FRONTEND_URL differs from the browser origin. Use localhost consistently. Restart after changing environment variables.
- For 401 verify the email, refresh or sign in again. For 403 check membership and the configured UID. If the first request is blocked, verify ADMIN_UID before retrying.
- For 413 reduce the receipt to 5 MB or less. Images must also fit 16 megapixels and 8192 pixels per side. Convert HEIC to JPEG first.
- For database errors check the service account project and database name. Check the backend terminal for errors. Refresh before resubmitting after a network failure.

## 7. Hosting after local tests

1. Create a private GitHub repository. From the extracted root run git init and git add . then git status. Verify no credentials, local scripts or .env.local appear. Commit with git commit -m "Initial fuel tracker" and use your repository's instructions to add the remote and push.
2. Create a Render Docker web service from backend as root. Add the JSON as a secret file named fuel.json and set GOOGLE_APPLICATION_CREDENTIALS to /etc/secrets/fuel.json. Set ADMIN_UID, CLOUDINARY_URL, BREVO_KEY and BREVO_SENDER as server environment variables. Set FRONTEND_URL to the exact Pages origin without a trailing slash. Render supplies PORT.
3. Connect Cloudflare Pages to frontend as root. Use npm run build and dist as output. Set the four frontend variables, replacing VITE_API with the HTTPS Render origin followed by /api. Add the Pages hostname to Firebase authorized domains. Update FRONTEND_URL on Render once the final Pages URL is known. Redeploy and repeat step 5 with test receipts.
4. For phone use open the Pages URL. Localhost on a phone points to the phone itself.

## Scope and checks

This small-group version loads full history on refresh. Before wider public use add rate limits, pagination, cloud integration tests and cleanup for authenticated uploads left behind if a database write fails. Review service quotas and dependency updates. Email delivery can be delayed when the host sleeps. No paid resources are provisioned by this ZIP.
