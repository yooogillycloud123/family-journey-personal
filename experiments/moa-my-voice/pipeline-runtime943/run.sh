#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural921-evidence
adb install -r /tmp/neural-probe/probe.apk
timeout 180 adb shell am instrument -w -r com.moa.pipelineqa/.Probe933 | tee /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R933_RUNTIME_PASS (local synthetic response; no real ChatGPT call)' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R935_SCOPED_RETRY_AND_25_UTTERANCE_SINGLE_PASSAGE_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R935_LONG_TRANSCRIPT_240_LINES_LOSSLESS_SPLIT_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R937_LOCAL_SPEAKER_CLUSTER_SYNTHETIC_VECTOR_AND_EXISTING_TRANSLATION_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R943_REAL_MEDIASTORE_LINK_DEDUP_PART_RECALL_SUGGEST_UNLINK_PRESERVES_CARD_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R943_SANITIZED_DIAGNOSTIC_PASS' /tmp/moa-neural921-evidence/runtime.txt
