# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0

SUMMARY = "First-boot seeding of /var/lib/extrausers from /var/persistent"
DESCRIPTION = "Seeds /var/persistent/extrausers with a default site-local \
user database on first boot, then bind-mounts it onto /var/lib/extrausers \
so libnss-extrausers serves persistent, mutable accounts."
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/Apache-2.0;md5=89aea4e17d99a7cacdbeed46a0096b10"

SRC_URI = " \
    file://seapath-extrausers-init.service \
    file://seapath-extrausers-init.sh \
    file://var-lib-extrausers.mount \
    file://extrausers.passwd.template \
    file://extrausers.group.template \
    file://extrausers.shadow.template \
"

S = "${WORKDIR}"

inherit systemd features_check
REQUIRED_DISTRO_FEATURES = "systemd"

SYSTEMD_SERVICE:${PN} = "seapath-extrausers-init.service var-lib-extrausers.mount"
SYSTEMD_AUTO_ENABLE = "enable"

do_install () {
    install -d ${D}${systemd_unitdir}/system
    install -m 0644 ${WORKDIR}/seapath-extrausers-init.service \
        ${D}${systemd_unitdir}/system/seapath-extrausers-init.service
    install -m 0644 ${WORKDIR}/var-lib-extrausers.mount \
        ${D}${systemd_unitdir}/system/var-lib-extrausers.mount

    install -d ${D}${libexecdir}/seapath
    install -m 0755 ${WORKDIR}/seapath-extrausers-init.sh \
        ${D}${libexecdir}/seapath/extrausers-init.sh

    install -d ${D}${datadir}/seapath/extrausers
    install -m 0644 ${WORKDIR}/extrausers.passwd.template \
        ${D}${datadir}/seapath/extrausers/passwd
    install -m 0644 ${WORKDIR}/extrausers.group.template \
        ${D}${datadir}/seapath/extrausers/group
    install -m 0640 ${WORKDIR}/extrausers.shadow.template \
        ${D}${datadir}/seapath/extrausers/shadow
}

FILES:${PN} = " \
    ${systemd_unitdir}/system/seapath-extrausers-init.service \
    ${systemd_unitdir}/system/var-lib-extrausers.mount \
    ${libexecdir}/seapath/extrausers-init.sh \
    ${datadir}/seapath/extrausers/* \
"

RDEPENDS:${PN} = "bash libnss-extrausers"
