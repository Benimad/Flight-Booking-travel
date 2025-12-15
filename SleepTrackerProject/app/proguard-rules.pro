# Proguard rules for Sleep Tracker App
# Optimisation et obfuscation pour la release

# Garder les classes de modèles
-keep class com.sleep_tracker.app.models.** { *; }

# Garder les activités et fragments principaux
-keep class com.sleep_tracker.app.activities.** { *; }
-keep class com.sleep_tracker.app.fragments.** { *; }

# Garder les ViewModels
-keep class com.sleep_tracker.app.viewmodels.** { *; }

# Garder les utilitaires personnalisés
-keep class com.sleep_tracker.app.utils.** { *; }

# Garder les annotations Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.internal.ProcessorEntryPoint

# Garder Room Database
-keep class androidx.room.** { *; }

# Garder MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Garder les classes Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Garder les classes Retrofit
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Optimisations de performance
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-verbose

# Garder les noms de classes dans la debug build
-keepnames class * implements java.io.Serializable
-keepnames class * extends java.lang.Enum

# Garder les serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Garder les énumérations
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Garder les natives methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Garder les constructeurs de fragments
-keep class * extends androidx.fragment.app.Fragment { *; }

# Garder les méthodes onClick et autres callbacks
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Optimiser les ressources
-allowaccessmodification
-dontpreverify

# Supprimer les logs en release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# Garder les annotations personnalisée
-keep @androidx.annotation.Keep class * { *; }

# Garder les classes de ressources
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Garder les interfaces
-keep interface * extends java.lang.annotation.Annotation { *; }

# Minimiser les noms de variables locales
-localobfuscation

# Optimisation de string
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*

# Configuration spécifique pour l'AR
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*

# Garder les classes pour les tests (debug uniquement)
-keep class org.junit.** { *; }
-keep class org.mockito.** { *; }

# Supprimer les warnings
-dontwarn java.lang.instrument.ClassFileTransformer
-dontwarn sun.misc.SignalHandler
-dontwarn java.lang.instrument.Instrumentation
-dontwarn sun.misc.Signal
-dontwarn java.lang.ClassValue
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn javax.inject.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn sun.misc.Unsafe