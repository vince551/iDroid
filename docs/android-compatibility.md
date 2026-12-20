# Android compatibility

## What the current APK supports

The production APK is an ARM64 application, not a device-independent Android package.
`scripts/build-apk.sh` places the iDroid kernel, display bridge, relay and optional GPU
runtime under `lib/arm64-v8a/`. The APK workflow also verifies those ARM64 runtime
libraries before publishing an artifact.

The Android interface has a minimum SDK of 26 (Android 8.0). Meeting that Android
version requirement does not imply that a device can execute the native runtime.

## Why Android may reject installation

Android checks native-library ABIs while installing an APK. A device whose Android
userspace does not support `arm64-v8a` cannot install this ARM64-only package. A
64-bit-capable processor is not sufficient if the installed Android userspace is
32-bit.

This is an installation-time ABI constraint. It cannot be fixed by changing a runtime
hardware check, lowering the minimum SDK, or declaring more optional Android features.

## What is needed for broader device coverage

A real multi-ABI release requires a separately built and tested native runtime for each
supported ABI. The kernel, display relay, GPU host, Vulkan libraries and firmware
preparation helper must all be available for that ABI. Renaming or copying ARM64
binaries into another ABI directory is not compatibility.

Until another complete runtime exists, keep the release ARM64-only and report that
requirement accurately. Do not publish a so-called universal APK that installs but
cannot boot the guest OS.
