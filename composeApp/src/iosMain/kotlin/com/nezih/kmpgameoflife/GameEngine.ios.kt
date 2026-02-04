package com.nezih.kmpgameoflife

import kotlinx.cinterop.*
import com.nezih.kmpgameoflife.cinterop.*

@OptIn(ExperimentalForeignApi::class)
actual class GameEngine {
    private var handle: GameStateHandle? = null

    init {
        handle = gol_create()
    }

    actual fun destroy() {
        if (handle != null) {
            gol_destroy(handle)
            handle = null
        }
    }

    actual fun addCell(x: Long, y: Long) {
        val h = handle ?: return
        gol_add_cell(h, x, y)
    }

    actual fun tick() {
        val h = handle ?: return
        gol_tick(h)
    }

    actual fun clear() {
        val h = handle ?: return
        gol_clear(h)
    }

    actual fun getCellCount(): Int {
        val h = handle ?: return 0
        return gol_get_cell_count(h)
    }
    
    actual fun getCells(xBuffer: LongArray, yBuffer: LongArray, maxCount: Int): Int {
        val h = handle ?: return 0
        // Pin the arrays to get stable pointers
        xBuffer.usePinned { xPinned ->
            yBuffer.usePinned { yPinned ->
                // gol_get_cells expects int64_t* which corresponds to LongVar*
                return gol_get_cells(
                    h, 
                    xPinned.addressOf(0), 
                    yPinned.addressOf(0), 
                    maxCount
                )
            }
        }
    }
    
    actual fun loadFromString(data: String) {
        val h = handle ?: return
        gol_load_from_string(h, data)
    }
    
    actual fun saveToString(): String {
        val h = handle ?: return ""
        val cString = gol_save_to_string(h) ?: return ""
        val kString = cString.toKString()
        gol_free_string(cString)
        return kString
    }

    actual fun getGeneration(): Int {
        val h = handle ?: return 0
        return gol_get_generation(h)
    }

    actual fun setMaxGenerations(max: Int) {
        val h = handle ?: return
        gol_set_max_generations(h, max)
    }

    actual fun isMaxGenerationsReached(): Boolean {
        val h = handle ?: return false
        return gol_is_max_generations_reached(h) != 0
    }
}
