#ifndef WGPU4K_GLFW_NATIVE_HANDLES_H
#define WGPU4K_GLFW_NATIVE_HANDLES_H
#define GLFW_INCLUDE_NONE
#include <GLFW/glfw3.h>
#include <stdint.h>
#ifdef __cplusplus
extern "C" {
#endif
int wgpu4k_glfw_platform(void);
void* wgpu4k_glfw_cocoa_window(GLFWwindow* window);
void* wgpu4k_glfw_x11_display(void);
uint64_t wgpu4k_glfw_x11_window(GLFWwindow* window);
void* wgpu4k_glfw_wayland_display(void);
void* wgpu4k_glfw_wayland_window(GLFWwindow* window);
#ifdef __cplusplus
}
#endif
#endif
