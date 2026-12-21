# iBin: Smart Recycling Bin with IoT-Enabled Waste Management

## Overview
An IoT-enabled dual-bin smart recycling system for **paper and metal** in large indoor institutional facilities. Focuses on real-time weight monitoring, automated data logging, and a mobile application with a statistics dashboard to replace manual weighing and Excel recording.

> **Scope Update (Supervisor Approved):** The automated lid mechanism (PIR + servo) was descoped to prioritize digitalizing recyclable material records (paper, metal) and automated data export/reporting.

## Repository Structure
- `/` (`src/`, `include/`, `lib/`, `platformio.ini`) – ESP32 Firmware (PlatformIO)
- `/iBinAndroid` – Native Android Application (Kotlin + Jetpack Compose)
- `/docs` – Sprint notes and project documentation

## Current Status
- [x] **Sprint 1:** Cloud Database & Data Transmission (ESP32 → Firestore test data)
- [ ] **Sprint 2:** Sensor Integration & Calibration (Deferred to Jan 2027 due to hardware delivery)
- [ ] **Sprint 3A:** Mobile App Frontend (In Progress – Dashboard & History UI with mock repository)
- [ ] **Sprint 3B:** Mobile App Backend Integration & Data Export
- [ ] **Sprint 4:** Testing & Refinement

## Technologies
- ESP32 (PlatformIO, HX711 Load Cell)
- Firebase Firestore
- Android Studio (Kotlin, Jetpack Compose)
- Figma (UI/UX prototyping)

## Author
- **Student Name:** Ng Kean Chun
- **Student ID:** BSSE2506036
- **Programme:** BSc (Hons) Computer Science (Software Engineering)
- **Supervisor:** Mohd Khairi bin Kamaruddin
