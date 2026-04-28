<!--
Copyright (C) 2026 Savoir-faire Linux, Inc.
SPDX-License-Identifier: Apache-2.0
-->

# meta-seapath-ostree

A new SEAPATH Yocto layer that replaces the legacy GRUB + SELoader + SWUpdate
A/B model with **OSTree + Uptane (aktualizr-lite) + systemd-boot/BLS**.

This layer is intentionally **minimal**: a single x86_64 EFI image, common
basis only — no virtualization, clustering, hardening pipeline, Cockpit, or
cukinia tests. Those are tracked as explicit follow-ons.

## Layout

| Path | Purpose |
|---|---|
| `conf/distro/seapath-ostree.conf` | Distro: `sota` + `systemd` + `usrmerge`, OSTree bootloader = systemd-boot |
| `conf/machine/seapath-ostree-x86-64.conf` | Generic x86_64 EFI machine (corei7 tune) |
| `wic/seapath-ostree.wks.in` | GPT layout: ESP / btrfs(otaroot) / log / persistent |
| `recipes-core/images/seapath-ostree-image.bb` | The minimal image recipe |
| `recipes-core/seapath-sysusers/` | System users baked into `/usr/lib/{passwd,group,shadow}` (libnss-altfiles) |
| `recipes-extended/extrausers-init/` | First-boot seeding of `/var/lib/extrausers` from `/var/persistent` |
| `recipes-bsp/systemd-boot/` | Tightened `loader.conf` (BLS-only, no auto-discovery) |
| `recipes-sota/aktualizr-lite_%.bbappend` | SEAPATH defaults for aktualizr-lite (storage on persistent, polling, OSTree pacman) |

## Dependencies

- `poky` (scarthgap)
- `meta-openembedded/meta-oe` (provides `libnss-extrausers`, `nss-altfiles`)
- `meta-updater` (Uptane, branch `scarthgap`) — **must be added to the repo
  manifest**; provides `sota.bbclass`, `image_types_ostree.bbclass`,
  `ostree`, `aktualizr`, `aktualizr-lite`.

This layer does **not** depend on `meta-seapath`. The legacy stack continues
to build in parallel.

## Building

After adding `meta-updater` to the repo manifest and running `repo sync`:

```sh
cqfd run ./build.sh \
    -i seapath-ostree-image \
    -m seapath-ostree-x86-64 \
    --distro seapath-ostree
```

Artifacts land in `build/tmp/deploy/images/seapath-ostree-x86-64/`:

- `seapath-ostree-image-*.wic` / `.wic.bmap` — flashable disk image
- `seapath-ostree-image-*.ostree.tar.bz2` — OSTree commit tarball
- `ostree_repo/` — bare OSTree repo to be pushed to a TUF/Uptane backend

## Booting in QEMU/KVM

```sh
qemu-system-x86_64 -enable-kvm -m 2048 \
    -bios /usr/share/OVMF/OVMF_CODE.fd \
    -drive file=seapath-ostree-image-*.wic,format=raw \
    -nographic
```

systemd-boot shows one BLS entry (the initial OSTree deployment). Log in as
`admin` (template ships a locked password — set one via `passwd` after
booting, or replace `extrausers.shadow.template` before building).

## User model

| Layer | Backend | Path | Mutability |
|---|---|---|---|
| Base SEAPATH users | `libnss-altfiles` | `/usr/lib/{passwd,group,shadow}` | Immutable, in OSTree commit |
| Site-local users   | `libnss-extrausers` | `/var/lib/extrausers/{passwd,group,shadow}` (bind-mounted from `/var/persistent/extrausers`) | Mutable, persistent |
| 3-way merged config | `files` | `/etc/{passwd,group,shadow}` | Empty by default; OSTree merges across updates |

`nsswitch.conf` queries them in order: `files altfiles extrausers`.

## Update flow (high level)

1. Build a new image → new OSTree commit appears in `ostree_repo`.
2. `garage-sign` (from meta-updater) signs and pushes to a TUF backend.
3. `aktualizr-lite` on the device polls the backend (default every 5 min),
   pulls the new commit into `/sysroot/ostree`, and writes a new BLS entry
   under `/boot/loader/entries`.
4. Reboot — systemd-boot now has two entries; the new one is default, the
   old one is the rollback target.

## Out of scope (for later iterations)

- Hardening pipeline (`classes/security/*`, `kconfig-hardened-check`, read-only QA)
- Cockpit modules
- Clustering (pacemaker/corosync), virtualization (KVM/libvirt)
- `cukinia-tests`
- Guest, observer, observer-rpi, flasher images
- UEFI Secure Boot via signed systemd-boot + signed kernel/UKI
- Migration / deprecation of the existing `meta-seapath` images and SWUpdate stack
