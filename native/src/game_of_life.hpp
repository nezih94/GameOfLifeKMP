#ifndef GAME_OF_LIFE_HPP
#define GAME_OF_LIFE_HPP

#include <cstdint>
#include <iostream>
#include <set>
#include <string>
#include <utility>
#include <vector>

namespace gol {

class GameOfLife {
public:
  using Coordinate = int64_t;
  using Point = std::pair<Coordinate, Coordinate>;

  GameOfLife();

  // Add a live cell
  void addLiveCell(Coordinate x, Coordinate y);

  // Run one generation
  void tick();

  // Run N generations
  void run(int generations);

  // Get current live cells
  std::vector<Point> getLiveCells() const;

  // Clear the board
  void clear();

  // Check if a cell is alive (useful for rendering viewports)
  bool isAlive(Coordinate x, Coordinate y) const;

  // Generation tracking
  int getGeneration() const;
  void setMaxGenerations(int max);
  bool isMaxGenerationsReached() const;

  // Load from Life 1.06 format
  void loadFromStream(std::istream &in);

  // Write to Life 1.06 format
  void writeToStream(std::ostream &out) const;

private:
  std::set<Point> aliveCells;
  int currentGeneration = 0;
  int maxGenerations = 10;
};

} // namespace gol

#endif // GAME_OF_LIFE_HPP
