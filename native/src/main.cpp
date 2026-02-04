#include "game_of_life.hpp"
#include <iostream>

int main() {
  gol::GameOfLife game;

  // Read from standard input
  game.loadFromStream(std::cin);

  // Run 10 iterations
  game.run(10);

  // Write to standard output
  game.writeToStream(std::cout);

  return 0;
}
