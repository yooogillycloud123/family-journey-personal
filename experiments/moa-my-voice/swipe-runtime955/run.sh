#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural921-evidence
adb install -r /tmp/neural-probe/probe.apk
timeout 120 adb shell am instrument -w -r com.moa.pipelineqa/.Probe933 | tee /tmp/moa-neural921-evidence/swipe.txt
grep -F 'R955_ACTUAL_READER_KINETIC_INTERMEDIATE_AND_SETTLE_GEOMETRY_PASS' /tmp/moa-neural921-evidence/swipe.txt
