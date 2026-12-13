cmake_minimum_required(VERSION 3.22.1)

project(boothiefilters)

add_library(
    boothiefilters
    SHARED
    filters.cpp
)

find_library(
    android-lib
    android
)

find_library(
    jnigraphics-lib
    jnigraphics
)

target_link_libraries(
    boothiefilters
    ${android-lib}
    ${jnigraphics-lib}
)