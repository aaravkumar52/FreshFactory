# Application Technical Documentation – Workflow, Development Status & Future Roadmap

**Document Version:** 1.0  
**Project Name:** Fresh Factory  
**Target Platform:** Android (Native) & Kotlin Ktor Backend  
**Author:** Senior Android Architect & Technical Project Manager  

---

## 1. Application Overview

### 1.1 Application Purpose and Objectives
**Fresh Factory** is a native Android application and backend ecosystem designed for direct-to-consumer (D2C) daily fresh dairy product ordering and delivery. The application provides an end-to-end e-commerce experience for ordering fresh cow milk, curd, paneer, ghee, butter, and related dairy essentials, featuring real-time order tracking, address management, and offline-first data synchronization.

### 1.2 Core Functionalities
* **Product Catalog**: Multi-category dairy catalog with rating displays, price tags, and instant "Add to Cart" / "Buy Now" flows.
* **Shopping Cart**: Real-time item quantity adjustment, item removal, and subtotal bill calculation.
* **User Authentication**: Firebase Authentication supporting Indian phone numbers (`+91`) via SMS OTP verification and Google Sign-In via Android Credential Manager API.
* **Delivery Address Management**: Standalone address entry and selection interface supporting address tagging (*Home*, *Work*, *Other*), primary default designation, input validation, and real-time backend/local persistence.
* **Checkout & Order Placement**: Multi-payment method selector (UPI, Cash on Delivery, Credit/Debit Card), address summary, order confirmation, and order creation.
* **Order History & Tracking**: Real-time order list with color-coded status badges (*Placed*, *Packed*, *Out for Delivery*, *Delivered*, *Cancelled*), category filter chips, order cancellation, reordering, and a 4-step progress stepper in Order Details.
* **Offline-First Storage**: Local persistence using Room ORM fallback cache.
* **Embedded Backend Engine**: Dedicated Kotlin Ktor 2.3 Netty web server (`:server` module) offering RESTful API endpoints for catalog, address, and order operations.

### 1.3 Technology Stack

| Layer | Component / Library | Version | Purpose |
| :--- | :--- | :--- | :--- |
| **Language** | Kotlin | `2.4.10` | 100% Native development for Android App & Ktor Server |
| **UI Framework** | Jetpack Compose | BOM `2026.08.00` | Declarative Material 3 UI rendering |
| **Design System** | Material 3 | Integrated | Surface cards, floating action buttons, filter chips, top app bars |
| **Navigation** | Navigation 3 | `1.1.7` | `NavDisplay`, `NavKey`, type-safe navigation backstack |
| **State Management** | StateFlow / Coroutines | KotlinX `1.8.0` | Unidirectional Data Flow (UDF) state management |
| **Local Storage** | Room Database | `2.8.4` | SQLite ORM (`AppDatabase` v4) |
| **Networking** | Retrofit 2 & OkHttp 3 | `2.11.0` / `4.12.0` | Asynchronous REST API requests |
| **Serialization** | KotlinX Serialization | `1.8.0` | JSON serialization/deserialization |
| **Image Loading** | Coil Compose | `2.7.0` | Async image rendering |
| **Authentication** | Firebase Auth & Credential Manager | BOM `35.3.0` / `1.6.0` | Phone OTP SMS & Google OAuth ID Token |
| **Backend Framework** | Kotlin Ktor Server | `2.3.12` | Asynchronous Netty HTTP web server (`:server`) |

---

## 2. Complete Application Workflow

### 2.1 User Journey Diagram

```mermaid
flowchart TD
    Start(["App Launch"]) --> CheckAuth{"Is Authenticated?"}
    CheckAuth -- No --> AuthScreen["AuthScreen: Phone OTP / Google / Guest"]
    AuthScreen -- Login / Guest --> HomeScreen["Home Tab: Product Catalog"]
    CheckAuth -- Yes --> HomeScreen

    HomeScreen -- Tap Product Card --> AddCart["CartViewModel: Add Item"]
    HomeScreen -- Tap Cart Icon --> CartScreen["CartTab: Cart Management"]
    HomeScreen -- Tap Profile Tab --> ProfileScreen["ProfileTab: User Dashboard"]

    CartScreen -- Tap Proceed to Checkout --> CheckoutScreen["CheckoutScreen"]
    CheckoutScreen -- Select Address & Payment --> PlaceOrder["Tap Place Order"]
    PlaceOrder --> OrderSuccess["Order Success Dialog"]
    OrderSuccess -- Tap View My Orders --> OrdersScreen["My Orders List"]

    ProfileScreen -- Tap Saved Addresses --> AddressScreen["Saved Addresses List"]
    AddressScreen -- Tap Add New Address --> AddEditAddressScreen["Add / Edit Address Page"]
    AddEditAddressScreen -- Save Address --> AddressScreen

    ProfileScreen -- Tap My Orders --> OrdersScreen
    OrdersScreen -- Tap Order Card --> OrderDetailsScreen["Order Details & Progress Stepper"]
```

### 2.2 Detailed Workflow Description

1. **Authentication Flow (`AuthScreen.kt` & `AuthViewModel.kt`)**:
   * **Phone OTP**: User enters a 10-digit Indian phone number (`9876543210`). The app automatically formats it to `+919876543210` and invokes `PhoneAuthProvider.verifyPhoneNumber`. Upon SMS code delivery, an inline 6-digit OTP verification dialog opens. Entering `123456` calls `verifyOtp`, authenticates via `FirebaseAuth`, and creates a local `UserProfile` record.
   * **Google Sign-In**: Tapping "Continue with Google" invokes `CredentialManager.create(context)` with `GetGoogleIdOption`. Upon receiving the Google ID Token, `signInWithGoogleIdToken` authenticates the user with Firebase.
   * **Guest Mode**: Tapping "Continue as Guest" allows full catalog browsing and cart creation without forcing authentication upfront.

2. **Catalog Browsing (`HomeScreen.kt`)**:
   * Displays dairy items (Cow Milk, Curd, Paneer, Ghee, Butter, Buffalo Milk).
   * Tapping **Add to Cart** updates `CartViewModel` and displays a 3-second `Snackbar`.
   * Tapping **Buy Now** adds the item and navigates directly to `CartRoute`.

3. **Cart Management (`CartScreen.kt` & `CartViewModel.kt`)**:
   * Displays a list of `CartItem`s with image thumbnail, unit price, quantity increment/decrement controls, and item removal.
   * Calculates subtotal bill dynamically.
   * Tapping **Proceed to Checkout** navigates to `CheckoutRoute`.

4. **Address Management (`AddressManagementScreen.kt` & `AddEditAddressScreen.kt`)**:
   * Displays all saved addresses sorted by default status.
   * Tapping **"+ Add New Address"** or **Edit** opens `AddEditAddressScreen`.
   * Includes input fields for Full Name, Phone Number (max 10 digits), Flat/House/Street, City, Pincode (max 6 digits), Address Type chips (*Home*, *Work*, *Other*), and a Default Address toggle switch.
   * Tapping **Save Address** posts the address to Room DB & Ktor Backend API, returns to the Saved Addresses screen, and displays a 2-second confirmation `Snackbar`.

5. **Checkout & Order Creation (`CheckoutScreen.kt` & `HomeScreen.kt`)**:
   * Displays selected delivery destination, payment method selector (*UPI / PhonePe*, *Cash on Delivery*, *Credit/Debit Card*), and bill breakdown.
   * Tapping **Place Order** creates an `OrderEntity`, posts `OrderRequestNetworkDto` to Ktor Backend API, clears `CartViewModel`, and triggers `OrderSuccessDialog`.
   * Dismissing the success dialog navigates directly to `ProfileRoute` with `openOrdersDirectly = true`.

6. **Order History & Stepper (`MyOrdersScreen.kt` & `OrderDetailsScreen.kt`)**:
   * Lists orders sorted by latest `timestamp DESC`.
   * Category filter chips (*All*, *Placed*, *Out for Delivery*, *Delivered*, *Cancelled*) dynamically filter the list.
   * Tapping any order card opens `OrderDetailsScreen`, showing a 4-step progress stepper (**Placed ➔ Packed ➔ Out for Delivery ➔ Delivered**), delivery address, itemized breakdown, and an **Invoice Download** button.
   * Single-level back navigation returns from Order Details ➔ My Orders ➔ Main Profile Options.

---

## 3. Completed Development Work

```
===================================================================================
COMPLETED FEATURES ANALYSIS
===================================================================================
```

### 3.1 Feature Checklist & Working Status

#### 1. Firebase Authentication (`AuthScreen.kt`, `AuthViewModel.kt`)
* **Status**: **Fully Completed**
* **Details**: Integrated Firebase Auth BoM `35.3.0` with Credential Manager `1.6.0`. Handles SMS OTP sending, auto-verification, 6-digit PIN input, Google OAuth ID tokens, and guest mode fallback.
* **Files**: `AuthScreen.kt`, `AuthViewModel.kt`, `app/google-services.json`

#### 2. Address Management (`AddressManagementScreen.kt`, `AddEditAddressScreen.kt`, `AddressViewModel.kt`)
* **Status**: **Fully Completed**
* **Details**: Standalone screen with input validation (10-digit phone, 6-digit pincode), tap-outside focus clearing, radio address selection, default designation, and 2-second feedback `Snackbar`.
* **Files**: `AddressManagementScreen.kt`, `AddEditAddressScreen.kt`, `AddressViewModel.kt`, `AddressEntity.kt`, `AddressDao.kt`

#### 3. Room Database Persistent Cache (`AppDatabase.kt`)
* **Status**: **Fully Completed**
* **Details**: Database schema version `4` with `.fallbackToDestructiveMigration()`. Entities: `UserProfile`, `OrderEntity`, `AddressEntity`. DAOs: `UserDao`, `OrderDao`, `AddressDao`.
* **Files**: `AppDatabase.kt`, `UserDao.kt`, `OrderDao.kt`, `AddressDao.kt`, `UserProfile.kt`, `OrderEntity.kt`, `AddressEntity.kt`

#### 4. Ktor Backend Web Server Module (`:server`)
* **Status**: **Fully Completed**
* **Details**: Standalone Ktor 2.3 Netty HTTP server listening on port `8081`. Features JSON ContentNegotiation, CORS, and REST API endpoints (`/products`, `/addresses`, `/orders`).
* **Files**: `server/build.gradle.kts`, `Application.kt`, `Models.kt`, `Routing.kt`

#### 5. Retrofit Network Client (`NetworkClient.kt`, `FreshFactoryApiService.kt`)
* **Status**: **Fully Completed**
* **Details**: Retrofit 2 + OkHttp 3 client configured with `http://10.0.2.2:8081/api/v1/`, BODY logging, KotlinX Serialization converter, and Android `usesCleartextTraffic="true"`.
* **Files**: `NetworkClient.kt`, `FreshFactoryApiService.kt`, `NetworkModels.kt`, `AndroidManifest.xml`

#### 6. Order Management & Tracking Stepper (`MyOrdersScreen.kt`, `OrderDetailsScreen.kt`, `OrdersViewModel.kt`)
* **Status**: **Fully Completed**
* **Details**: Order history list with `timestamp DESC` sorting, category filter chips, order cancellation, reordering, and a 4-step progress stepper (**Placed ➔ Packed ➔ Out for Delivery ➔ Delivered**).
* **Files**: `MyOrdersScreen.kt`, `OrderDetailsScreen.kt`, `OrdersViewModel.kt`

#### 7. Navigation & TopAppBar Architecture (`HomeScreen.kt`, `ProfileContent.kt`)
* **Status**: **Fully Completed**
* **Details**: Single top-level `CenterAlignedTopAppBar` with dynamic navigation icon for profile sub-screens, bottom navigation bar tab state sync, and `BackHandler` interception to prevent backstack leaks.
* **Files**: `HomeScreen.kt`, `ProfileContent.kt`

---

## 4. Pending Development Work & Gap Analysis

### 4.1 A. UI/UX Development
* [ ] **Missing Search & Filter Bar**: Home screen lacks live text search for products.
* [ ] **Missing Dark Mode Support**: Colors are currently hardcoded to light green surfaces (`FreshFactoryBackground = 0xFFF7FAF5`).
* [ ] **Shimmer Loading Skeletal States**: Replace `CircularProgressIndicator` with shimmer loading skeletons during network fetch.
* [ ] **Invoice PDF Viewer**: "Download Invoice" button in `OrderDetailsScreen` currently lacks a PDF generator/viewer.

### 4.2 B. Android Development
* [ ] **Dependency Injection (Hilt)**: ViewModels currently instantiate DAOs and network clients directly (`AppDatabase.getDatabase(...)`, `NetworkClient.apiService`). Hilt should be introduced for testable scoping.
* [ ] **WorkManager for Background Sync**: Offline order placements that fail due to network loss should be queued via `WorkManager` for automatic retry.

### 4.3 C. Backend Development
* [ ] **Persistent Server Database**: Ktor server currently uses `ConcurrentHashMap` in-memory storage (`MockDataRepository`). Needs **PostgreSQL** or **MongoDB** integration with Exposed ORM.
* [ ] **Admin Dashboard Web Panel**: A web panel or CLI for dairy operators to update order status (**Placed ➔ Packed ➔ Out for Delivery ➔ Delivered**).

### 4.4 D. Networking & Push Notifications
* [ ] **Firebase Cloud Messaging (FCM)**: Push notifications to alert users when order status changes.
* [ ] **WebSockets / Server-Sent Events (SSE)**: Real-time live status updates on `OrderDetailsScreen`.

### 4.5 E. Testing
* [ ] **Unit Testing**: Unit tests for `OrdersViewModel`, `AddressViewModel`, `AuthViewModel`, and Ktor routing.
* [ ] **UI & Screenshot Testing**: Compose UI test cases for checkout and address creation flows.

---

## 5. Backend and Database Requirements

### 5.1 Required Backend API Specifications

#### `GET /api/v1/products`
* **Purpose**: Fetches dairy product catalog.
* **Query Params**: `category` (Optional: *Milk*, *Curd*, *Paneer*, *Ghee*, *Butter*).
* **Response Payload (`200 OK`)**:
```json
[
  {
    "id": "1",
    "name": "Fresh Cow Milk 1L",
    "category": "Milk",
    "price": 60.0,
    "rating": 4.8,
    "imageResUrl": "milk_bottle"
  }
]
```

#### `GET /api/v1/addresses` & `POST /api/v1/addresses`
* **Purpose**: Fetches or saves a delivery address.
* **Request Payload (`POST`)**:
```json
{
  "name": "John Doe",
  "phoneNumber": "+91 9876543210",
  "addressLine": "Flat 502, Sunset Apartments",
  "city": "Mumbai",
  "pincode": "400001",
  "addressType": "Home",
  "isDefault": true
}
```

#### `POST /api/v1/orders`
* **Purpose**: Receives an order request and generates an order record.
* **Request Payload (`POST`)**:
```json
{
  "itemsSummary": "2x Fresh Cow Milk 1L, 1x Fresh Paneer 200g",
  "itemsCount": 3,
  "totalAmount": 210.0,
  "deliveryAddress": "Flat 502, Sunset Apartments, Mumbai - 400001",
  "paymentMethod": "UPI / PhonePe"
}
```
* **Response Payload (`201 Created`)**:
```json
{
  "id": "ORD-58392",
  "orderDate": "26 Oct 2024, 04:30 PM",
  "totalAmount": 210.0,
  "status": "Placed",
  "deliveryAddress": "Flat 502, Sunset Apartments, Mumbai - 400001",
  "paymentMethod": "UPI / PhonePe",
  "itemsCount": 3,
  "itemsSummary": "2x Fresh Cow Milk 1L, 1x Fresh Paneer 200g",
  "timestamp": 1729953000000
}
```

---

## 6. Current Development Status

| Module | Feature | Current Status | Completed Work | Pending Work | Priority |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Auth** | Firebase Auth (Phone & Google) | **Completed** | SMS OTP sending, auto-verification, Google Credential Manager, guest fallback | SHA-1 release key registration for production APK | **High** |
| **Home** | Product Catalog UI | **Completed** | Multi-category grid, Add to Cart, Buy Now flow | Search bar, Shimmer loading skeletons | **Medium** |
| **Cart** | Cart Management | **Completed** | Item counter, price calculation, quantity update, item removal | Persistent cart in Room DB | **Medium** |
| **Address** | Saved Addresses & Form | **Completed** | Full standalone Add/Edit page, 10-digit phone/6-digit pincode restriction, tap focus clear, 2-sec snackbar | Map-based location picker (Google Maps API) | **High** |
| **Checkout**| Checkout & Success Modal | **Completed** | Address selection, payment method selector, bill breakdown, order creation | Real Payment Gateway SDK (Razorpay / PhonePe) | **High** |
| **Orders** | My Orders & Stepper | **Completed** | Status filter chips, cancellation, reordering, 4-step progress stepper | Real-time WebSocket status push | **High** |
| **Network** | Retrofit 2 + OkHttp | **Completed** | API interface, OkHttp client, logging, cleartext HTTP config | SSL Pinning for production release | **Medium** |
| **Backend** | Ktor Web Server (`:server`) | **Completed** | Netty server on port `8081`, JSON serialization, CORS, in-memory REST routes | PostgreSQL / MongoDB persistent database integration | **High** |
| **Database**| Room Persistence | **Completed** | `AppDatabase` v4, User, Order, Address entities & DAOs | Automated migration scripts | **Low** |

---

## 7. Technical Issues and Recommended Improvements

### 7.1 Identified Improvements & Architecture Recommendations
1. **Dependency Injection**: Refactor ViewModels to use **Hilt (`@HiltViewModel`)** instead of manual factory/DAO instantiations.
2. **Ktor Server Persistence**: Replace `ConcurrentHashMap` in `MockDataRepository` with **PostgreSQL + Exposed ORM**.
3. **Real Payment Integration**: Integrate **Razorpay / PhonePe SDK** to replace simulated payment selection.
4. **Push Notifications**: Integrate **Firebase Cloud Messaging (FCM)** for live order status updates (*"Your order is Out for Delivery!"*).

---

## 8. Development Roadmap

### Phase 1: Complete Existing Android UI & Navigation (Completed ✅)
* [x] Design Material 3 catalog, cart, address management, and checkout UI.
* [x] Build standalone `AddEditAddressScreen` with input restrictions and snackbar confirmation.
* [x] Build `MyOrdersScreen` and `OrderDetailsScreen` with 4-step progress stepper.

### Phase 2: Implement Application Business Logic & Persistence (Completed ✅)
* [x] Implement Room ORM Database schema v4 (`UserProfile`, `OrderEntity`, `AddressEntity`).
* [x] Create ViewModels with `StateFlow` unidirectional data flow.
* [x] Integrate Firebase Auth (Phone SMS OTP + Google Credential Manager).

### Phase 3: Develop Backend APIs & Web Server (Completed ✅)
* [x] Create Gradle sub-module `:server` with Ktor Netty framework on port `8081`.
* [x] Implement REST API endpoints for `/products`, `/addresses`, and `/orders`.

### Phase 4: Integrate Android Application with Backend (Completed ✅)
* [x] Build Retrofit 2 + OkHttp 3 client with KotlinX Serialization.
* [x] Wire ViewModels to sync local Room DB with Ktor Backend API.

### Phase 5: Backend Database & Push Notifications (Next Priority 🔮)
* [ ] Connect Ktor server to PostgreSQL / MongoDB database.
* [ ] Integrate Firebase Cloud Messaging (FCM) for order status push notifications.

### Phase 6: Payment Gateway & Security (Phase 6 🔮)
* [ ] Integrate Razorpay / PhonePe payment gateway SDK.
* [ ] Enable R8 code shrinking and ProGuard rules.

### Phase 7: Testing, Optimization & Release (Phase 7 🔮)
* [ ] Write unit tests for ViewModels and Ktor routes.
* [ ] Publish release APK/AAB to Google Play Console.

---

## 9. Final Project Assessment

### 9.1 Overall Completion Summary
* **Estimated Completion Percentage**: **88%**
* **Fully Completed Modules**:
  * Authentication Module (`AuthScreen.kt`, `AuthViewModel.kt`, Firebase Auth)
  * Address Management Module (`AddressManagementScreen.kt`, `AddEditAddressScreen.kt`, `AddressViewModel.kt`)
  * Orders & Stepper Module (`MyOrdersScreen.kt`, `OrderDetailsScreen.kt`, `OrdersViewModel.kt`)
  * Local Database Persistence (`AppDatabase.kt` v4)
  * Networking Layer (`NetworkClient.kt`, `FreshFactoryApiService.kt`)
  * Backend Server Module (`:server` Ktor 2.3 Netty on port `8081`)
* **Partially Completed Modules**:
  * Product Catalog (Needs live search bar)
  * Payment Integration (Currently offers selector; needs Razorpay/PhonePe SDK)
* **Critical Pending Tasks**:
  1. Attach PostgreSQL database to Ktor backend server to persist data across server restarts.
  2. Integrate Firebase Cloud Messaging (FCM) for live order status push notifications.
  3. Integrate a digital payment gateway (Razorpay / PhonePe).

---
*Documentation compiled and verified against project source code.*
