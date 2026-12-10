#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural921-evidence
adb install -r /tmp/neural-probe/probe.apk
adb shell run-as com.moa.neuraltest mkdir -p files/neural_tts
if [[ "$1" != ui ]]; then
 adb exec-in "run-as com.moa.neuraltest sh -c 'cat > files/neural_tts/kokoro_int8_fp16.litertlm'" < /tmp/kokoro.litertlm
fi
if [[ "$1" == gpu ]]; then
 adb exec-in "run-as com.moa.neuraltest sh -c 'cat > files/neural_tts/kokoro_int8_gpu_fp16.litertlm'" < /tmp/kokoro-gpu.litertlm
fi
timeout 1200 adb shell am instrument -w -r -e mode "$1" -e start "$2" com.moa.neuraltest/.Probe925Extended | tee /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R925_EXT_COMPLETE' /tmp/moa-neural921-evidence/runtime.txt
