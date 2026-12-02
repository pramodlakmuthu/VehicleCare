# 🚗 VehicleCare – Vehicle Maintenance Tracker

VehicleCare is an Android mobile application developed to help car owners manage their vehicle information and keep track of important maintenance activities.

The application allows users to manage vehicle details, maintain service records, create maintenance reminders, and track important document expiry dates in one place.

## 📱 Project Overview

- **Project Name:** VehicleCare – Vehicle Maintenance Tracker
- **Platform:** Android
- **Programming Language:** Java
- **Development Environment:** Android Studio
- **Database:** SQLite
- **Application Type:** Mobile Application
- **Target:** Car Owners

## ✨ Main Features

### 1. Dashboard
- View the total number of registered vehicles.
- View the total number of service records.
- View the total number of maintenance reminders.
- View the total number of vehicle documents.

### 2. Vehicle Management
- Add new vehicle details.
- View registered vehicles.
- View individual vehicle information.
- Delete vehicle records.

### 3. Service History Management
- Add vehicle service records.
- View previous service details.
- Edit existing service records.
- Delete service records.

### 4. Maintenance Reminders
- Add maintenance reminders.
- Select reminder dates.
- View saved reminders.
- Edit and delete reminders.

### 5. Document Expiry Tracker
- Add vehicle documents.
- Track document expiry dates.
- View document expiry status.
- Edit and delete document records.

Supported document types:
- Insurance
- Revenue Licence
- Emission Test Certificate

The application identifies document statuses as:
- **Valid**
- **Expiring Soon**
- **Expired**

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application development |
| Android Studio | Development environment |
| XML | User interface design |
| SQLite | Local database management |
| Android SDK | Android application development |

## 🗄️ Database Design

VehicleCare uses an SQLite database named `vehiclecare.db`.

The database contains four main tables:

1. **vehicles** – Stores vehicle information.
2. **service_records** – Stores vehicle service history.
3. **maintenance_reminders** – Stores maintenance reminders.
4. **vehicle_documents** – Stores vehicle document details and expiry dates.

Foreign key relationships connect the records to their relevant vehicles. The application also uses `ON DELETE CASCADE` to remove related records when a vehicle is deleted.

## ⚙️ Installation and Setup

Follow these steps to run the project:

1. Install Android Studio.
2. Clone or download this repository.
3. Open Android Studio.
4. Select **Open** and choose the VehicleCare project folder.
5. Wait for Gradle Sync to complete.
6. Connect an Android device or start an emulator.
7. Click the **Run** button to install and launch the application.

## 🧪 Testing

The following application functions have been tested:

- Adding, viewing, and deleting vehicles.
- Adding, viewing, editing, and deleting service records.
- Adding, viewing, editing, and deleting maintenance reminders.
- Adding, viewing, editing, and deleting vehicle documents.
- Checking document expiry statuses.
- Verifying dashboard summary counts.
- Checking data persistence after closing and reopening the application.
- Verifying that related records are deleted when a vehicle is deleted.

## 🚀 Future Improvements

Possible future enhancements include:

- Automatic maintenance notifications.
- Cloud backup and synchronization.
- PDF report generation.
- Vehicle maintenance expense reports.
- Additional vehicle management features.

## 🎯 Project Objective

The main objective of VehicleCare is to provide a simple and convenient mobile solution for managing vehicle information, service history, maintenance reminders, and important document expiry dates.



⭐ **VehicleCare – Making Vehicle Maintenance Management Easier!**
