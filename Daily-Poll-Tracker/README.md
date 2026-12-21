# Daily Poll Tracker V1

This branch starts the conversion of Record Manager into Daily Poll Tracker.

## V1 requirements
- Admin/member-code sign-in (no phone OTP).
- Only the Admin can create a poll.
- Members vote from their own phones.
- Show Done/Pending status and completion counts.
- Admin can manage the member list.
- Keep poll history and daily/weekly/monthly summaries.
- Remind members who have not voted.

## Important implementation note
Votes and member accounts must be shared across phones. A local-only APK cannot do that. The production V1 therefore needs a shared backend (Firebase Authentication/custom member-code verification + Cloud Firestore, and a trusted admin-only poll-creation rule). No Firebase project credentials/configuration were present in the existing repository when this branch was created. Do not ship a local-only demo as a working multi-phone tracker.

## Design
Use the approved green/blue Daily Poll Tracker design reference: summary cards, poll status list, green Done, red Pending, and Home / Reports / History / Settings navigation.

## Invite link and new-member approval
- Admin can generate a unique invitation link and share it through WhatsApp or another messaging app.
- The invite opens a registration page/app flow where the applicant enters their display name and required details.
- Registration creates a pending request only; it does not grant membership or voting access.
- Admin reviews and approves or rejects the request.
- After approval, the system issues a member code and adds the person to the shared member list.
- Invite tokens must be unguessable, stored/validated by the backend, revocable, and have an expiry. Support one-time use; reject expired, revoked, or already-used tokens.
- Forwarding an invite link must never bypass Admin approval.

## Invite-link implementation note
Use a normal HTTPS invite URL with Android App Links (and a web fallback/landing page). Do not depend on Firebase Dynamic Links. Invite validation, pending requests, approval, and member-code issuance must be enforced by trusted backend logic, not only by the Android client.
