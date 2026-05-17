# Namma-HomeStay

Namma-HomeStay is a Kotlin + XML Android app for rural and coastal homestay hosts. It uses Firebase Authentication, Firestore, Firebase Storage, MVVM, Repository Pattern, ViewBinding, Material Design, RecyclerView, CardView, and ImagePicker.

## Project Structure

```text
Namma-HomeStay/
  settings.gradle.kts
  build.gradle.kts
  app/
    build.gradle.kts
    src/main/
      AndroidManifest.xml
      java/com/namma/homestay/
        activities/
          SplashActivity.kt
          LoginActivity.kt
          RegisterActivity.kt
          DashboardActivity.kt
          AddGuideActivity.kt
        adapters/
          InquiryAdapter.kt
          GuideAdapter.kt
        data/
          AppUser.kt
          HomeStayProfile.kt
          Menu.kt
          Inquiry.kt
          LocalGuide.kt
        fragments/
          ProfileFragment.kt
          DailyMenuFragment.kt
          InquiryFragment.kt
          LocalGuideFragment.kt
        repository/
          FirebaseRepository.kt
        utils/
          AiHelper.kt
          ResultCallback.kt
        viewmodel/
          AuthViewModel.kt
          ProfileViewModel.kt
          MenuViewModel.kt
          InquiryViewModel.kt
          GuideViewModel.kt
      res/
        drawable/
        layout/
        menu/
        values/
```

## Firebase Setup

1. Open Firebase Console and create a project named `Namma-HomeStay`.
2. Add an Android app with package name:

```text
com.namma.homestay
```

3. Download `google-services.json`.
4. Place it here, replacing the included demo placeholder file:

```text
Namma-HomeStay/app/google-services.json
```

5. Enable Authentication providers:
   - Email/Password
   - Phone
6. Create Firestore Database in production or test mode.
7. Firebase Storage is optional. The current no-pay demo mode saves selected images on the phone and stores the local image path in Firestore.

The project contains a placeholder `app/google-services.json` only to stop Gradle from failing before Firebase setup. Replace it with your real Firebase file before testing login/register or Firestore.
8. In Firestore, this app uses these collections:
   - `users`
   - `homestays`
   - `menus`
   - `inquiries`
   - `local_guides`

## Firestore Rules For Development

This project includes `firestore.rules` and `firebase.json`. Deploy them with Firebase CLI after login:

```text
firebase login
firebase deploy --only firestore:rules
```

## Storage Rules For Development

Skip this section if you do not want to upgrade Firebase billing. The app can run without Storage in local image demo mode.

```text
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

## Firestore Indexes

If Firebase asks for indexes, create the suggested indexes for:

```text
inquiries: ownerId ascending, timestamp descending
local_guides: ownerId ascending, createdAt descending
```

## Open In Android Studio

1. Open Android Studio.
2. Select `Open`.
3. Choose the `Namma-HomeStay` folder.
4. Let Gradle sync.
5. Add `google-services.json` as described above.
6. Run the app on an emulator or Android phone.

## Feature Notes

- Profile screen saves room, bathroom, and farm/surrounding photos locally on the phone in no-pay demo mode.
- Profile, daily menu, inquiries, and local guide data are stored in Firestore.
- Daily Menu has quick local dish chips: Akki Rotti, Bamboo Shoot Curry, Neer Dosa, Fish Curry.
- Voice-to-text uses Android speech recognition.
- AI menu description and Kannada/English support are lightweight local helper functions in `AiHelper.kt`, so the project works without external GenAI billing setup.
- Inquiry and Local Guide screens listen to Firestore in real time.

## Suggested Next Production Steps

- Add role-based Firestore rules so each host can edit only their own data.
- Add traveler-facing screens if guests will browse homestays directly.
- Enable Firebase Storage and switch `ProfileFragment` / `AddGuideActivity` back to `uploadImage` if you later want image sync across multiple devices.
- Replace the local `AiHelper` with Gemini or another approved GenAI API if cloud-generated descriptions and richer translation are required.
- Add unit tests for repositories and validation logic.
