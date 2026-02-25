# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# ==================== 通用规则 ====================

# 保留行号信息，便于崩溃日志定位
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ==================== Room ====================
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# ==================== Stripe ====================
-keep class com.stripe.** { *; }
-dontwarn com.stripe.**

# ==================== Compose ====================
-dontwarn androidx.compose.**

# ==================== Kotlin Serialization / Coroutines ====================
-dontwarn kotlinx.coroutines.**
-dontwarn kotlin.**

# ==================== Data Model ====================
# 保留数据实体类（Room 和 JSON 序列化需要）
-keep class com.freeme.cardbox.data.model.** { *; }
-keep class com.freeme.cardbox.data.dao.** { *; }