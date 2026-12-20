# iDroid Lite

iDroid Lite is a separate, ABI-neutral Android companion. It does not bundle or start the native iDroid engine.

## First milestone

- Installs independently from the ARM64-only full iDroid package.
- Reports Android version, supported ABIs, RAM, free storage, Linux kernel version and Android's Vulkan hardware-feature declaration.
- Explains that these checks are preliminary and do not certify GPU, LSE atomic, kernel or model compatibility.
- Does not claim to run iOS locally or provide remote sessions.

## Build

With Android SDK command-line build tools and an installed platform:

```sh
scripts/build-lite-apk.sh
```

Output: `build/lite-apk/iDroid-Lite.apk`.

The companion has a separate application ID (`dev.idroid.lite`) and does not replace the original `dev.idroid.panel` app. Its minSdk is Android 6.0 (API 23); the original engine app's requirements remain unchanged.

## Compatibility boundary

A successful Lite installation only proves that the companion APK can run. It does not mean the phone can execute iDroid. Native execution still requires a compatible 64-bit ARM userspace, processor features, Linux kernel behavior, sufficient memory/storage, and a supported GPU or viable CPU-rendering path. Remote-host connectivity is not implemented in this milestone.
