# 💍 WedPlan - Complete Wedding Planning Android App

<div align="center">

![WedPlan Logo](https://img.shields.io/badge/WedPlan-Wedding%20Planning%20App-D4A574?style=for-the-badge&logo=android)

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin)](https://kotlinlang.org)
[![Material Design](https://img.shields.io/badge/Design-Material%20Design%203-1976D2?style=flat-square&logo=material-design)](https://m3.material.io)
[![Room Database](https://img.shields.io/badge/Database-Room-4285F4?style=flat-square&logo=sqlite)](https://developer.android.com/training/data-storage/room)

*A sophisticated, production-ready Android application for comprehensive wedding planning with elegant UI/UX and modern architecture.*

</div>

## 🌟 Overview

WedPlan is a complete wedding planning solution built with modern Android development practices. It features a luxurious wedding theme, comprehensive planning tools, and seamless user experience designed for couples planning their perfect wedding day.

## ✨ Key Features

### 🔐 Authentication System
- **SMS OTP Verification**: Custom phone number authentication with OTP
- **Demo Mode**: Built-in demo OTP (123456) for testing
- **Secure Sessions**: User session management with SharedPreferences

### 📋 Wedding Checklist
- **Task Management**: Add, edit, and complete wedding tasks
- **Priority System**: High, Medium, Low priority indicators
- **Modern UI**: Clean checkbox design with green completion states
- **Confirmation Dialogs**: Prevent accidental task completion
- **Categories**: Organize tasks by wedding planning categories

### 🏛️ Venue Discovery
- **5 Demo Venues**: Curated selection with detailed information
- **Custom Images**: Vector drawable venue images (v1-v5)
- **Smart Filtering**: Filter by budget range and guest capacity
- **Detailed Views**: Venue descriptions, amenities, ratings, and pricing
- **Location Information**: Venue locations across major Indian cities

### 💰 Budget Management
- **Budget Tracking**: Monitor wedding expenses and budget allocation
- **Real-time Updates**: Dynamic budget calculations
- **Category Breakdown**: Expense categorization for better planning

### 📊 Analytics Dashboard
- **Progress Tracking**: Visual representation of planning progress
- **Task Analytics**: Completion statistics and insights
- **Modern Reports**: Clean, wedding-themed analytics interface

## 🏗️ Technical Architecture

### Architecture Pattern
- **MVVM (Model-View-ViewModel)**: Clean separation of concerns
- **Repository Pattern**: Centralized data management
- **Room Database**: Local data persistence with SQLite
- **LiveData & Observers**: Reactive UI updates
- **Kotlin Coroutines**: Asynchronous operations

### Project Structure
```
app/src/main/java/com/chaitany/wedplanworld/
├── auth/                           # Authentication Module
│   └── SimpleAuthActivity.kt       # Phone + OTP authentication
├── features/                       # Feature Modules
│   ├── home/                      # Dashboard & Navigation
│   │   ├── HomeFragment.kt        # Main dashboard with cards
│   │   └── MainActivity.kt        # Bottom navigation container
│   ├── checklist/                 # Wedding Checklist
│   │   ├── ChecklistFragment.kt   # Task list interface
│   │   ├── ChecklistViewModel.kt  # Business logic
│   │   └── ChecklistAdapter.kt    # RecyclerView adapter
│   ├── venues/                    # Venue Discovery
│   │   ├── VenuesFragment.kt      # Venue browsing interface
│   │   ├── VenuesViewModel.kt     # Venue data management
│   │   └── VenuesAdapter.kt       # Venue list adapter
│   ├── guests/                    # Guest Management
│   │   ├── GuestsFragment.kt      # Guest list interface
│   │   └── GuestsViewModel.kt     # Guest data logic
│   └── budget/                    # Budget Calculator
│       └── BudgetFragment.kt      # Budget tracking interface
├── data/                          # Data Layer
│   ├── database/                  # Room Database
│   │   ├── AppDatabase.kt         # Database configuration
│   │   └── entities/              # Data entities
│   ├── dao/                       # Data Access Objects
│   │   ├── ChecklistDao.kt        # Checklist operations
│   │   ├── VenueDao.kt           # Venue operations
│   │   └── GuestDao.kt           # Guest operations
│   └── repository/                # Repository Layer
│       └── WedPlanRepository.kt   # Centralized data access
└── utils/                         # Utility Classes
    └── [Various utility classes]
```

## 🎨 Design System

### Wedding Theme Color Palette
```xml
<!-- Primary Wedding Colors -->
<color name="wedding_primary">#D4A574</color>          <!-- Warm Gold -->
<color name="wedding_secondary">#F5E6D3</color>        <!-- Champagne -->
<color name="wedding_accent">#8B4513</color>           <!-- Saddle Brown -->

<!-- Background & Surface Colors -->
<color name="wedding_background">#FFFEF7</color>       <!-- Warm White -->
<color name="wedding_surface">#FAF7F0</color>          <!-- Cream -->
<color name="wedding_card">#FFFFFF</color>             <!-- Pure White -->

<!-- Text Colors -->
<color name="wedding_text_primary">#3E2723</color>     <!-- Dark Brown -->
<color name="wedding_text_secondary">#6D4C41</color>   <!-- Medium Brown -->

<!-- Status & Action Colors -->
<color name="wedding_success">#4CAF50</color>          <!-- Green -->
<color name="wedding_rose_gold">#E8B4B8</color>        <!-- Rose Gold -->
<color name="wedding_blush">#F7CAC9</color>            <!-- Blush Pink -->
```

### Design Principles
- **Elegant Typography**: Clean, readable fonts with proper hierarchy
- **Consistent Spacing**: 16dp padding, 4dp margins for unified layout
- **Modern Cards**: Rounded corners (12dp), subtle elevation (4dp)
- **Wedding Theme**: Warm golds, champagne, and elegant browns throughout
- **Accessibility**: High contrast ratios and touch-friendly sizes (44dp minimum)

## 🛠️ Technology Stack

### Core Technologies
- **Language**: Kotlin 1.9+ with Coroutines
- **UI Framework**: Android XML Layouts with Material Design 3
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room Database with SQLite
- **Image Loading**: Glide for efficient image handling
- **Authentication**: Custom SMS OTP implementation

### Key Dependencies
```kotlin
// Core Android
implementation "androidx.core:core-ktx:1.12.0"
implementation "androidx.appcompat:appcompat:1.6.1"
implementation "com.google.android.material:material:1.11.0"

// Architecture Components
implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0"
implementation "androidx.lifecycle:lifecycle-livedata-ktx:2.7.0"
implementation "androidx.navigation:navigation-fragment-ktx:2.7.6"

// Room Database
implementation "androidx.room:room-runtime:2.6.1"
implementation "androidx.room:room-ktx:2.6.1"
kapt "androidx.room:room-compiler:2.6.1"

// Image Loading
implementation "com.github.bumptech.glide:glide:4.16.0"
```

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Hedgehog (2023.1.1) or later
- **Android SDK**: API 24+ (Android 7.0)
- **Kotlin**: 1.9+
- **Gradle**: 8.0+

### Quick Setup

1. **Clone & Open**
   ```bash
   git clone <repository-url>
   cd WedPlanWorld
   # Open in Android Studio
   ```

2. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

3. **Demo Authentication**
   - Use any 10-digit phone number
   - Enter demo OTP: `123456`
   - Start planning your wedding!

### Project Configuration
- **Target SDK**: 34 (Android 14)
- **Min SDK**: 24 (Android 7.0)
- **Compile SDK**: 34
- **Build Tools**: 34.0.0

## 📊 Database Schema

### Room Database Entities

```kotlin
// Checklist Entity
@Entity(tableName = "checklist_items")
data class ChecklistItem(
    @PrimaryKey val id: String,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val priority: Priority,
    val category: String,
    val createdAt: Long
)

// Venue Entity
@Entity(tableName = "venues")
data class Venue(
    @PrimaryKey val id: String,
    val name: String,
    val location: String,
    val description: String,
    val imageUrl: String,
    val minPrice: Double,
    val maxPrice: Double,
    val capacity: Int,
    val rating: Float,
    val amenities: List<String>
)

// Guest Entity
@Entity(tableName = "guests")
data class Guest(
    @PrimaryKey val id: String,
    val name: String,
    val email: String?,
    val phone: String?,
    val status: GuestStatus,
    val createdAt: Long
)
```

## 📱 User Journey

### 🔐 Authentication Flow
1. **Phone Input**: Enter 10-digit mobile number
2. **OTP Verification**: Enter 6-digit OTP (use 123456 for demo)
3. **Welcome Screen**: Personalized greeting with user's name

### 🏠 Home Dashboard
- **Modern Cards**: Four main feature cards with elegant design
- **Quick Stats**: Real-time progress indicators
- **Navigation**: Seamless bottom navigation between features

### 📋 Wedding Planning Features
1. **Checklist Management**
   - Add custom wedding tasks
   - Set priorities (High/Medium/Low)
   - Mark tasks complete with confirmation
   - Visual progress tracking

2. **Venue Discovery**
   - Browse 5 curated demo venues
   - Filter by budget and capacity
   - View detailed venue information
   - Custom vector images for each venue

3. **Guest Management**
   - Add wedding guests
   - Track RSVP status
   - Manage contact information

4. **Budget Tracking**
   - Monitor wedding expenses
   - Category-wise budget breakdown
   - Real-time calculations

## 🎯 Key Implementation Highlights

### 🔧 Architecture Decisions
- **No Dependency Injection**: Clean manual dependency management
- **Single Activity**: Fragment-based navigation with bottom navigation
- **Repository Pattern**: Centralized data access layer
- **MVVM**: Clear separation between UI and business logic

### 🎨 UI/UX Excellence
- **Material Design 3**: Modern components with wedding theme
- **Consistent Design**: Unified color palette and typography
- **Responsive Layout**: Optimized for various screen sizes
- **Accessibility**: Touch-friendly sizes and high contrast

### 📱 Mobile-First Features
- **Offline Support**: Local Room database for offline functionality
- **Performance**: Efficient image loading with Glide
- **Memory Management**: Proper lifecycle handling
- **Error Handling**: Graceful error states and user feedback

### 🔒 Security & Privacy
- **Local Storage**: Secure SharedPreferences for user sessions
- **Data Validation**: Input validation and sanitization
- **Permission Handling**: Proper SMS permissions management

## 🎨 Customization Guide

### Theme Customization
```xml
<!-- Update colors in res/values/colors.xml -->
<color name="wedding_primary">#YOUR_COLOR</color>

<!-- Modify themes in res/values/themes.xml -->
<style name="Theme.WedPlanWorld" parent="Theme.Material3.DayNight">
    <item name="colorPrimary">@color/wedding_primary</item>
</style>
```

### Adding New Features
1. Create feature package in `features/`
2. Implement Fragment + ViewModel + Adapter
3. Add to bottom navigation
4. Update repository and database entities

### Venue Customization
- Add venue images to `res/drawable/`
- Update `VenuesViewModel.createSampleVenues()`
- Modify venue filtering logic in `applyFilters()`

## ✅ Feature Checklist

### 🔐 Authentication
- [x] SMS OTP verification with SmsManager
- [x] Demo OTP (123456) for testing
- [x] User session management
- [x] Secure logout functionality

### 📋 Wedding Checklist
- [x] Add/edit/delete tasks
- [x] Priority system (High/Medium/Low)
- [x] Task completion with confirmation
- [x] Modern checkbox UI design
- [x] Category organization

### 🏛️ Venue Management
- [x] 5 demo venues with details
- [x] Custom vector images (v1-v5)
- [x] Budget and capacity filtering
- [x] Venue details and amenities
- [x] Location information

### 💰 Budget & Analytics
- [x] Budget tracking system
- [x] Expense categorization
- [x] Progress analytics
- [x] Real-time calculations

### 🎨 UI/UX
- [x] Wedding theme color palette
- [x] Material Design 3 components
- [x] Responsive design
- [x] Modern card layouts
- [x] Consistent typography

## 🚀 Production Status

**Build Status**: ✅ Successful  
**Test Coverage**: Comprehensive manual testing  
**Performance**: Optimized for smooth user experience  
**Accessibility**: Touch-friendly and high contrast  
**Documentation**: Complete with setup instructions  

## 📞 Support

For questions or issues:
1. Check the documentation above
2. Review the code comments
3. Test with demo OTP: `123456`

## 📄 License

This project demonstrates modern Android development practices for wedding planning applications.

---

<div align="center">

**Built with ❤️ for couples planning their perfect wedding day**

*WedPlan - Making wedding planning beautiful and effortless*

</div>
