SUMMARY = "nRF52840 HSM CLI and Management Tool (gphsm)"
DESCRIPTION = "Cross-platform Go command line utility and TUI dashboard for interacting with nRF52840 HSM dongles."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

HSM_DEV_MODE ??= "0"

SRC_URI = " \
    git://github.com/gpfister/hsm-cli.git;protocol=https;branch=main \
    file://gphsm-arm64 \
"

SRCREV = "${AUTOREV}"

S = "${UNPACKDIR}/git"

INSANE_SKIP:${PN} += "already-stripped ldflags file-rdeps"
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"

do_compile() {
    BUILD_MODE="prod"
    if [ "${HSM_DEV_MODE}" = "1" ]; then
        BUILD_MODE="debug"
    fi

    if [ -d "${S}/cmd/gphsm" ] && command -v go >/dev/null 2>&1; then
        cd "${S}"
        VERSION="$(git describe --tags --always 2>/dev/null || echo dev)"
        COMMIT="$(git rev-parse --short HEAD 2>/dev/null || echo unknown)"
        BUILD_DATE="$(date -u +"%Y-%m-%dT%H:%M:%SZ")"
        CGO_ENABLED=0 GOOS=linux GOARCH=arm64 go build -trimpath \
            -ldflags="-s -w -X github.com/gpfister/nrf52840-hsm-cli/internal/version.Version=${VERSION} -X github.com/gpfister/nrf52840-hsm-cli/internal/version.Commit=${COMMIT} -X github.com/gpfister/nrf52840-hsm-cli/internal/version.BuildDate=${BUILD_DATE} -X github.com/gpfister/nrf52840-hsm-cli/internal/version.BuildMode=${BUILD_MODE}" \
            -o "${B}/gphsm" ./cmd/gphsm || true
    fi
}

do_install() {
    install -d ${D}/usr/local/bin
    if [ -f "${B}/gphsm" ]; then
        install -m 0755 ${B}/gphsm ${D}/usr/local/bin/gphsm
    else
        # Fallback to prebuilt gphsm-arm64 when Go toolchain or source checkout is unavailable
        install -m 0755 ${UNPACKDIR}/gphsm-arm64 ${D}/usr/local/bin/gphsm
    fi
}

FILES:${PN} = "/usr/local/bin/gphsm"
