# Nimra's Helper

A private Android ACCA/PDF study app for Nimra, with PDF text extraction and a secure server-side AI tutor backend.

The repository includes an Android WebView app, a Vercel AI API endpoint, and a GitHub Actions workflow that builds `app-debug.apk`.

## Setup

1. Deploy the repository to Vercel.
2. Add `ANTHROPIC_API_KEY` as a Vercel environment variable.
3. Run the **Build Nimra's Helper APK** GitHub Actions workflow.
4. Download the APK artifact and install it on an Android phone.
5. Tap **Connect AI** inside the app and enter the Vercel deployment URL.

AI answers require internet access and a configured backend. Keep the API key only in Vercel server environment variables.
