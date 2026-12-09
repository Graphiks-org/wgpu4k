#ifndef WGPU4K_WAYLAND_HOST_H
#define WGPU4K_WAYLAND_HOST_H
#include <stdint.h>

typedef struct wgpu4k_wl_host wgpu4k_wl_host;
enum wgpu4k_wl_event_type {
    WGPU4K_WL_CONFIGURE=1, WGPU4K_WL_PAUSE=2, WGPU4K_WL_RESET=3,
    WGPU4K_WL_COUNT_UP=4, WGPU4K_WL_COUNT_DOWN=5, WGPU4K_WL_CLOSE=6, WGPU4K_WL_ERROR=7
};
typedef struct wgpu4k_wl_event {
    int32_t type, width, height, scale;
    uint32_t serial;
    int32_t code;
} wgpu4k_wl_event;

wgpu4k_wl_host *wgpu4k_wl_open(const char *title, int32_t width, int32_t height,
                          char *error, uint32_t error_capacity);
void *wgpu4k_wl_display(wgpu4k_wl_host *host);
void *wgpu4k_wl_surface(wgpu4k_wl_host *host);
/* Owner thread only. Returns 1 for an event, 0 for timeout/wake, -1 for error. */
int32_t wgpu4k_wl_next_event(wgpu4k_wl_host *host, wgpu4k_wl_event *event, int32_t timeout_ms);
int32_t wgpu4k_wl_set_scale(wgpu4k_wl_host *host, int32_t scale);
int32_t wgpu4k_wl_set_title(wgpu4k_wl_host *host, const char *title);
/* The only cross-thread operation; caller ensures host remains alive. */
void wgpu4k_wl_wake(wgpu4k_wl_host *host);
void wgpu4k_wl_close(wgpu4k_wl_host *host);
#endif
