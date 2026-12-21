# Daily Poll Tracker — Firebase backend starter

This folder contains the trusted backend starter for the multi-phone version.

## What it is designed to do
- Admin-only invite creation with random, expiring, one-use tokens.
- Public invite submission creates a pending request only.
- Admin approval creates the member record and issues a random member code.
- Member-code login is exchanged for a Firebase custom token by trusted server code.
- Firestore rules prevent ordinary members from creating polls or approving members.

## Setup required before it can run
1. Create a Firebase project and enable Cloud Firestore and Firebase Authentication (custom authentication).
2. Deploy the Cloud Functions in this folder using the Firebase CLI from a computer or a supported cloud development environment.
3. Configure the Firebase project ID and deploy Firestore rules.
4. Bootstrap the first Admin securely by setting the `admin: true` custom claim using a trusted Admin SDK environment. Never put service-account credentials in the Android app or GitHub repository.
5. Connect the Android app to this Firebase project using its public Android Firebase configuration.

This is a backend starter, not a deployed service. No invite URL or real member code is active until the Firebase project is configured and the functions are deployed.
