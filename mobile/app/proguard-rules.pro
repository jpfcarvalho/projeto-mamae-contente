# ==============================================================================
# Regras R8 / ProGuard — Projeto Mamãe Contente (v2.0.0)
# ==============================================================================

# Preserva nomes de arquivo e números de linha em stacktraces de crash
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# ------------------------------------------------------------------------------
# Modelos de Domínio e DTOs (Gson / Retrofit / Room)
# ------------------------------------------------------------------------------
-keep class com.projeto.mamaecontente.domain.model.** { *; }
-keep class com.projeto.mamaecontente.data.remote.** { *; }
-keep class com.projeto.mamaecontente.data.local.entity.** { *; }

# Gson TypeToken e campos serializados
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ------------------------------------------------------------------------------
# Retrofit & OkHttp
# ------------------------------------------------------------------------------
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement

# ------------------------------------------------------------------------------
# Hilt / Dagger / WorkManager
# ------------------------------------------------------------------------------
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters, ...);
}

# ------------------------------------------------------------------------------
# Security Crypto / Tink (EncryptedSharedPreferences)
# ------------------------------------------------------------------------------
-dontwarn com.google.crypto.tink.**
-dontwarn javax.annotation.**
