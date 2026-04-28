# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0
#
# SEAPATH defaults for aktualizr-lite: storage on the persistent partition,
# OSTree pacman pointed at /sysroot, polling every 5 minutes. The Uptane
# repo URL is intentionally a placeholder — integrators set it via a
# /var/persistent/sota/conf.d/ override or a provisioned sota.toml.

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " \
    file://60-seapath.toml \
    file://aktualizr-lite-storage.conf \
"

do_install:append () {
    install -d ${D}${nonarch_libdir}/sota/conf.d
    install -m 0644 ${WORKDIR}/60-seapath.toml \
        ${D}${nonarch_libdir}/sota/conf.d/60-seapath.toml

    install -d ${D}${systemd_system_unitdir}/aktualizr-lite.service.d
    install -m 0644 ${WORKDIR}/aktualizr-lite-storage.conf \
        ${D}${systemd_system_unitdir}/aktualizr-lite.service.d/storage.conf
}

FILES:${PN} += " \
    ${nonarch_libdir}/sota/conf.d/60-seapath.toml \
    ${systemd_system_unitdir}/aktualizr-lite.service.d/storage.conf \
"
