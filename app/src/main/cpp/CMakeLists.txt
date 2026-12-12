cmake_minimum_required(VERSION 3.22.1)
project("minx_native_bridge")

add_library(
        minx_native_bridge
        SHARED
        native_bridge.cpp
)

find_library(log-lib log)
find_library(android-lib android)

target_link_libraries(
        minx_native_bridge
        ${log-lib}
        ${android-lib}
)
