# NAFI GPT

NAFI GPT is a personal AI assistant built by **Rafiul Qador Nafi**, available as an Android app and a website, so it can be used on both phone and laptop. Live website: https://nafi-gpt.vercel.app. It greets its owner with "স্বাগতম, নাফি স্যার!" and chats in Bangla, English and Banglish.

## Features

- ChatGPT-style dark interface with chat history, new chat and delete
- Bangla / English / Banglish chat with conversation context
- **Voice Call mode** — talk by voice, get spoken replies in a continuous loop
- Voice input and voice reply toggle
- **Offline mode (v1.5)** — works without internet or API key for everyday chat, time/date, calculations, notes/reminders, study concepts and voice replies, with an Online/Offline indicator
- **Offline code generation** — Python, JavaScript, Java, C and HTML/CSS snippets such as calculator, prime check, factorial, fibonacci, sorting, login form and simple webpage
- **Image and file attach (📎)** — send images for preview and online vision answers, or text/code files that are read locally and can be discussed in chat
- Image generation mode (optional Gemini key)
- API keys stay only on your device (browser/app local storage), never in the code

## AI Providers

- **Groq (primary)** — free API key, fast Llama / GPT-OSS / Qwen models with automatic model fallback
- **Gemini (optional)** — used for image generation and as chat fallback

## Setup

1. Get a free Groq API key: go to [console.groq.com](https://console.groq.com), sign in, open **API Keys** and click **Create API Key**.
2. Open NAFI GPT, tap the ⚙️ Settings button.
3. Paste the key into the **Groq API Key** field and save.
4. Start chatting, or tap **📞 Voice Call** to talk by voice.

For image generation, add a Gemini API key from [Google AI Studio](https://aistudio.google.com) in the optional Gemini field.

## Run the Website

Use the live website at https://nafi-gpt.vercel.app on laptop or phone, or open `index.html` in any browser — the single file also works offline with no external scripts.

## Build the Android App

Requirements: JDK 17 and Android SDK (build-tools 34, platform android-34). Add your own launcher icon PNGs under `app/res/mipmap-*/`, then run:

```bash
export JAVA_HOME=/path/to/jdk
export ANDROID_SDK=/path/to/android-sdk
bash build.sh
```

The signed APK is written to `NAFI-GPT.apk`. To install it, download the APK, allow installation from your browser/file manager, and tap Install.

## Tech Stack

HTML, CSS, JavaScript, Android (Java, WebView), Groq API, Gemini API

## Developer

Developed by **Rafiul Qador Nafi** — BSc CSE, American International University-Bangladesh (AIUB).
