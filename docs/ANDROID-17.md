# Android 17 / 16 KiB compatibility

- compileSdk and targetSdk: 37; SDK Build Tools: 37.0.0.
- AGP: 9.1.1; Gradle distribution: 9.3.1; Java toolchain: 21. Kotlin: 2.3.21; KSP: 2.3.6.
- NDK: r29, with explicit 16 KiB linker flags for CMake shared libraries.
- The default minSdk 26 and marshmallow minSdk 23 are unchanged.
- Native libraries are packaged without legacy compression. CI verifies all
  arm64-v8a and x86_64 ELF LOAD segments and runs zipalign -c -P 16 on each APK.
- AGP 9 legacy Kotlin/DSL migration flags remain enabled for compatibility
  with the existing convention, moko-resources and benchmark plugins.

Runtime verification still required on both 4 KiB and 16 KiB Android 17 devices:
install and start each flavor, open online galleries, try downloads, open
local CBZ archives, decode GIF/WebP, exercise thumbnail scrubbing, switch
reader orientations, and verify system bars/back gesture/large-screen layout.
Check the device page size using adb shell getconf PAGE_SIZE (16384 on 16 KiB).
