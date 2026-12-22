# AI Got You Keyboard — Aye, I Got You

## The problem
People who live on their phones switch apps constantly to copy, rewrite, translate, navigate, and get help. For disabled users and parents fighting school, court, and benefits paperwork, every switch is friction, lost text, and another chance to make a mistake.

## The build
AI Got You Keyboard fuses a native Android keyboard (InputMethodService) with an Accessibility controller. It types into any app, manages a local clipboard vault with folders, files, and docs inside the keyboard, provides a trackpad grid, live commands (tap, swipe, scroll, type, back, home, screenshot, open app, read screen), real-time voice-to-voice with barge-in interruption, MediaProjection screen-share, AI text tools (clean, formal, short, bullets, numbered, macros), and a wss-only relay client with token header and screen-text return. Clipboard data stays on-device in JSON; no cloud sync and no API key are required for keyboard, controller, clipboard, or voice.

## How AWS Amplify fits
The competition submission hosts the public demo, documentation, APK download page, and live command console on AWS Amplify Hosting, with the Android app as the product. Amplify gives a public URL, HTTPS, and a deployment pipeline from GitHub so judges can open the demo instantly and install the APK.

## Running costs
Amplify Hosting static demo: expected near $0 at hackathon traffic within free-tier/credits; no backend database is required for the local-first app. Optional relay runs on a small instance only when the user enables remote control. Exact billed cost will be reported from the AWS console before submission; no cost is claimed here without that evidence.

## Safety
Accessibility and screen-share require explicit Android consent taps. Relay requires wss and a bearer token. Unknown or out-of-range commands are blocked. The user can stop voice instantly by speaking (barge-in) or tapping stop.

## What is proven and what is not
APK compiles offline (BUILD SUCCESSFUL), ALC v3.2 gate COMMIT 1.0 on source, both-ends command simulation 7/7. Phone proof requires the owner's Razr tap-test; that distinction is stated plainly rather than hidden.

## Story
Built by Julian P. Powell, who needed an AI that lives where typing happens and can actually help navigate the phone — "Aye, I got you" is how the name sounds when spoken.

## Architecture in detail
The keyboard service owns input connection commits, selection-aware backspace, shift state, tool panels, clipboard vault, live command panel, trackpad, and AI text transforms. The controller service owns accessibility gestures, global actions, focused-field text setting, app launching, screenshot action, and screen-text extraction with depth and length limits. The voice engine owns speech recognition partial results, text-to-speech, and barge-in: when the user begins speaking, speech output stops immediately. The live session service owns MediaProjection consent result handling, a virtual display, and image-reader frames. The relay client owns wss connection, bearer-token header, hello/result/screen messages, and ping keepalive. Each boundary is narrow, testable, and fails closed with a plain BLOCK message instead of pretending success.

## Why this can win
Most keyboard apps only predict words. Most accessibility controllers only click. Most clipboard managers live in another app. AI Got You Keyboard puts typing, clipboard organization, phone navigation, voice conversation, screen sharing, and text transformation in one place the user already touches hundreds of times a day. That is daily-life usefulness, social-good accessibility, commercial potential as a premium keyboard, and personal expression in the name and voice. The demo is visual in under thirty seconds: type, paste from a folder, drag the trackpad, speak, interrupt, and watch the phone obey.
