# =====================================================================
# 1. LAM ROI TOI DA & PHA CAU TRUC PACKAGE
# =====================================================================
-repackageclasses ''
-flattenpackagehierarchy ''
-allowaccessmodification
-overloadaggressively
-optimizationpasses 5
-mergeinterfacesaggressively

# Ap dung tu dien ky tu gay lu mat (dict.txt)
-obfuscationdictionary dict.txt
-classobfuscationdictionary dict.txt
-packageobfuscationdictionary dict.txt

# =====================================================================
# 2. XOA TEN FILE GOC, SO DONG & METADATA KOTLIN
# =====================================================================
-renamesourcefileattribute ''

# =====================================================================
# 3. XOA SACH TEN THAM SO AN CUA KOTLIN (QUAN TRONG)
# Mac dinh Kotlin chen ten bien goc vao checkNotNullParameter(..., "tenBien").
# Xoa dong nay se giau sach ten tham so cua moi ham Kotlin.
# =====================================================================
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void checkNotNull(java.lang.Object);
    public static void checkNotNull(java.lang.Object, java.lang.String);
    public static void checkExpressionValueIsNotNull(java.lang.Object, java.lang.String);
    public static void checkNotNullExpressionValue(java.lang.Object, java.lang.String);
    public static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
    public static void checkNotNullParameter(java.lang.Object, java.lang.String);
    public static void checkReturnedValueIsNotNull(java.lang.Object, java.lang.String);
    public static void checkFieldIsNotNull(java.lang.Object, java.lang.String);
}

# =====================================================================
# 4. XOA SACH TOAN BO LENH IN LOG & PRINTLN KHI BUILD RELEASE
# =====================================================================
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
}

-assumenosideeffects class kotlin.io.ConsoleKt {
    public static void print(...);
    public static void println(...);
}

-assumenosideeffects class java.io.PrintStream {
    public void print(...);
    public void println(...);
}
