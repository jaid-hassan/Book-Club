# Book Club - A Firebase-Based Book Review and Discovery App

<br>
<p align="center">
  <img src="docs/images/book-club-logo.png" alt="Book Club logo" width="18%">
</p>

<p align="center">
  <strong>Share great reads, discover new books, and connect through reviews.</strong>
</p>

## Objective

The objective of **Book Club** is to provide a simple, secure Android platform where readers can share books with a cover image, title, genre, rating, and personal review. Users can explore community recommendations, search by book title or genre, and manage only the books that they created.

## Introduction

Book Club is a Kotlin Android application developed in Android Studio with Firebase Authentication and Cloud Firestore. The app follows a focused reading-community workflow: users create an account, sign in, browse book posts, search the feed, publish a book review with one cover image, and edit or remove their own posts.

The interface uses a high-contrast blue design with black input text, selectable blue rating stars, and white action-button text. The project uses **Cloud Firestore**, not Firebase Realtime Database. To remain appropriate for a strict no-paid-service student setup, selected cover images are resized/compressed before a small data URI is stored in the Firestore book document. This is suitable for a small classroom/demo app and not a high-volume production image platform.

## Features

### Account Management

- Register using a unique username, email address, password, and password confirmation.
- Enforce case-insensitive unique usernames through `usernames/{lowercaseUsername}`.
- Sign in with Firebase email/password authentication.
- Keep the authenticated session and open the Book Feed after restarting the app.
- Send a password-reset email from the Login page.
- Change password after confirming the current password.
- Securely log out from the navigation drawer.

### Book Review Management

- Add exactly one cover image for each book post.
- Enter a book title, genre, one-to-five rating, and a 10–1024 character review.
- Preview the selected cover image before posting.
- Resize and JPEG-compress selected images before saving to a Firestore-safe size.
- View only the signed-in user’s posts on **My Books**.
- Edit the book title, genre, rating, review, or cover image through the inline editor.
- Delete a book post after confirmation.

### Book Discovery

- Browse a live RecyclerView feed of shared books and reviews.
- Each book card shows the cover image, title, genre, rating, username, date, and review.
- Search while typing by **book title** or **genre**.
- Search is case-insensitive: `Fiction`, `fiction`, and `FICTION` produce the same results.
- Pull down to refresh the book feed.

### Navigation and Security

- Navigation drawer: Feed, Add Book, My Books, Change Password, and Log Out.
- Drawer header displays the current username and email address.
- Firestore rules require authentication and enforce book-post ownership.
- A user can only update/delete a document where the stored `uid` matches their Firebase Auth UID.
- Input validation, loading indicators, and network error feedback are included.

## Workflow

### New Reader

1. Open the app and select **Create an account**.
2. Enter a unique username, valid email address, password, and matching confirmation password.
3. Firebase Authentication creates the account and a Firestore transaction reserves the lowercase username.
4. The user is taken to the Book Club Feed.

### Signed-In Reader

1. Browse book recommendations and reviews on the Feed.
2. Search by book title or genre, for example Fiction, Mystery, Science, or Biography.
3. Open the drawer and select **Add book**.
4. Select one local JPG/PNG cover image, enter the title/genre, choose a rating, and write a review.
5. Post the book; it appears in the live feed.
6. Open **My Books** to edit it or delete it after confirmation.
7. Use **Change password** or **Log out** when needed.

## Methodology

Book Club follows a standard Android architecture suitable for a small Kotlin/Firebase project:

- **Kotlin + XML:** Kotlin controls the behaviour; XML layouts define the mobile UI.
- **Single Activity + Fragments:** `MainActivity` hosts navigation and the drawer. Fragments provide Login, Register, Feed, Add Book, My Books, and Change Password pages.
- **Repository pattern:** `FirebaseRepository` keeps Firebase operations outside the UI layer.
- **Firebase Authentication:** Provides account creation, sign-in, session persistence, password reset, reauthentication, and password updates.
- **Cloud Firestore:** Stores profiles, username reservations, and book posts. Snapshot listeners provide live Feed/My Books updates.
- **ImageCodec:** Uses Android’s Open Document picker, retains image read access, reduces image size, JPEG-compresses it, and creates a small data URI before posting.
- **Firestore Security Rules:** Enforce authenticated access and book-post ownership on the server side.

## Application Benefits

- Gives readers a focused place to share personal book recommendations and reviews.
- Keeps cover image, title, genre, rating, author, date, and review together in one readable card.
- Supports fast discovery with case-insensitive title/genre search.
- Lets readers manage their own posts without allowing them to modify another user’s book review.
- Uses a practical Firebase design for a small student demonstration project without paid APIs.

## Screenshots

> **Note:** The images below are blue UI mock-ups based on the implemented XML layouts. Replace files inside `docs/images/` with real emulator screenshots before publishing if runtime screenshots are required.

### Account Management

| Login | Create Account | Change Password |
|---|---|---|
| <img src="docs/images/login.png" alt="Login screen" width="220"> | <img src="docs/images/register.png" alt="Create account screen" width="220"> | <img src="docs/images/change_password.png" alt="Change password screen" width="220"> |

### Book Discovery and Navigation

| Book Feed and Search | Navigation Drawer |
|---|---|
| <img src="docs/images/feed.png" alt="Book feed" width="250"> | <img src="docs/images/drawer.png" alt="Navigation drawer" width="250"> |

### Book Review Creation and Management

| Add Book | My Books / Inline Edit |
|---|---|
| <img src="docs/images/create_book.png" alt="Add book screen" width="250"> | <img src="docs/images/my_books.png" alt="My books screen" width="250"> |

## Firebase Data Design

```text
users/{uid}
  uid, username, usernameLowercase, email, createdAt

usernames/{lowercaseUsername}
  uid, username

books/{bookId}
  uid, username
  bookTitle, bookTitleLowercase
  genre, genreLowercase
  rating, description, coverImageBase64
  createdAt, updatedAt
```

## Getting Started

1. Download or clone this repository.
2. Open the outer **`BookClub`** folder in Android Studio — do not open only the `app` folder.
3. Wait for Gradle sync to finish.
4. Create a Firebase project and register an Android app using this package name:

   ```text
   com.bookclub.app
   ```

5. Download Firebase’s `google-services.json` file and place it here:

   ```text
   BookClub/app/google-services.json
   ```

6. Enable **Email/Password** at Firebase Console → Authentication → Sign-in method.
7. Create a **Cloud Firestore** database in Production mode.
8. At Firebase Console → Firestore Database → Rules, publish the contents of:

   ```text
   firebase/firestore.rules
   ```

9. Select an emulator/device and click **Run ▶** in Android Studio.

> Do not paste `firebase/firestore.rules` into **Realtime Database → Rules**. This project uses Cloud Firestore, so the rule formats differ.

## Requirements

- Android Studio with JDK 17 support
- Android SDK / emulator or a physical Android device running API 24 (Android 7.0) or newer
- Internet connection for Firebase services and Gradle dependency download
- Firebase project with Authentication and Cloud Firestore enabled
- `google-services.json` in `app/` (not included because it belongs to your Firebase project)

## Project Structure

```text
BookClub/
├── app/
│   ├── src/main/java/com/bookclub/app/
│   │   ├── data/       # Firebase repository and BookPost/UserProfile models
│   │   ├── ui/         # Activity, fragments, RecyclerView adapter
│   │   └── util/       # Image compression and view helpers
│   └── src/main/res/   # XML layouts, theme, navigation, menu, drawables
├── docs/images/        # README logo and UI mock-ups/screenshots
├── firebase/
│   ├── firestore.rules
│   └── storage.rules   # disabled reference; Cloud Storage is not used
├── README.md
└── build.gradle.kts
```

## Testing Checklist

- [ ] Invalid email, blank password, mismatch password, and duplicate username produce clear feedback.
- [ ] Restarting while signed in opens the Book Feed.
- [ ] A book cannot be posted without one cover image, title, genre, rating, and valid review.
- [ ] Search matches book title/genre values without case sensitivity.
- [ ] A user can edit or delete only their own book posts.
- [ ] An incorrect current password is rejected during password change.
- [ ] Logging out returns to Login; Back does not reopen authenticated pages.

## Contributions

This is a student project. Improvements and suggestions are welcome. Keep the free-plan requirement and Firebase security rules in mind when adding features. If the Firestore document structure changes, update `firebase/firestore.rules` at the same time.

## Contact

For project questions or feedback, replace this placeholder with your contact information:

```text
[Your email address]
```

## Author

**[Your Name]**  
**[Your Roll or Student ID]**  
**[Course Name]**  
*Department of [Department Name]*  
*[Institution Name]*  
**Year:** 2026
