# GitHub Actions and Google Play deployment

## Required repository secrets

- `ANDROID_KEYSTORE_BASE64` — base64-encoded Play upload keystore.
- `ANDROID_STORE_PASSWORD` — keystore password.
- `ANDROID_KEY_ALIAS` — upload key alias.
- `ANDROID_KEY_PASSWORD` — upload key password.
- `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` — complete JSON key for a Google Cloud service account granted release access to this app in Play Console.

Create a protected GitHub environment named `google-play`. Require approval for it, especially before allowing `production` deployments. Do not commit the keystore, generated `keystore.properties`, or service-account JSON.

## Workflows

- `Android CI` runs unit tests, Android lint, and a debug build for pushes and pull requests.
- `Build and deploy to Google Play` is manual. With `deploy=false` it only verifies and produces a signed AAB artifact. With `deploy=true` it uploads to the selected track.
- `Publish privacy policy` deploys `docs/privacy-policy.html` to GitHub Pages. Enable GitHub Pages with **Source: GitHub Actions** before the first run. Put the resulting stable HTTPS URL into Play Console only after it matches the policy bundled in the app.

Before each Play upload, increase `APP_VERSION_CODE` in `gradle.properties`. A version code already uploaded to any Play track cannot be reused.

## Current release blocker

The external policy URL currently referenced by the project serves policy version 12 and describes a 7+ child-directed audience, while the repository and in-app consent use version 11 and a 13+ intended audience. Decide the intended audience first. Then update the in-app policy, HTML, store declarations, Data safety answers, advertising configuration, and policy version together. Do not deploy while these statements differ.
