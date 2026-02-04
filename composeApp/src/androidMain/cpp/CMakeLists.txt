cmake_minimum_required(VERSION 3.10)
project(GameOfLifeAndroid)

# Import the core library
add_subdirectory(../../../../native/ native_build)

# Create the JNI library
add_library(game_of_life_jni SHARED
    jni_bridge.cpp
)

# Link against the core library
target_link_libraries(game_of_life_jni game_of_life_lib)
