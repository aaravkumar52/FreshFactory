# 🥛 Fresh Factory — Direct-to-Consumer Dairy E-Commerce Platform

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-blue.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-green.svg?style=flat&logo=android)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Room-v4.0-orange.svg?style=flat&logo=sqlite)](https://developer.android.com/training/data-storage/room)
[![Ktor Backend](https://img.shields.io/badge/Ktor-2.3.12-purple.svg?style=flat&logo=ktor)](https://ktor.io/)
[![Firebase Auth](https://img.shields.io/badge/Firebase-Auth%20BOM%2035.3.0-FFCA28.svg?style=flat&logo=firebase)](https://firebase.google.com/)
[![Retrofit](https://img.shields.io/badge/Retrofit-2.11.0-red.svg?style=flat)](https://square.github.io/retrofit/)

**Fresh Factory** is an end-to-end, D2C (Direct-to-Consumer) daily fresh dairy product ordering platform. It features a **Native Android App (Jetpack Compose Material 3)** and a **Dedicated Kotlin Ktor Backend Web Server (`:server`)**, with real-time order tracking, offline-first Room persistence, address management, and Firebase Authentication.

---

## 📄 Complete Technical Documentation
For the full master technical specification, workflow diagrams, and development roadmap, see:  
🔗 **[TECHNICAL_DOCUMENTATION.md](TECHNICAL_DOCUMENTATION.md)**

---

## 📱 App Screenshots & UI Highlights

<p align="center">
  <img src="app/sampledata/screenshots/Screen_1.jpeg" width="28%" alt="Home Catalog" />
  &nbsp;&nbsp;
  <img src="app/sampledata/screenshots/Screen_2.jpeg" width="28%" alt="Cart & Checkout" />
  &nbsp;&nbsp;
  <img src="app/sampledata/screenshots/Screen_3.jpeg" width="28%" alt="Profile & Orders" />
</p>

---

## ✨ Key Features & Capability Matrix

### 🔐 1. Firebase Authentication & Credential Manager
* **Indian Phone SMS OTP (`+91`)**: 10-digit phone input with auto `+91` prefix, SMS auto-retrieval, and inline 6-digit OTP verification dialog.
* **Google Sign-In**: Google OAuth ID token sign-in powered by Android's modern **Credential Manager API** (`androidx.credentials`).
* **Guest Mode**: Allows users to browse catalog items and test shopping flows before logging in.

### 🛒 2. Product Catalog & Shopping Cart
* **Multi-Category Dairy Catalog**: Fresh Milk, Curd, Paneer, Cow Ghee, Butter, and Buffalo Milk with category filter chips.
* **Reactive Cart Engine**: Powered by `CartViewModel` and `StateFlow` with item counters, subtotal bill calculation, and instant "Buy Now" flow.

### 🏠 3. Delivery Address Management
* **Address Management Screen**: Lists saved addresses sorted by default status.
* **Standalone Add / Edit Address Form (`AddEditAddressScreen.kt`)**: Input validation (10-digit phone, 6-digit pincode restriction), tap-outside focus clear, address tags (*Home*, *Work*, *Other*), default delivery toggle, and 2-second feedback `Snackbar`.

### 💳 4. Checkout & Order Tracking Stepper
* **Checkout Flow**: Address selection, payment method selector (*UPI / PhonePe*, *Cash on Delivery*, *Credit/Debit Card*), and bill breakdown.
* **Order History & Stepper Tracking**:
  * Color-coded order status badges (*Placed*, *Packed*, *Out for Delivery*, *Delivered*, *Cancelled*).
  * Category filter chips (*All*, *Placed*, *Out for Delivery*, *Delivered*, *Cancelled*).
  * **Order Details Screen**: 4-step progress stepper (**Placed ➔ Packed ➔ Out for Delivery ➔ Delivered**), item breakdown, and **Download Invoice** receipt option.

### 🚀 5. Embedded Kotlin Ktor Backend Web Server (`:server`)
* **Netty Server Engine**: Asynchronous web server running on port `8081`.
* **REST API Endpoints**:
  * `GET /api/v1/products` (Catalog with category filter query)
  * `GET /api/v1/addresses` & `POST /api/v1/addresses` & `DELETE /api/v1/addresses/{id}`
  * `GET /api/v1/orders` & `POST /api/v1/orders` & `PUT /api/v1/orders/{id}/cancel`

---

## 🛠️ Architecture & Technology Stack

```mermaid
graph TD
    subgraph Android_App["Android Native App (:app)"]
        Compose["Jetpack Compose Material 3"]
        VM["ViewModels & StateFlow"]
        Room["Room Database v4"]
        Retrofit["Retrofit 2 & OkHttp 3"]
    end

    subgraph Backend_Server["Backend Server (:server)"]
        Ktor["Kotlin Ktor Netty Server :8081"]
        Repo["In-Memory Mock Repo / Database"]
    end

    subgraph Cloud_Services["Cloud Services"]
        FirebaseAuth["Firebase Auth - Phone OTP & Google"]
    end

    Compose <--> VM
    VM <--> Room
    VM <--> Retrofit
    Retrofit <-->|REST API JSON| Ktor
    Ktor <--> Repo
    VM <--> FirebaseAuth
```

---

## 📁 Project Structure

```text
MilkFactory/
├── app/                                  # Android Application Module
│   ├── google-services.json              # Firebase Configuration File
│   └── src/main/java/com/example/freshfactory/
│       ├── AddressScreen/                # Address Management & Add/Edit Form
│       ├── Auth/                         # Firebase Auth, Phone OTP & Google Sign-In
│       ├── CartScreen/                   # Cart Management UI & ViewModel
│       ├── CheckoutScreen/               # Checkout UI & Success Dialog Modal
│       ├── DataBase/                     # Room DB (AppDatabase v4, DAOs & Entities)
│       ├── Model/                        # Domain Product Models
│       ├── Network/                      # Retrofit Client, OkHttp & ApiService
│       ├── OrdersScreen/                 # Order History & 4-Step Tracking Stepper
│       ├── ProfileScreen/                # User Profile & Photo Picker Sheet
│       ├── HomeScreen.kt                 # Main App Navigation & Center TopAppBar
│       └── MainActivity.kt               # Single Activity Entry Point
│
├── server/                               # Dedicated Ktor Backend Server Module
│   └── src/main/kotlin/com/example/freshfactory/backend/
│       ├── Application.kt                # Ktor Netty Server Entry Point (:8081)
│       ├── Models.kt                     # Server DTO Models
│       └── Routing.kt                    # REST API Endpoint Handlers
│
└── TECHNICAL_DOCUMENTATION.md            # Master Technical Specification & Roadmap
```

---

## 🚀 How to Run the Project

### Prerequisites
* **Android Studio**: Ladybug (2024.2.1) or newer
* **JDK**: Java 17 / Java 21
* **Android SDK**: Min SDK 28 (Android 9.0) | Target SDK 37

### 1. Start the Ktor Backend Web Server
Open Terminal or Android Studio Gradle tab and run:
```bash
./gradlew :server:run
```
*(Or open `server/src/main/kotlin/.../backend/Application.kt` and click the green Play ▶️ button next to `fun main()`)*  
The server will start listening at **`http://localhost:8081`**!

### 2. Run the Android App
1. Connect an Android Device or start an Emulator.
2. Click **Run 'app'** (`Shift + F10`) in Android Studio.
3. Use test credentials for instant login:
   * **Phone Number**: `9999999999`
   * **OTP Code**: `123456`

---

## 📄 License
Distributed under the MIT License. See `LICENSE` for details.
