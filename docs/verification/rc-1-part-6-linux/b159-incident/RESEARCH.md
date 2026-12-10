# B-159: upstream research (RC 1 Part 6, 2026-12-10)

What was looked for, what was found, and how each source bears on B-159. **No upstream report matching B-159 was found.** Mesa's GitLab sits behind a bot wall, so issues and merge requests marked *(title only)* were seen by their titles in search results, not read.

| Source | Finding | Bearing on B-159 |
| --- | --- | --- |
| [Mesa 26.0.8 release notes](https://docs.mesa3d.org/relnotes/26.0.8.html) | The installed version. Its only iris change is a MOCS fix; no compression or texture-upload fix | Nothing in the installed driver addresses it |
| [Mesa 26.1.0 release notes](https://docs.mesa3d.org/relnotes/26.1.0.html), [Phoronix on the same](https://www.phoronix.com/news/Intel-DG2-MTL-Whopping-260p) | HiZ-CCS (depth) fixes for gfx12.5+, said to fix Meteor Lake and DG2 corruption | Depth surfaces, not colour textures: does not match. Not installed, and a driver upgrade is not Reflux's to make |
| [Mesa 23.1.0 release notes](https://docs.mesa3d.org/relnotes/23.1.0.html) | An AUX-TT invalidation added for gfx12 | Stale compression metadata is a known class of fault on these GPUs; background only |
| [Mesa environment variables](https://docs.mesa3d.org/envvars.html) | `INTEL_DEBUG=noccs` disables lossless colour compression; `nofc` fast clears | The switches tested. The installed library parses both (`strings`). `noccs` made the damage smaller, not rarer; `nofc` changed nothing: compression is not the cause |
| [MR 24731](https://gitlab.freedesktop.org/mesa/mesa/-/merge_requests/24731) *(title only)* | `noccs` decided where a surface's layout is chosen | Consistent with it acting per texture |
| [MR 20046 "intel/isl: Disable CCS on MTL"](https://gitlab.freedesktop.org/mesa/mesa/-/merge_requests/20046) *(title only)* | Compression once disabled on Meteor Lake | Background; not read |
| [Mesa #6029](https://gitlab.freedesktop.org/mesa/mesa/-/issues/6029) *(title only)* | Older-generation iris corruption, worked around with `norbc` | A different generation; not the same report |
| [Mesa #7779](https://gitlab.freedesktop.org/mesa/mesa/-/issues/7779) | Corrupted EGLImages from VA-API frames on Intel | Zero-copy import through EGL. Reflux copies frames back and uploads them, so a different path; does not match |
| [freedesktop bug 98402](https://bugs.freedesktop.org/show_bug.cgi?id=98402) | Haswell `vaapi-copy` corruption from a kernel regression | Old hardware and cause; does not match |
| [Intel media-driver releases](https://github.com/intel/media-driver/releases) | `vaGetImage` fixes for Meteor Lake and Arrow Lake-S (a V-plane shift, an alignment check) | Deterministic decoder-side faults. B-159's decoded frames were identical in every play (V6), which rules the decoder out |

**Installed driver, checked locally:**
- No per-application Mesa option (driconf) disables colour compression in iris. The only CCS option in `/usr/share/drirc.d` is Vulkan's `anv_disable_drm_ccs_modifiers`.
- The media driver's compression switches are read from `/etc/igfx_user_feature.txt`, a system-wide file. Changing it is outside what Part 6 may do, and the decoder is not the cause.

**Conclusion:** the fault is identified by measurement (two-plane frames drawn in Skiko's GLX context on this GPU and driver), not by an upstream report. Reflux avoids the affected path. A report to Mesa, with the reproduction and the evidence here, is a follow-up for the developer to decide.
