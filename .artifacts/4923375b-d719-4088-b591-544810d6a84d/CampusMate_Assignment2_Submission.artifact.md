# CampusMate – Student Companion App
## Android Application Development – Assignment 2 Submission Report

---

### 1. Project Information & Repository Link

| Parameter | Details |
| :--- | :--- |
| **Project Name** | CampusMate – Student Companion App |
| **Tech Stack** | Java (100%), XML Layouts (`ConstraintLayout`, `LinearLayout`, `GridLayout`), SQLite, SharedPreferences |
| **GitHub Repository Link** | [https://github.com/Hamzaumairkhan/CampusMate.git](https://github.com/Hamzaumairkhan/CampusMate.git) |
| **Theme / Design** | Material 3 Emerald Green Palette (`#2E7D32`), Light & Night Mode support |
| **Submission Date** | November 2025 |

---

### 2. Implementation Overview & Layouts Used

1. **Splash Screen:**
   - **File:** [SplashActivity.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/SplashActivity.java) | [activity_splash.xml](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/res/layout/activity_splash.xml)
   - **Layout:** `ConstraintLayout`
   - **Description:** Features app logo, title, tagline, loading spinner, and 2-second Handler delay checking user session.

2. **Login Screen:**
   - **File:** [LoginActivity.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/LoginActivity.java) | [activity_login.xml](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/res/layout/activity_login.xml)
   - **Layout:** `ConstraintLayout` (with inner `LinearLayout` & `MaterialCardView`)
   - **Description:** Email & Password authentication with `TextInputLayout` error validation and SQLite DB verification.

3. **Registration Screen:**
   - **File:** [RegisterActivity.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/RegisterActivity.java) | [activity_register.xml](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/res/layout/activity_register.xml)
   - **Layout:** `ScrollView` with vertical `LinearLayout`
   - **Description:** Form containing Full Name, Student ID, Email, Department `Spinner`, Password, and Confirm Password fields.

4. **Forgot Password Screen:**
   - **File:** [ForgotPasswordActivity.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/ForgotPasswordActivity.java) | [activity_forgot_password.xml](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/res/layout/activity_forgot_password.xml)
   - **Layout:** `ConstraintLayout`
   - **Description:** Email verification screen navigating to Reset Password via explicit `Intent.putExtra("email", email)`.

5. **Reset Password Screen:**
   - **File:** [ResetPasswordActivity.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/ResetPasswordActivity.java) | [activity_reset_password.xml](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/res/layout/activity_reset_password.xml)
   - **Layout:** `ConstraintLayout`
   - **Description:** Securely updates user password in SQLite database.

6. **Student Dashboard:**
   - **File:** [DashboardActivity.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/DashboardActivity.java) | [activity_dashboard.xml](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/res/layout/activity_dashboard.xml)
   - **Layout:** `LinearLayout` root containing **`GridLayout`** (`columnCount="2"`)
   - **Description:** Student header greeting + 6 interactive feature cards (Courses, Attendance, Announcements, Grades Calculator, Library, Profile) displaying details dialogs.

7. **Student Profile Screen:**
   - **File:** [ProfileActivity.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/ProfileActivity.java) | [activity_profile.xml](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/res/layout/activity_profile.xml)
   - **Layout:** `ScrollView` with vertical `LinearLayout`
   - **Description:** Displays academic information, profile avatar, custom layout edit dialog, Night Mode switch toggle, and session logout.

8. **Database & Session Layer:**
   - **UserDatabaseHelper:** [UserDatabaseHelper.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/UserDatabaseHelper.java) (SQLite Open Helper)
   - **SessionManager:** [SessionManager.java](file:///C:/Users/User/AndroidStudioProjects/CampusMate/app/src/main/java/com/example/campusmate/SessionManager.java) (SharedPreferences Manager)

---

### 3. Submission Artifact Location
A ready-to-submit Word Document has been generated at:
`CampusMate_Assignment2_Submission.docx`
