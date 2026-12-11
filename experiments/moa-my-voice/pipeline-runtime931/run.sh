#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural921-evidence
adb install -r /tmp/neural-probe/probe.apk
timeout 180 adb shell am instrument -w -r com.moa.pipelineqa/.Probe931 | tee /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R931_RUNTIME_PASS (local synthetic response; no real ChatGPT call)' /tmp/moa-neural921-evidence/runtime.txt
