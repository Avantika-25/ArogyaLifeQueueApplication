# 🏥 Arogya Life Queue Application — Hospital & Bed Queue Management System

> **An integrated Android platform connecting Patients, Ambulances, Hospitals, and Doctors in real time to eliminate emergency response delays and save lives.**


## 📌 Problem Statement
In medical emergencies, disconnected communication channels lead to fatal delays:
* ⏱️ **Delayed Response:** Lack of real-time coordination between patients, ambulances, and hospitals.
* 🚑 **Ambulance Unavailability:** No centralized system to locate and dispatch the nearest available ambulance.
* 🏥 **Hospital Bed & Doctor Uncertainty:** Treatment delays caused by zero visibility into live bed capacity and specialist availability.
* 📵 **Fragmented Systems:** Patients, drivers, and hospital staff operate on separate, disconnected workflows.

---

## 💡 Proposed Solution
**Arogya Life Queue Application** bridges the gap between emergency occurrence and hospital treatment through a unified dual-interface Android ecosystem (**User App** , **Hospital App** & **Admin App**) powered by live GPS tracking, instant notifications, AI medical guidance, and first-aid certification.

---

## ✨ Key Features

* 🚨 **Smart Emergency Categorization:** Patients select the specific health issue (Cardiac, Neurological, Trauma, etc.) to locate nearby hospitals and auto-dispatch the nearest suitable ambulance.
* 📍 **Live GPS Tracking & Capacity Monitoring:** Real-time ambulance tracking with live ETA, alongside live hospital bed and specialist doctor availability updates.
* 🔔 **Instant Pre-Arrival Hospital Alerts:** Simultaneous notifications sent to hospital admins and specialist doctors with patient emergency details so treatment preparations start before arrival.
* 🤖 **24/7 AI Consultant Chatbot:** To provide instant symptom guidance, recommended diagnostic tests, and medical Q&A.
* 📚 **Medical Learning & Certification:** Interactive CPR and First-Aid video tutorials (via **YouTube API**) paired with quiz-based digital certificate generation.
* 🆘 **One-Tap SOS Help:** Instant live location sharing via message and audible alert to pre-configured emergency contacts.

---

## 📱 Application Modules

### 👤 User App (Patient Module)
1. **Splash & Authentication:** Secure login via Username/Password.
2. **Registration & Profile:** Complete user onboarding with photo, contact details, address with current location, and profile management.
3. **Home Dashboard:** Curated health headlines, CPR/First-Aid slider, disease awareness articles (Heart Attack, Brain Stroke), WHO guidelines, and daily medical tips.
4. **Emergency Dispatch:** Health issue selection → nearest hospitals & doctors list → ambulance request → live GPS sharing.
5. **AI Consultant Chatbot:** 24/7 automated medical doubt resolution and test recommendations.
6. **Learning & Quiz Certification:** Educational medical videos with automated certificate generation upon passing quizzes.
7. **SOS / Help Center:** Emergency contact configuration and one-tap alert dispatch.

### 🏥 Admin App (Hospital & Ambulance Module)
1. **Admin Authentication:** Secure role-based login for hospital administrators.
2. **Emergency Dashboard:** Live map view of incoming patients, emergency type, ETA, and required specialist doctor alerts.
3. **Live Bed & Resource Management:** Real-time updates for ICU/general bed availability, doctor schedules, and ambulance status.
4. **Content & Quiz Management:** Upload medical awareness videos, articles, WHO rules, and manage certification exam questions.
5. **SOS & Help Desk Monitoring:** View and respond to incoming user SOS alerts and help messages.

---

## 🛠️ Technology Stack

 **Frontend (Mobile)** : Android (Java), XML Layouts, Material Design UI, RecyclerView, Fragments 
 **Backend & Database** : XAMPP Server, PHP, MySQL (phpMyAdmin)
 **APIs & AI** : Google Maps SDK (GPS & Location), Chatbot API 
 **Development Tools** : Android Studio, Postman (API Testing), Sublime Text, Git & GitHub 

---

## 🔄 Emergency Response Workflow

1. **Patient** opens the Emergency screen and selects the health issue type.
2. System displays **nearest hospitals**.
3. Patient requests an **ambulance** and shares live GPS coordinates.
4. **Hospital Admin & Ambulance Driver** receive instant alerts with patient location and emergency details.
5. **Ambulance dispatches** with live GPS tracking while the **Hospital prepares** staff and beds prior to arrival.

---

## ⚙️ Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Avantika-25/ArogyaLifeQueueApplication.git
   ```
2. **Open in Android Studio:**
   * Launch Android Studio → **File > Open** → Select the cloned `ArogyaLifeQueueApplication` folder.
3. **Configure API Keys & Backend:**
   * Add your **Google Maps API Key** in `AndroidManifest.xml` / `local.properties`.
   * Connect your local/hosted **XAMPP PHP/MySQL** endpoints.
4. **Build & Run:**
   * Sync Gradle and run the app on an Android emulator or physical device (Android 7.0+).

---

## 🔮 Future Enhancements
* ⌚ **Wearable Integration:** Auto-detect cardiac anomalies or falls via smartwatches to trigger hands-free emergency alerts.
* 🌐 **Multilingual Regional Support:** Hindi, Marathi, and other regional languages for rural accessibility.
* 🎥 **Live Telemedicine:** In-app video consultations with specialist doctors for follow-up care.
* 🏛️ **Government Health API Integration:** Sync with public hospital networks for live blood bank and oxygen stock tracking.

---

## 👩‍💻 Project by : 
**Department of Computer Science — Prof. Ram Meghe College of Engineering and Management, Badnera (2025–26)**

* **Developers:** Avantika Sudhir Vidhate

