# Copyright (C) 2026 Savoir-faire Linux, Inc.
# SPDX-License-Identifier: Apache-2.0
#
# Helper class inherited by every SEAPATH OSTree image recipe.
# Sets the IMAGE_FSTYPES needed for OSTree + wic and exposes the wic search
# path. The heavy lifting (commit creation, /etc 3-way merge, bootloader
# integration) is provided by meta-updater's sota.bbclass which the image
# recipe inherits separately.

IMAGE_FSTYPES += "wic wic.bmap ostreepush ostree.tar.bz2"

# Make wic see the layer-local .wks.in files.
WICVARS:append = " WIC_IMAGES_DIR_OSTREE"
WKS_SEARCH_PATH ?= "${WIC_IMAGES_DIR_OSTREE}"

# OSTree expects /var to be empty in the commit (populated at deploy time).
# meta-updater's sota.bbclass already enforces this, but make the assumption
# explicit for any image inheriting just this class.
IMAGE_FEATURES:remove = "package-management"
