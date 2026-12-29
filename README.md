# Trusted Display

only Works with android 12.

"Force desktop mode" must be enabled inside display-extend "Manage System Display Settings"

Attempts to make the desktop UI work with [jqssun-displaymirror](https://github.com/jqssun/android-display-mirror) on Android 12, where Trusted Display APIs are inaccessible even with Shizuku until android 13
Requires [LSPosed/Vector](https://github.com/JingMatrix/Vector)

It attempts to make jqssun-displaymirror virtual display behave more like a trusted Android system display, capable of showing system UI elements, rather than a standard virtual display that automatically mirrors the current screen.