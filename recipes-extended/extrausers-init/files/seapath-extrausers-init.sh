#!/bin/bash
# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0
#
# Populate /var/persistent/extrausers from the shipped templates the first
# time the device boots. Subsequent boots see the .extrausers-seeded marker
# and skip. The DB is then bind-mounted onto /var/lib/extrausers by
# var-lib-extrausers.mount so libnss-extrausers can serve it.

set -euo pipefail

PERSIST_DIR=/var/persistent/extrausers
TEMPLATE_DIR=/usr/share/seapath/extrausers
MARKER=/var/persistent/.extrausers-seeded

mkdir -p /var/persistent
mkdir -p /var/lib/extrausers
mkdir -p "${PERSIST_DIR}"

install -m 0644 "${TEMPLATE_DIR}/passwd"  "${PERSIST_DIR}/passwd"
install -m 0644 "${TEMPLATE_DIR}/group"   "${PERSIST_DIR}/group"
install -m 0640 "${TEMPLATE_DIR}/shadow"  "${PERSIST_DIR}/shadow"

touch "${MARKER}"
