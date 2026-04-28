# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0

SUMMARY = "SEAPATH base system users (immutable, baked into the OSTree commit)"
DESCRIPTION = "Ships systemd-sysusers.d entries that create the SEAPATH \
base users/groups in /usr/lib/{passwd,group,shadow} via libnss-altfiles. \
Site-local users are handled separately by extrausers-init."
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = " \
    file://seapath.sysusers.conf \
    file://seapath-altfiles.tmpfiles.conf \
"

S = "${WORKDIR}"

inherit allarch systemd features_check

REQUIRED_DISTRO_FEATURES = "systemd usrmerge"

do_install () {
    install -d ${D}${nonarch_libdir}/sysusers.d
    install -m 0644 ${WORKDIR}/seapath.sysusers.conf \
        ${D}${nonarch_libdir}/sysusers.d/seapath.conf

    install -d ${D}${nonarch_libdir}/tmpfiles.d
    install -m 0644 ${WORKDIR}/seapath-altfiles.tmpfiles.conf \
        ${D}${nonarch_libdir}/tmpfiles.d/seapath-altfiles.conf

    # Pre-create the empty altfiles DB at /usr/lib/{passwd,group,shadow};
    # systemd-sysusers will append the SEAPATH base users at first boot run
    # (or at rootfs-time via the postinst when running under qemu).
    install -d ${D}${nonarch_libdir}
    : > ${D}${nonarch_libdir}/passwd
    : > ${D}${nonarch_libdir}/group
    : > ${D}${nonarch_libdir}/shadow
    chmod 0644 ${D}${nonarch_libdir}/passwd ${D}${nonarch_libdir}/group
    chmod 0640 ${D}${nonarch_libdir}/shadow
}

FILES:${PN} = " \
    ${nonarch_libdir}/sysusers.d/seapath.conf \
    ${nonarch_libdir}/tmpfiles.d/seapath-altfiles.conf \
    ${nonarch_libdir}/passwd \
    ${nonarch_libdir}/group \
    ${nonarch_libdir}/shadow \
"

RDEPENDS:${PN} = "systemd nss-altfiles"
