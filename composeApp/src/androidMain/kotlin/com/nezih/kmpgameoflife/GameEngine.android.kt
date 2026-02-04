package com.nezih.kmpgameoflife

actual class GameEngine {
    private var handle: Long = 0

    init {
        handle = nCreate()
    }

    actual fun destroy() {
        if (handle != 0L) {
            nDestroy(handle)
            handle = 0
        }
    }

    actual fun addCell(x: Long, y: Long) {
        if (handle != 0L) nAddCell(handle, x, y)
    }

    actual fun tick() {
        if (handle != 0L) nTick(handle)
    }

    actual fun clear() {
        if (handle != 0L) nClear(handle)
    }

    actual fun getCellCount(): Int {
        if (handle != 0L) return nGetCellCount(handle)
        return 0
    }
    
    actual fun getCells(xBuffer: LongArray, yBuffer: LongArray, maxCount: Int): Int {
         if (handle != 0L) return nGetCells(handle, xBuffer, yBuffer, maxCount)
         return 0
    }
    
    actual fun loadFromString(data: String) {
        if (handle != 0L) nLoadFromString(handle, data)
    }
    
    actual fun saveToString(): String {
        if (handle != 0L) return nSaveToString(handle)
        return ""
    }

    actual fun getGeneration(): Int {
        if (handle != 0L) return nGetGeneration(handle)
        return 0
    }

    actual fun setMaxGenerations(max: Int) {
        if (handle != 0L) nSetMaxGenerations(handle, max)
    }

    actual fun isMaxGenerationsReached(): Boolean {
        if (handle != 0L) return nIsMaxGenerationsReached(handle)
        return false
    }

    // JNI methods
    private external fun nCreate(): Long
    private external fun nDestroy(handle: Long)
    private external fun nAddCell(handle: Long, x: Long, y: Long)
    private external fun nTick(handle: Long)
    private external fun nClear(handle: Long)
    private external fun nGetCellCount(handle: Long): Int
    private external fun nGetCells(handle: Long, xBuffer: LongArray, yBuffer: LongArray, maxCount: Int): Int
    private external fun nLoadFromString(handle: Long, data: String)
    private external fun nSaveToString(handle: Long): String
    private external fun nGetGeneration(handle: Long): Int
    private external fun nSetMaxGenerations(handle: Long, max: Int)
    private external fun nIsMaxGenerationsReached(handle: Long): Boolean

    companion object {
        init {
            System.loadLibrary("game_of_life_jni")
        }
    }
}
