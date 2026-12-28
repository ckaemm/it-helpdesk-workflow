# Client trial of v0.2.0 — raw files

These are the files kept from the client trial of 27 December 2026. The
[acceptance comment](https://github.com/ckaemm/it-helpdesk-workflow/issues/42#issuecomment-8122676211)
on #42 remains the source for the tested revision, the results and the limits. Nothing here is a new trial.

| File | Content | SHA-256 |
|---|---|---|
| `transcript.txt` | 48 numbered steps: each request (method, path, user id and role, body), the response body and the HTTP status. Starts 2026-12-27 17:02:26 +03:00. | `bd8eabc4e0c41648513a95d01952e944a7881f67eebb7ed33b8d57bcd8414292` |
| `panel-technician.png` | Dashboard in the Technician role, 17:03 Istanbul time | `50f7a0d056cef2cb8df94b38225bf8f2443a805587e32ac30ef72e80f71d25d2` |
| `panel-supervisor.png` | Dashboard in the Supervisor role before the escalation, 17:04 | `3a003811c780c6988a23546894879520eeacb2466e7396ec088676b275a1d1e4` |
| `panel-supervisor-escalated.png` | The same view after ticket 2 was escalated, 17:04 | `183f91f42c4c464039120e7f135b41896399dac3ddecdadc7c3434076fe0c5f9` |

Claude Code sent the requests and took the screenshots. Recep Göktuğ Avcı, in the client role, gave the tasks,
read the results and made the acceptance decision. The tickets and the user ids (`demo-01`, `tech-a`, `sup-1`)
are test data.
