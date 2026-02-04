#ifndef GOL_BRIDGE_H
#define GOL_BRIDGE_H

#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef void *GameStateHandle;

// Create a new game state
GameStateHandle gol_create();

// Destroy a game state
void gol_destroy(GameStateHandle handle);

// Add a live cell
void gol_add_cell(GameStateHandle handle, int64_t x, int64_t y);

// Run generations
void gol_tick(GameStateHandle handle);

// Clear the board
void gol_clear(GameStateHandle handle);

// Get number of live cells
int32_t gol_get_cell_count(GameStateHandle handle);

// Get live cells (populates arrays)
// Returns the number of cells actually written
int32_t gol_get_cells(GameStateHandle handle, int64_t *x_buffer,
                      int64_t *y_buffer, int32_t max_count);

// Load from string using Life 1.06 format
void gol_load_from_string(GameStateHandle handle, const char *data);

// Save to string using Life 1.06 format
// Returns a pointer to a string that MUST be freed by gol_free_string
char *gol_save_to_string(GameStateHandle handle);

// Free the string returned by gol_save_to_string
void gol_free_string(char *str);

// Generation tracking
int gol_get_generation(GameStateHandle handle);
void gol_set_max_generations(GameStateHandle handle, int max);
int gol_is_max_generations_reached(GameStateHandle handle);

#ifdef __cplusplus
}
#endif

#endif // GOL_BRIDGE_H
