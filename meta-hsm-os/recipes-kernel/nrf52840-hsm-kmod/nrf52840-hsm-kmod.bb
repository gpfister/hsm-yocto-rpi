SUMMARY = "Out-of-tree Linux Kernel Driver for nRF52840 HSM Dongle"
DESCRIPTION = "Kernel character device driver exposing deterministic /dev/tty.hsm<ble_address> and /dev/tty.hsm<ble_address>-debug nodes with production AT interface filtering."
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://nrf52840_hsm.c;beginline=1;endline=12;md5=2a3dccfbf0cbbc7c536749c6eceea91c"

inherit module

SRC_URI = " \
    file://Makefile \
    file://nrf52840_hsm.c \
    file://99-nrf52840-hsm.rules \
    file://blacklist-cdc-acm.conf \
"

S = "${UNPACKDIR}"

HSM_DEV_MODE ??= "0"

KERNEL_MODULE_AUTOLOAD += "nrf52840_hsm"
KERNEL_MODULE_PROBECONF += "nrf52840_hsm"
module_conf_nrf52840_hsm = "options nrf52840_hsm hsm_dev_mode=${HSM_DEV_MODE}"

do_install:append() {
    install -d ${D}${sysconfdir}/udev/rules.d
    install -m 0644 ${UNPACKDIR}/99-nrf52840-hsm.rules ${D}${sysconfdir}/udev/rules.d/99-nrf52840-hsm.rules

    install -d ${D}${sysconfdir}/modprobe.d
    install -m 0644 ${UNPACKDIR}/blacklist-cdc-acm.conf ${D}${sysconfdir}/modprobe.d/blacklist-cdc-acm.conf
}

FILES:${PN} += " \
    ${sysconfdir}/udev/rules.d/99-nrf52840-hsm.rules \
    ${sysconfdir}/modprobe.d/blacklist-cdc-acm.conf \
"

RPROVIDES:${PN} += "kernel-module-nrf52840-hsm"
