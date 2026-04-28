# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0

SUMMARY = "Minimal SEAPATH OSTree image (x86_64 EFI)"
DESCRIPTION = "Boots via systemd-boot + BLS, rootfs managed by OSTree, \
updates delivered via aktualizr-lite (Uptane TUF). No virtualization, \
clustering, or hardening pipeline at this iteration."
LICENSE = "Apache-2.0"

inherit core-image
inherit sota
inherit seapath-ostree-image

IMAGE_FEATURES += "ssh-server-openssh"

IMAGE_INSTALL = " \
    packagegroup-core-boot \
    \
    systemd \
    systemd-networkd \
    systemd-resolved \
    systemd-boot \
    \
    kernel-modules \
    \
    btrfs-tools \
    e2fsprogs \
    dosfstools \
    util-linux \
    \
    ostree \
    aktualizr-lite \
    \
    libnss-extrausers \
    nss-altfiles \
    seapath-sysusers \
    extrausers-init \
    \
    openssh \
    iproute2 \
    iputils-ping \
"

IMAGE_LINGUAS = ""
IMAGE_ROOTFS_EXTRA_SPACE = "0"
