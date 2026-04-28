# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0
#
# Tighten systemd-boot defaults: short timeout, no auto-discovered EFI
# entries (only the BLS snippets written by ostree are honoured), serial
# console enabled.

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " file://loader.conf"

do_deploy:append () {
    install -d ${DEPLOYDIR}/loader
    install -m 0644 ${WORKDIR}/loader.conf ${DEPLOYDIR}/loader/loader.conf
}
