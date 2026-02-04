package com.nezih.kmpgameoflife

expect class GameEngine() {
    fun addCell(x: Long, y: Long)
    fun tick()
    fun clear()
    fun getCellCount(): Int
    fun getCells(xBuffer: LongArray, yBuffer: LongArray, maxCount: Int): Int
    fun loadFromString(data: String)
    fun saveToString(): String
    fun getGeneration(): Int
    fun setMaxGenerations(max: Int)
    fun isMaxGenerationsReached(): Boolean
    fun destroy()
}
