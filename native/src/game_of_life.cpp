#include "game_of_life.hpp"
#include <algorithm>
#include <map>
#include <sstream>

namespace gol {

GameOfLife::GameOfLife() {}

void GameOfLife::addLiveCell(Coordinate x, Coordinate y) {
  aliveCells.insert({x, y});
}

void GameOfLife::clear() {
  aliveCells.clear();
  currentGeneration = 0;
}

bool GameOfLife::isAlive(Coordinate x, Coordinate y) const {
  return aliveCells.find({x, y}) != aliveCells.end();
}

std::vector<GameOfLife::Point> GameOfLife::getLiveCells() const {
  return std::vector<Point>(aliveCells.begin(), aliveCells.end());
}

void GameOfLife::tick() {
  std::map<Point, int> neighborCounts;

  // For each live cell, increment neighbor counts for all 8 neighbors
  for (const auto &cell : aliveCells) {
    for (int64_t dx = -1; dx <= 1; ++dx) {
      for (int64_t dy = -1; dy <= 1; ++dy) {
        if (dx == 0 && dy == 0)
          continue;
        neighborCounts[{cell.first + dx, cell.second + dy}]++;
      }
    }
  }

  std::set<Point> nextGeneration;

  // Apply rules
  // Rule 1: Alive cell with < 2 or > 3 neighbors dies. (Implicitly dies if not
  // added to nextGeneration) Rule 2: Dead cell with == 3 neighbors becomes
  // alive. Rule 3: Alive cell with 2 or 3 neighbors stays alive.

  for (const auto &entry : neighborCounts) {
    Point p = entry.first;
    int count = entry.second;
    bool currentlyAlive = isAlive(p.first, p.second);

    if (currentlyAlive && (count == 2 || count == 3)) {
      nextGeneration.insert(p);
    } else if (!currentlyAlive && count == 3) {
      nextGeneration.insert(p);
    }
  }

  aliveCells = nextGeneration;
  currentGeneration++;
}

int GameOfLife::getGeneration() const { return currentGeneration; }

void GameOfLife::setMaxGenerations(int max) { maxGenerations = max; }

bool GameOfLife::isMaxGenerationsReached() const {
  return currentGeneration >= maxGenerations;
}

void GameOfLife::run(int generations) {
  for (int i = 0; i < generations; ++i) {
    tick();
  }
}

void GameOfLife::loadFromStream(std::istream &in) {
  std::string line;
  // Check header
  if (std::getline(in, line)) {
    // Trim whitespace just in case
    line.erase(line.find_last_not_of(" \n\r\t") + 1);
    if (line != "#Life 1.06") {
      // Depending on strictness, we might error or just try to parse.
      // The prompt implies strict "Life 1.06" format.
      // Let's assume if it doesn't start with header it might be just coords,
      // but specs say "Input is ... in Life 1.06 format" For robustness, lets
      // check.
      if (line.empty())
        return;
      // If first line isn't header, reset stream? Or just parse it if it looks
      // like numbers? Lets assume standard Life 1.06
    }
  }

  Coordinate x, y;
  while (in >> x >> y) {
    addLiveCell(x, y);
  }
  currentGeneration = 0;
}

void GameOfLife::writeToStream(std::ostream &out) const {
  out << "#Life 1.06" << std::endl;
  for (const auto &cell : aliveCells) {
    out << cell.first << " " << cell.second << std::endl;
  }
}

} // namespace gol
