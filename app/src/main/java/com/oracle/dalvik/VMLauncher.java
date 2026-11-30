package com.oracle.dalvik;

/**
 * Zalith 2 ning JNI nomlariga mos (Java_com_oracle_dalvik_VMLauncher_launchJVM).
 * pojavexec native kutubxonasi jre_launcher.c dagi launchJVM ni chaqiradi.
 */
public final class VMLauncher {
    static {
        System.loadLibrary("pojavexec");
    }

    private VMLauncher() {}

    /** argv: [java, jvm args..., mainClass, game args...]. Qaytaradi: JVM chiqish kodi. */
    public static native int launchJVM(String[] argsArray);
}
