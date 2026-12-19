# Keep ShopEase model classes for Gson & Firestore serialization
-keep class com.shopease.app.data.model.** { *; }
-keepclassmembers class com.shopease.app.data.model.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
