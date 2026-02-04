#include "bridge.h"
#include "game_of_life.hpp"
#include <sstream>

extern "C" {

GameStateHandle gol_create() { return new gol::GameOfLife(); }

void gol_destroy(GameStateHandle handle) {
  if (handle) {
    delete static_cast<gol::GameOfLife *>(handle);
  }
}

void gol_add_cell(GameStateHandle handle, int64_t x, int64_t y) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  game->addLiveCell(x, y);
}

void gol_tick(GameStateHandle handle) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  game->tick();
}

void gol_clear(GameStateHandle handle) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  game->clear();
}

int32_t gol_get_cell_count(GameStateHandle handle) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  return (int32_t)game->getLiveCells().size();
}

int32_t gol_get_cells(GameStateHandle handle, int64_t *x_buffer,
                      int64_t *y_buffer, int32_t max_count) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  auto cells = game->getLiveCells();
  int32_t count = 0;
  for (const auto &cell : cells) {
    if (count >= max_count)
      break;
    x_buffer[count] = cell.first;
    y_buffer[count] = cell.second;
    count++;
  }
  return count;
}

void gol_load_from_string(GameStateHandle handle, const char *data) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  std::stringstream ss(data);
  game->loadFromStream(ss);
}

char *gol_save_to_string(GameStateHandle handle) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  std::stringstream ss;
  game->writeToStream(ss);
  std::string s = ss.str();
  char *res = new char[s.length() + 1];
  std::strcpy(res, s.c_str());
  return res;
}

void gol_free_string(char *str) {
  if (str) {
    delete[] str;
  }
}

int gol_get_generation(GameStateHandle handle) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  return game->getGeneration();
}

void gol_set_max_generations(GameStateHandle handle, int max) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  game->setMaxGenerations(max);
}

int gol_is_max_generations_reached(GameStateHandle handle) {
  auto game = static_cast<gol::GameOfLife *>(handle);
  return game->isMaxGenerationsReached() ? 1 : 0;
}
}
