#ifndef WGPU4K_RUNTIME_H
#define WGPU4K_RUNTIME_H
#ifdef __linux__
/* NULL after successful process-wide initialization; otherwise a stable error. */
const char * wgpu4kWgpuLoadError(void);
#else
static inline const char * wgpu4kWgpuLoadError(void) { return 0; }
#endif
#endif
