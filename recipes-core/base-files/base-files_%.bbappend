# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0
#
# Empty /etc/passwd, /etc/group and /etc/shadow shipped by base-files.
# System users live in /usr/lib/{passwd,group,shadow} (libnss-altfiles),
# site-local users live in /var/lib/extrausers (libnss-extrausers).

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

do_install:append () {
    : > ${D}${sysconfdir}/passwd
    : > ${D}${sysconfdir}/group
    : > ${D}${sysconfdir}/shadow
    chmod 0644 ${D}${sysconfdir}/passwd ${D}${sysconfdir}/group
    chmod 0640 ${D}${sysconfdir}/shadow

    install -d ${D}${sysconfdir}
    install -m 0644 ${WORKDIR}/nsswitch.conf ${D}${sysconfdir}/nsswitch.conf
}

SRC_URI:append = " file://nsswitch.conf"
