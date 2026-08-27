# RouteRunner Driver

Native Android delivery-driver MVP built with Kotlin and Jetpack Compose.

## Architecture

The app follows MVVM and Clean Architecture:

- `domain/model`: framework-independent delivery entities
- `domain/repository`: repository contracts
- `domain/usecase`: focused business operations
- `data/repository`: replaceable in-memory data sources for the MVP
- `presentation`: immutable `DriverUiState` and lifecycle-aware ViewModel
- Compose screens observe state and emit user events; they do not access repositories

## Included

- Driver ID and PIN sign-in
- Animated map-first route dashboard with numbered stops
- Route optimization feedback and prominent start-route action
- Daily route progress, next-stop focus, and expandable stop list
- Customer, address, time window, notes, and package details
- Simulated package scanner (ready to replace with CameraX/ML Kit)
- Delivered and attempted-delivery workflows
- Recipient name, photo confirmation, and delivery notes UI
- In-session route status updates
- Polished animated login, screen transitions, and proof-of-delivery states
- Manifest scan/import simulation with CSV, photo, and voice entry choices
- Manual delivery or pickup stop creation
- Reverse-order vehicle loading with parcel-by-parcel scanning
- Active turn-by-turn navigation simulation and arrival workflow
- Delivery activity history with attempted-stop tracking and undo
- Screenshot-matched expandable route cards with ETA, distance, delivery/pickup state, navigate, complete, and skip actions
- Proof-of-delivery checklist with outcome, required reason, signature, photo, notes, GPS status, and gated confirmation
- Animated splash and route-motion graphic
- Language and industry personalization onboarding
- Mobile-number authentication with OTP verification flow
- Original command-center dashboard with live route, insights, timeline, and shortcuts
- Responsive map workspace restored to avoid clipped buttons and oversized expandable cards
- Functional onboarding localization for English, Hindi, Kannada, Tamil, French, and Spanish
- Color-coded language and industry choices with responsive weighted lists
- Meaningful splash story showing depot loading, optimized delivery progress, and proof synchronization

Camera OCR, live traffic-aware optimization, and embedded turn-by-turn maps are represented by local simulations in this MVP and can be connected to ML Kit, a routing API, and Google Navigation SDK.

## Run

Open this folder in Android Studio Ladybug or newer, allow Gradle sync, select an Android 8+ emulator/device, and run the `app` configuration.

Demo credentials: enter any driver ID and any PIN with at least four characters.

## Production next steps

Replace sample data with an authenticated API, persist data using Room, queue offline sync with WorkManager, add CameraX barcode/photo capture, integrate navigation, encrypt customer data, and add dispatcher/admin tools.
