#include "bridge.h"
#include <jni.h>
#include <string>

extern "C" {

JNIEXPORT jlong JNICALL
Java_com_nezih_kmpgameoflife_GameEngine_nCreate(JNIEnv *env, jobject thiz) {
  return (jlong)gol_create();
}

JNIEXPORT void JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nDestroy(
    JNIEnv *env, jobject thiz, jlong handle) {
  gol_destroy((GameStateHandle)handle);
}

JNIEXPORT void JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nAddCell(
    JNIEnv *env, jobject thiz, jlong handle, jlong x, jlong y) {
  gol_add_cell((GameStateHandle)handle, (int64_t)x, (int64_t)y);
}

JNIEXPORT void JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nTick(
    JNIEnv *env, jobject thiz, jlong handle) {
  gol_tick((GameStateHandle)handle);
}

JNIEXPORT void JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nClear(
    JNIEnv *env, jobject thiz, jlong handle) {
  gol_clear((GameStateHandle)handle);
}

JNIEXPORT jint JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nGetCellCount(
    JNIEnv *env, jobject thiz, jlong handle) {
  return (jint)gol_get_cell_count((GameStateHandle)handle);
}

JNIEXPORT jint JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nGetCells(
    JNIEnv *env, jobject thiz, jlong handle, jlongArray xBuffer,
    jlongArray yBuffer, jint maxCount) {
  jlong *xElements = env->GetLongArrayElements(xBuffer, NULL);
  jlong *yElements = env->GetLongArrayElements(yBuffer, NULL);

  int count = gol_get_cells((GameStateHandle)handle, (int64_t *)xElements,
                            (int64_t *)yElements, (int32_t)maxCount);

  env->ReleaseLongArrayElements(xBuffer, xElements, 0);
  env->ReleaseLongArrayElements(yBuffer, yElements, 0);

  env->ReleaseLongArrayElements(xBuffer, xElements, 0);
  env->ReleaseLongArrayElements(yBuffer, yElements, 0);

  return count;
}

JNIEXPORT void JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nLoadFromString(
    JNIEnv *env, jobject thiz, jlong handle, jstring data) {
  const char *nativeString = env->GetStringUTFChars(data, 0);
  gol_load_from_string((GameStateHandle)handle, nativeString);
  env->ReleaseStringUTFChars(data, nativeString);
}

JNIEXPORT jstring JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nSaveToString(
    JNIEnv *env, jobject thiz, jlong handle) {
  char *result = gol_save_to_string((GameStateHandle)handle);
  jstring js = env->NewStringUTF(result);
  gol_free_string(result);
  return js;
}

JNIEXPORT jint JNICALL Java_com_nezih_kmpgameoflife_GameEngine_nGetGeneration(
    JNIEnv *env, jobject thiz, jlong handle) {
  return gol_get_generation((GameStateHandle)handle);
}

JNIEXPORT void JNICALL
Java_com_nezih_kmpgameoflife_GameEngine_nSetMaxGenerations(JNIEnv *env,
                                                           jobject thiz,
                                                           jlong handle,
                                                           jint max) {
  gol_set_max_generations((GameStateHandle)handle, max);
}

JNIEXPORT jboolean JNICALL
Java_com_nezih_kmpgameoflife_GameEngine_nIsMaxGenerationsReached(JNIEnv *env,
                                                                 jobject thiz,
                                                                 jlong handle) {
  return (jboolean)(gol_is_max_generations_reached((GameStateHandle)handle)
                        ? 1
                        : 0);
}
}
