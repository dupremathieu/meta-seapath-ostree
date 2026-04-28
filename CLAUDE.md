# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this layer.

## Scope

`meta-seapath-ostree` is a **new, minimal** Yocto layer that replaces the legacy SEAPATH stack (GRUB + SELoader + SWUpdate A/B + overlay-on-/etc, see `../meta-seapath/`) with **OSTree + Uptane (aktualizr-lite) + systemd-boot/BLS** on a single x86_64 EFI machine. It is intentionally additive — the legacy `meta-seapath` layer keeps building in parallel until this path reaches feature parity.

This layer is consumed by the parent superproject at `../..`. **Read `../../CLAUDE.md` first** for build commands (`cqfd`, `build.sh`, manifest, `bblayers.conf` regeneration). This file documents only what is specific to this layer.

Layer metadata: `conf/layer.conf` — collection `seapath-ostree`, priority **25** (above `meta-seapath`'s 20), compatible with `scarthgap`, depends on `core openembedded-layer sota`. The `sota` collection comes from `uptane/meta-updater`, which **must be present under `sources/`** (added via the repo manifest) — without it the layer fails to parse.

## Headline differences vs. `meta-seapath`

| Concern | meta-seapath (legacy) | meta-seapath-ostree (this layer) |
|---|---|---|
| Bootloader | GRUB EFI + custom SELoader chain | systemd-boot + BLS |
| Update mechanism | SWUpdate A/B (2× ESP, 2× rootfs) | OSTree atomic deployments + Uptane (aktualizr-lite) |
| Partition layout | ESP×2 / rootfs×2 / log / persistent | ESP / btrfs `otaroot` / log / persistent |
| `/etc` mutability | Whole `/etc` overlaid on `/mnt/persistent/etc` (`classes/overlay.inc`) | Standard OSTree 3-way merge; **no overlay** |
| Read-only rootfs | `readonly.bbclass` + overlay binds | OSTree deployments are read-only by construction |
| User management | All users in `/etc` via `users.bbclass` | System users in `/usr/lib/{passwd,group,shadow}` (libnss-altfiles); site users in `/var/lib/extrausers` (libnss-extrausers, bind-mounted from `/var/persistent`) |
| Hardening pipeline | Extensive (`classes/security/*`) | **None yet — explicit follow-on** |
| Image matrix | host/guest/observer/flasher × distros × machines | One minimal image, one machine, one distro |
| Secure Boot | SELoader signs GRUB + kernel | **Not implemented yet — explicit follow-on** (target: signed systemd-boot + UKI) |

## Layout

```
meta-seapath-ostree/
├── conf/
│   ├── layer.conf
│   ├── distro/
│   │   ├── seapath-ostree.conf            # the only distro
│   │   └── include/seapath-ostree-common.inc
│   └── machine/seapath-ostree-x86-64.conf  # the only machine
├── classes/seapath-ostree-image.bbclass    # IMAGE_FSTYPES + WKS search path
├── wic/seapath-ostree.wks.in               # GPT: ESP/otaroot(btrfs)/log/persistent
├── recipes-core/
│   ├── images/seapath-ostree-image.bb      # the only image
│   ├── base-files/                         # bbappend: empties /etc/{passwd,group,shadow} + ships nsswitch.conf
│   └── seapath-sysusers/                   # base users via systemd-sysusers → /usr/lib/...
├── recipes-extended/extrausers-init/        # first-boot seed of /var/persistent/extrausers + bind mount
├── recipes-bsp/systemd-boot/                # bbappend: loader.conf with auto-entries=no
└── recipes-sota/aktualizr-lite_%.bbappend   # SEAPATH defaults (60-seapath.toml + storage drop-in)
```

## Conventions when editing

- **Apache-2.0 + 2026 SFL header on every new file.** All sources start with `# Copyright (C) 2026 Savoir-faire Linux, Inc.` + `# SPDX-License-Identifier: Apache-2.0`. Match the comment syntax to the file type (`#` for shell/conf/bb, `<!-- -->` for markdown).
- **Do not depend on `meta-seapath`.** The whole point of the new layer is to start clean. If you need something the legacy layer has, prefer copying it here (with adaptations to OSTree semantics) over inheriting from `meta-seapath`.
- **Do not introduce overlays on `/etc` or any other rootfs path.** OSTree's deployment model + 3-way `/etc` merge is the supported way. Mutable runtime state belongs in `/var/persistent` (the dedicated partition), never in an upperdir over `/etc`.
- **Do not bbappend `meta-seapath` recipes** — write your own here. Cross-layer bbappends create coupling that defeats the parallel-stack approach.
- **System users go in sysusers.d** (`recipes-core/seapath-sysusers/files/seapath.sysusers.conf`), which writes to `/usr/lib/{passwd,group,shadow}` and ships in the OSTree commit. Site-local users (admins, operators) belong in the templates under `recipes-extended/extrausers-init/files/extrausers.{passwd,group,shadow}.template` — they are **persistent and mutable** and never enter the OSTree commit.
- **`/var` semantics**: per OSTree convention, `/var` is part of each deployment. `/var/log` and `/var/persistent` are mounted **over** it via partitions; `/var/sota` is bind-mounted from `/var/persistent/sota` by the aktualizr-lite drop-in (`recipes-sota/files/aktualizr-lite-storage.conf`) so update state survives deployment changes.
- **Bootloader configuration is `loader.conf` only.** systemd-boot's BLS entries themselves are written by `ostree admin` at deploy time — do not ship `.conf` files under `/boot/loader/entries`. Keep `auto-entries=no` so only the OSTree-managed entries appear.
- **Adding a new image**: create `recipes-core/images/seapath-ostree-<role>-image.bb` that `inherit`s `core-image`, `sota`, `seapath-ostree-image`. Reuse `IMAGE_INSTALL` from the existing image as a starting point. Do **not** create new `.inc` files unless two images actually share package lists.
- **Adding a new machine**: place under `conf/machine/`. Must set `EFI_PROVIDER = "systemd-boot"`, `WKS_FILE`, and a tune. Don't depend on `meta-intel` for the generic case.
- **Updating `60-seapath.toml`**: the `repo_server` is intentionally a placeholder (`https://example.invalid/repo`). Per-site URLs go in `/var/persistent/sota/conf.d/90-*.toml` overrides — do not bake real URLs into the commit.

## Build & verify

From the parent superproject (`../..`), once `meta-updater` is in `sources/`:

```sh
cqfd run ./build.sh -i seapath-ostree-image -m seapath-ostree-x86-64 --distro seapath-ostree
```

Artifacts under `build/tmp/deploy/images/seapath-ostree-x86-64/`:
- `*.wic` / `*.wic.bmap` — flashable disk image
- `*.ostree.tar.bz2` — OSTree commit tarball
- `ostree_repo/` — bare OSTree repo (push to TUF backend with `garage-sign`)

Quick boot smoke test in QEMU:

```sh
qemu-system-x86_64 -enable-kvm -m 2048 \
    -bios /usr/share/OVMF/OVMF_CODE.fd \
    -drive file=seapath-ostree-image-*.wic,format=raw -nographic
```

Inside the booted image, the things to check:
- `ostree admin status` — exactly one deployment named `seapath`.
- `mount` — `/sysroot` (btrfs), `/boot` (vfat ESP), `/var/log`, `/var/persistent`, `/var/lib/extrausers` (bind from persistent).
- `getent passwd <site-user>` resolves via `extrausers`; `getent passwd aktualizr` resolves via `altfiles`.
- `systemctl status aktualizr-lite` — running, polling.

## Out of scope (explicit follow-ons)

These are intentionally **not** in this layer yet — open issues / future iterations:

- Hardening pipeline (port `meta-seapath/classes/security/*` once the base is stable).
- UEFI Secure Boot via signed systemd-boot + UKI.
- Cockpit and SEAPATH Cockpit modules.
- Clustering (pacemaker/corosync) and KVM/libvirt virtualization.
- `cukinia-tests` integration.
- Guest, observer, observer-rpi, flasher images.
- A `cqfd` flavor in the parent `.cqfdrc` (e.g. `ostree_minimal`) — currently the build is invoked manually.
- Eventual deprecation of `meta-seapath` (only after parity).
