# VirtualBox's timing on this host

[`virtualbox-timing.txt`](virtualbox-timing.txt): both QA VMs' VirtualBox logs (excerpts, 2026-12-09 and 2026-12-10).

- **VirtualBox runs both VMs through Hyper-V, not with VT-x.** Each log says `HM: HMR3Init: Attempting fall back to NEM: VT-x is not available` and `NEM: … making use of Hyper-V`. Hyper-V is in use on the development machine (WSL2 and Docker Desktop need it), so VirtualBox takes the Windows Hypervisor Platform path ("NEM").
- **The guests' clocks fall behind in steps of a minute.** VirtualBox gives up catching a guest's clock up when it lags by 60 s or more (`TM: Giving up catch-up attempt at a 60 … ns lag`):
  - `Reflux-QA-Ubuntu-26.04`, started 2026-12-10 10:43 IST with no other VM running and about 15 GB of the host's 31 GB free: 11 times in its first 22 minutes, roughly every 1½ to 2 minutes, from its second minute on.
  - `Reflux-QA-CachyOS`, 2026-12-09 20:11 to 2026-12-10 10:30 IST: 175 times.
  - `Reflux-QA-CachyOS` again, started 2026-12-10 at 11:14 IST with no other VM running, the host's CPU at 14 to 20 % and about 10 GB free: three times between its third and sixth minute ([`../b165/attempt-1-conditions.txt`](../b165/attempt-1-conditions.txt)).
- **The guests also stop for minutes at a time.** These are logged as `Guest seems to be unresponsive`:
  - CachyOS: 20 times.
  - Ubuntu: once in its first 22 minutes.

  Most of CachyOS's came while the Ubuntu VM was writing a live snapshot (2026-12-09 17:29 to 2026-12-10 10:33, abandoned). That snapshot also left the host short of memory.

**What this means for the evidence.** Runs are checked against these logs:

- **A functional check** (a window test, a package step, a screenshot) whose result holds does not depend on the guest's clock. It is counted unless it overlapped a stall. Where a run did overlap one, the run is kept and marked `STALLED-`, `DISCARDED-` or `INVALID-`.
- **A timing measurement** (frames dropped against the display, sound underruns) depends on the guest's clock. In a guest whose clock drops a minute every couple of minutes, it cannot be trusted. A measurement that spans no catch-up and no stall can stand as a single observation; it is not a qualification of the timing.

This is a property of the test environment, not of Reflux. Hyper-V can't be turned off on the development machine within this phase: that would mean changing its boot configuration, which is not allowed.
