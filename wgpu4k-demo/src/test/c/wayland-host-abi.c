#include "wayland-host.h"
#include <stddef.h>
#include <stdio.h>

int main(void) {
    printf("size=%zu align=%zu type=%zu width=%zu height=%zu scale=%zu serial=%zu code=%zu\n",
        sizeof(wgpu4k_wl_event), _Alignof(wgpu4k_wl_event),
        offsetof(wgpu4k_wl_event, type), offsetof(wgpu4k_wl_event, width),
        offsetof(wgpu4k_wl_event, height), offsetof(wgpu4k_wl_event, scale),
        offsetof(wgpu4k_wl_event, serial), offsetof(wgpu4k_wl_event, code));
    return 0;
}
