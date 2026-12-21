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
