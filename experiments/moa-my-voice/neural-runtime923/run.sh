#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural923-evidence
adb install -r /tmp/neural-probe/probe.apk
adb shell run-as com.moa.neuraltest mkdir -p files/neural_tts
adb exec-in "run-as com.moa.neuraltest sh -c 'cat > files/neural_tts/kokoro_int8_fp16.litertlm'" < /tmp/kokoro.litertlm
adb shell run-as com.moa.neuraltest ls -l files/neural_tts/kokoro_int8_fp16.litertlm
trap 'adb logcat -d -s MOA_NEURAL917 AudioTrack AudioTrack-JNI > /tmp/moa-neural923-evidence/audio-log.txt || true' EXIT
timeout 780 adb shell am instrument -w -r com.moa.neuraltest/.Probe923 | tee /tmp/moa-neural923-evidence/runtime.txt
grep -F 'R923_RUNTIME_PASS' /tmp/moa-neural923-evidence/runtime.txt
