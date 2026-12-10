#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural911-evidence
adb install -r experiments/moa-my-voice/neural-runtime911/app/build/outputs/apk/debug/app-debug.apk
adb shell run-as com.moa.neuraltest mkdir -p files
adb exec-in run-as com.moa.neuraltest sh -c 'cat > files/kokoro.litertlm' < /tmp/kokoro.litertlm
adb shell run-as com.moa.neuraltest ls -l files/kokoro.litertlm
timeout 600 adb shell am instrument -w -r com.moa.neuraltest/.Probe | tee /tmp/moa-neural911-evidence/runtime.txt
grep -F 'NEURAL_RUNTIME_PASS' /tmp/moa-neural911-evidence/runtime.txt
for i in 0 1 2;do adb exec-out run-as com.moa.neuraltest cat "files/sample$i.wav" > "/tmp/moa-neural911-evidence/sample$i.wav";done
