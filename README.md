# SIM Data Tracker

A lightweight Android application and home-screen widget for tracking mobile data usage directly from your Android device.

The app retrieves mobile data usage using Android's system APIs and displays the current usage, configured data limit, usage percentage, and limit status through a compact widget.

## Features

- 📱 Mobile data usage tracking
- 📊 Daily mobile data usage
- 📈 Usage percentage based on configured limit
- 🔄 Refresh on screen unlock
- ⏱️ Automatic background synchronization
- 🔋 Battery-conscious background processing
- 🔐 Usage Access permission handling
- 📡 SIM/subscription-aware data usage detection
- 🧩 Resizable home-screen widget
- 🟢🟡🔴 Usage-based progress indication
- ⚠️ Limit reached and exceeded status
- ⚡ Lightweight background architecture

## Widget

The home-screen widget displays:

- Current mobile data usage
- Data unit
- Today's usage
- Usage percentage
- Configured data limit
- Visual progress indicator
- Limit reached/exceeded status

The widget is designed to remain readable across different widget sizes.

## How It Works

The application uses Android's mobile network statistics APIs to retrieve data usage.

```text
Android System
      │
      ▼
NetworkStatsManager
      │
      ▼
SIM / Subscription
      │
      ▼
SimRepository
      │
      ▼
Usage Calculation
      │
      ▼
Glance Widget
      │
      ▼
Android Home Screen
