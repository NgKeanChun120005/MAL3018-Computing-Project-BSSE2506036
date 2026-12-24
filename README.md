# iBin: Smart Recycling Bin with IoT-Enabled Waste Management

## Overview
An IoT-enabled dual-bin smart recycling system for **paper and metal** in large indoor institutional facilities. Focuses on real-time weight monitoring, automated data logging, and a mobile application with statistics dashboard to replace manual weighing and Excel recording.

> **Scope Update (Supervisor Approved):** The automated lid mechanism (PIR + servo) was descoped to prioritize digitalizing recyclable material records (Paper/Carton and Metal) and automated report/data export.

## Repository Structure
- Root (`src/`, `include/`, `lib/`, `platformio.ini`) – ESP32 Firmware (PlatformIO)
- `iBinAndroid/` – Native Android Application (Kotlin + Jetpack Compose)
- `docs/` – Sprint notes and project documentation

## Current Status
- [x] **Sprint 1:** Cloud Database & Data Transmission (ESP32 → Firestore test data)
- [ ] **Sprint 2:** Sensor Integration & Calibration (Deferred to Jan 2027 due to hardware delivery)
- [x] **Sprint 3A:** Android App Frontend (Dashboard, History/Reports, Statistics, PDF export, Mock Auth/Profile)
- [ ] **Sprint 3B:** Firestore Integration & Real Sensor Data
- [ ] **Sprint 4:** Testing, Reliability Run & Refinement

## Technologies
- ESP32 (PlatformIO, HX711 Load Cell)
- Firebase Firestore
- Android Studio (Kotlin, Jetpack Compose)
- Figma (UI/UX prototyping)

## Author
Student Name: Ng Kean Chun  
Student ID: BSSE2506036  
Supervisor: Mohd Khairi bin Kamaruddin