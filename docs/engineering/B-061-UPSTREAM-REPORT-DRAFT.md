# B-061: upstream report to JetBrains Skiko (draft, internal, **not submitted**)

**Status:** an internal draft, prepared 2026-12-02 under the owner's continuation mandate. **Filing it is an external communication: only the owner submits it, or approves its submission.** Nothing here has been posted anywhere. The tracker entry [B-061](../BETA-BUG-TRACKER.md#b-061) remains the record; this file is only the text a report would carry.

**Not to be filed at this stage** (the developer, 2026-12-04): B-061 is carried as a known issue (option A); filing is deferred and reconsidered only if the crash recurs or new evidence justifies it ([RC 1, B-061](../history/RC1-REHEARSAL.md#b-061)).

Before filing:
- search Skiko's and Compose Multiplatform's issue trackers again, since a matching issue may have appeared;
- attach the `hs_err` file if a recurrence produces one. The original `hs_err_pid40688.log` is no longer on disk; only its summary survives.

---

**Title:** Windows: access violation in `skiko-windows-x64.dll` when `RedrawerManager` falls back from Direct3D: the context is closed, not abandoned, after the device is lost

**Versions:**
- Skiko 0.150.1 (Compose Multiplatform 1.12.1), JVM desktop, Windows 11 x64;
- application packaged with `jpackage`.

The teardown read at `v0.157.0` appears unchanged (see "Code reading").

**What happened.**
- The app had been running for 11 h 43 min. During a Swing layout pass that resized the window, the JVM died with `EXCEPTION_ACCESS_VIOLATION` reading address `0xffffffffffffffff`, in `skiko-windows-x64.dll`, on the AWT event thread.
- Heap use was 66 of 120 MB, so this is not memory exhaustion.
- It happened once. It has not been reproduced: nothing records what changed on the machine at that moment (sleep and wake, a display change or a driver reset are the likely candidates).

**Java stack (from the crash log, outermost last):**

```
_nInvokeFinalizer (Skia native finalizer)            <- crashed here
Managed.close / CleanerThunk
ContextHandler.dispose  (Direct3DContextHandler)
Direct3DRedrawer.dispose
RedrawerManager.findNextWorkingRenderApi
Direct3DRedrawer.renderImmediately                   (failed)
SkiaLayer.reshape
ComposeWindowPanel (Swing layout pass)
```

**Code reading at `v0.150.1`.**
1. A failed `renderImmediately` calls `findNextWorkingRenderApi`. That builds the next redrawer through `redrawerFactory(nextApi, oldRedrawer)`, which disposes the old one.
2. `Direct3DRedrawer.dispose` takes the draw lock and cancels the frame dispatcher. It then calls `contextHandler.dispose()`, which:
   - closes the swap-chain `Surface`s;
   - calls `context.close()`, destroying the `GrDirectContext` through the native finalizer;
   - only then calls `disposeDevice` (device, fence, queue).
3. Neither `directXRedrawer.cc` nor the Kotlin side checks `ID3D12Device::GetDeviceRemovedReason`. Neither calls `DirectContext.abandon()` before closing.
4. Skia's documented handling of a lost GPU context is to abandon it, so that destruction does not touch the GPU. A normal destruction flushes and waits on the device's fence.
5. D3D12 documents that `ID3D12Fence::GetCompletedValue` returns `UINT64_MAX` once the device has been removed. The crash read exactly `0xffffffffffffffff`. This is a correlation; the log has no native frames inside Skia to show which value was read.

**Code reading at `v0.157.0`** (`Direct3DRenderer.kt`, `Direct3DSwingRenderer.kt`, `directXRenderer.cc`): the rewrite keeps `context.close()` followed by `disposeDevice`, with no abandon and no device-removed check.

**Hypothesis (not proven).** When the D3D12 device is removed, the fallback destroys the Skia context as if the GPU were healthy. The native teardown then reads a value that only a removed device produces.

**Suggested change.** In the fallback and dispose paths, query `GetDeviceRemovedReason`. If the device is removed, call `abandon()` on the `DirectContext` before releasing it.

**How it might be reproduced** (not done by us): force a device removal while a Compose window is resizing, for example a deliberate GPU timeout (TDR) or `dxcap -forcetdr` on a test machine.

**What we can provide:** the crash log's summary as above; a recurrence's full `hs_err` file if one is captured.

---

*Placeholders for the owner before submission: contact details, whether to name the product, and any newer evidence.*
