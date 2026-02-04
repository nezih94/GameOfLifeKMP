cmake_minimum_required(VERSION 3.10)
project(GameOfLifeNative)

set(CMAKE_CXX_STANDARD 17)

# Core library source files
set(SOURCE_FILES
    src/game_of_life.cpp
    src/bridge.cpp
)

# Header files (for IDE support)
set(HEADER_FILES
    src/game_of_life.hpp
    src/bridge.h
)

# Create a static library for the core logic (useful for JNI/iOS linkage)
add_library(game_of_life_lib STATIC ${SOURCE_FILES} ${HEADER_FILES})
target_include_directories(game_of_life_lib PUBLIC src)

# Create the CLI executable
add_executable(game_of_life_cli src/main.cpp)
target_link_libraries(game_of_life_cli game_of_life_lib)
