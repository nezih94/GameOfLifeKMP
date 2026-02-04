
cd "$(dirname "$0")"
mkdir -p ios_build/ios_arm64
mkdir -p ios_build/ios_simulator_arm64
mkdir -p ios_build/ios_x64

echo "Building for iOS Device (arm64)..."
clang++ -c -std=c++17 src/game_of_life.cpp src/bridge.cpp -Isrc -arch arm64 -isysroot $(xcrun --sdk iphoneos --show-sdk-path)
ar rcs ios_build/ios_arm64/libgameoflife.a game_of_life.o bridge.o
rm game_of_life.o bridge.o

echo "Building for iOS Simulator (arm64)..."
clang++ -c -std=c++17 src/game_of_life.cpp src/bridge.cpp -Isrc -arch arm64 -isysroot $(xcrun --sdk iphonesimulator --show-sdk-path)
ar rcs ios_build/ios_simulator_arm64/libgameoflife.a game_of_life.o bridge.o
rm game_of_life.o bridge.o

echo "Building for iOS Simulator (x86_64)..."
clang++ -c -std=c++17 src/game_of_life.cpp src/bridge.cpp -Isrc -arch x86_64 -isysroot $(xcrun --sdk iphonesimulator --show-sdk-path)
ar rcs ios_build/ios_x64/libgameoflife.a game_of_life.o bridge.o
rm game_of_life.o bridge.o

echo "Build complete. Libraries in ios_build/"

