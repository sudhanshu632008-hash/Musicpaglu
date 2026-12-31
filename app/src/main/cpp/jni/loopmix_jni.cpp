// JNI bridge for the Automix loop mix renderer (native/loopmix/). Every call
// but render() is made while the mix is being set up; render() runs on the
// player's playback thread, inside its audio sink.
//
// Copyright (C) 2026 Kushagra Singh. GPL-3.0-or-later, with the rest of BitChord.
#include <jni.h>

#include <algorithm>
#include <atomic>
#include <memory>
#include <mutex>
#include <new>
#include <unordered_map>

#include "loopmix/loop_mix_renderer.h"

using bitchord::loopmix::Deck;
using bitchord::loopmix::Envelope;
using bitchord::loopmix::Renderer;

namespace {

std::mutex gHandleMutex;
std::unordered_map<jlong, std::shared_ptr<Renderer>> gHandles;
std::atomic<jlong> gNextHandle{1};

std::shared_ptr<Renderer> Lookup(jlong handle) {
  if (handle <= 0) return nullptr;
  std::lock_guard<std::mutex> lock(gHandleMutex);
  auto it = gHandles.find(handle);
  return it != gHandles.end() ? it->second : nullptr;
}

Deck* DeckOf(const std::shared_ptr<Renderer>& renderer, jint index) {
  if (!renderer || index < 0 || index > 1) return nullptr;
  return &renderer->deck(index);
}

}  // namespace

extern "C" {

JNIEXPORT jlong JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativeCreate(JNIEnv*, jclass, jint sampleRate) {
  auto raw = new (std::nothrow) Renderer(sampleRate);
  if (raw == nullptr) return 0;
  std::shared_ptr<Renderer> renderer(raw);
  const jlong id = gNextHandle.fetch_add(1, std::memory_order_relaxed);
  std::lock_guard<std::mutex> lock(gHandleMutex);
  gHandles.emplace(id, std::move(renderer));
  return id;
}

JNIEXPORT void JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativeDestroy(JNIEnv*, jclass, jlong handle) {
  if (handle <= 0) return;
  std::shared_ptr<Renderer> removed;
  {
    std::lock_guard<std::mutex> lock(gHandleMutex);
    auto it = gHandles.find(handle);
    if (it != gHandles.end()) {
      removed = std::move(it->second);
      gHandles.erase(it);
    }
  }
  // `removed` drops outside the lock; any concurrent render() holding a shared_ptr stays safe.
}

JNIEXPORT void JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativeSetDeck(
    JNIEnv* env, jclass, jlong handle, jint index, jfloatArray left, jfloatArray right,
    jdouble regionStart, jlong loopStart, jlong loopEnd, jdouble releaseAt,
    jdoubleArray knotFrames, jdoubleArray knotPositions, jboolean runOn, jdouble stopAt,
    jdouble preroll, jfloat level) {
  auto renderer = Lookup(handle);
  Deck* deck = DeckOf(renderer, index);
  if (deck == nullptr) return;
  const jsize frames = std::min(env->GetArrayLength(left), env->GetArrayLength(right));
  deck->left.resize(frames);
  deck->right.resize(frames);
  env->GetFloatArrayRegion(left, 0, frames, deck->left.data());
  env->GetFloatArrayRegion(right, 0, frames, deck->right.data());
  deck->regionStart = regionStart;
  deck->loopStart = loopStart;
  deck->loopEnd = loopEnd;
  deck->releaseAt = releaseAt;
  const jsize knots = std::min(env->GetArrayLength(knotFrames), env->GetArrayLength(knotPositions));
  deck->knotTimes.resize(knots);
  deck->knotPositions.resize(knots);
  env->GetDoubleArrayRegion(knotFrames, 0, knots, deck->knotTimes.data());
  env->GetDoubleArrayRegion(knotPositions, 0, knots, deck->knotPositions.data());
  deck->runOn = runOn;
  deck->stopAt = stopAt;
  deck->preroll = preroll;
  deck->level = level;
}

JNIEXPORT void JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativeSetEnvelope(
    JNIEnv* env, jclass, jlong handle, jint index, jint kind, jdoubleArray times, jfloatArray values,
    jboolean exponential) {
  auto renderer = Lookup(handle);
  Deck* deck = DeckOf(renderer, index);
  if (deck == nullptr) return;
  Envelope* envelope = kind == 0 ? &deck->gain : kind == 1 ? &deck->lowDb : kind == 2 ? &deck->highPassHz : nullptr;
  if (envelope == nullptr) return;
  const jsize points = std::min(env->GetArrayLength(times), env->GetArrayLength(values));
  envelope->times.resize(points);
  envelope->values.resize(points);
  env->GetDoubleArrayRegion(times, 0, points, envelope->times.data());
  env->GetFloatArrayRegion(values, 0, points, envelope->values.data());
  envelope->exponential = exponential;
}

JNIEXPORT void JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativePrepare(JNIEnv*, jclass, jlong handle) {
  if (auto renderer = Lookup(handle)) renderer->prepare();
}

JNIEXPORT jlong JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativeFirstFrame(JNIEnv*, jclass, jlong handle) {
  auto renderer = Lookup(handle);
  return renderer ? renderer->firstFrame() : 0;
}

JNIEXPORT void JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativeRender(
    JNIEnv* env, jclass, jlong handle, jlong frame, jfloatArray interleaved, jint offsetFrames, jint frames) {
  if (frames <= 0 || offsetFrames < 0) return;
  auto renderer = Lookup(handle);
  if (!renderer) return;
  // The block must lie inside the array: render() writes 2 * frames floats.
  const jlong needed = 2 * (static_cast<jlong>(offsetFrames) + frames);
  if (interleaved == nullptr || needed > env->GetArrayLength(interleaved)) return;
  // Critical access: no copy of the block, and render() itself never calls back into Java.
  auto* samples = static_cast<jfloat*>(env->GetPrimitiveArrayCritical(interleaved, nullptr));
  if (samples == nullptr) return;
  renderer->render(frame, samples + 2 * offsetFrames, frames);
  env->ReleasePrimitiveArrayCritical(interleaved, samples, 0);
}

JNIEXPORT void JNICALL
Java_com_sudhanshu_musicpaglu_playback_loopmix_LoopMixRenderer_nativeSetFadeOut(JNIEnv*, jclass, jlong handle, jint index,
                                                                        jdouble trackSeconds) {
  auto renderer = Lookup(handle);
  Deck* deck = DeckOf(renderer, index);
  if (deck == nullptr) return;
  deck->fadeOutAt.store(trackSeconds < 0 ? -1.0
                                         : deck->releasedPositionOf(trackSeconds, renderer->sampleRate()));
}

}  // extern "C"
