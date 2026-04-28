# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0
#
# Common distro policy for SEAPATH OSTree-based images.
# Pulled in by every concrete seapath-ostree-* distro.

DISTRO_FEATURES:append = " systemd usrmerge sota"
DISTRO_FEATURES:remove = "sysvinit x11 wayland"
DISTRO_FEATURES_BACKFILL_CONSIDERED += "sysvinit"

INIT_MANAGER = "systemd"
VIRTUAL-RUNTIME_init_manager = "systemd"
VIRTUAL-RUNTIME_initscripts = ""
VIRTUAL-RUNTIME_login_manager = "shadow-base"
VIRTUAL-RUNTIME_dev_manager = "systemd"

# OSTree / SOTA wiring
SOTA_CLIENT ?= "aktualizr-lite"
SOTA_CLIENT_PROV ?= ""
SOTA_PACKED_CREDENTIALS ?= ""

OSTREE_BOOTLOADER ?= "systemd-boot"
OSTREE_OSNAME ?= "seapath"
OSTREE_REPO ?= "${DEPLOY_DIR_IMAGE}/ostree_repo"
OSTREE_BRANCHNAME ?= "seapath/${MACHINE}"

PREFERRED_PROVIDER_virtual/bootloader = "systemd-boot"
EFI_PROVIDER ?= "systemd-boot"

# Use BLS entries written by ostree, not bootloader auto-discovery.
SYSTEMD_BOOT_TIMEOUT ?= "3"
