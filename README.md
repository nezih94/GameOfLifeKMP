# KMP Game of Life

This project is a Conway’s Game of Life simulation built with Kotlin Multiplatform. The core engine is written in C++, integrated through JNI on Android and cinterop on iOS, with the UI built using Compose Multiplatform.

The simulation operates on two rules:
- If an “alive” cell has less than 2 or more than 3 alive neighbours ( in any of the 8
surrounding cells), it becomes dead.
- If a “dead” cell had "exactly" 3 alive neighbours, it becomes alive.
## Screenshots

<img src="docs/ss1.png" width="200" alt="Screenshot 1">
<img src="docs/ss2.png" width="200" alt="Screenshot 2">
<img src="docs/ss3.png" width="200" alt="Screenshot 3">
<img src="docs/ss4.png" width="200" alt="Screenshot 4">
