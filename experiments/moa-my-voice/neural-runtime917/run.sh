#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural917-evidence
adb install -r /tmp/neural-probe/probe.apk
adb shell run-as com.moa.neuraltest mkdir -p files/neural_tts
adb exec-in "run-as com.moa.neuraltest sh -c 'cat > files/neural_tts/kokoro_int8_fp16.litertlm'" < /tmp/kokoro.litertlm
adb shell run-as com.moa.neuraltest ls -l files/neural_tts/kokoro_int8_fp16.litertlm
timeout 780 adb shell am instrument -w -r com.moa.neuraltest/.Probe917 | tee /tmp/moa-neural917-evidence/runtime.txt
grep -F 'R917_RUNTIME_PASS' /tmp/moa-neural917-evidence/runtime.txt
