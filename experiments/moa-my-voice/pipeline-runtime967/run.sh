#!/bin/bash
set -euo pipefail
mkdir -p /tmp/moa-neural921-evidence
adb install -r /tmp/neural-probe/probe.apk
adb shell pm grant com.moa.pipelineqa android.permission.POST_NOTIFICATIONS
timeout 180 adb shell am instrument -w -r com.moa.pipelineqa/.Probe933 | tee /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R933_RUNTIME_PASS (local synthetic response; no real ChatGPT call)' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R935_SCOPED_RETRY_AND_25_UTTERANCE_SINGLE_PASSAGE_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R935_LONG_TRANSCRIPT_240_LINES_LOSSLESS_SPLIT_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R937_LOCAL_SPEAKER_CLUSTER_SYNTHETIC_VECTOR_AND_EXISTING_TRANSLATION_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R943_REAL_MEDIASTORE_LINK_DEDUP_PART_RECALL_SUGGEST_UNLINK_PRESERVES_CARD_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R943_SANITIZED_DIAGNOSTIC_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R945_NATIVE_VIEWER_OPEN_NAVIGATE_CLOSE_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R945_DYNAMIC_SHORTCUT_REGISTERED_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R945_NOTIFICATION_RESTORE_AND_OPT_OUT_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R947_EXACT_NATIVE_ENGINE_CAPSULE_FAST_ADAPTER_SELECTION_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R951_ORIGINAL_BOOK_ONE_CHILD_DECK_EIGHT_CHILD_ROW_AND_MIC_SLOT_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R949_PER_JOB_RESPONSE_DIAGNOSTIC_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F "R953_SAFE_PREFLIGHT_BACKOFF_AND_SAME_JOB_COMMIT_PASS" /tmp/moa-neural921-evidence/runtime.txt
grep -F "R953_OPT_IN_ONE_AMBIGUOUS_REPLAY_ONLY_PASS" /tmp/moa-neural921-evidence/runtime.txt
grep -F "R953_LEGACY_RECOVERY_AND_SAFE_RETRY_CAP_PASS" /tmp/moa-neural921-evidence/runtime.txt
grep -F "R953_REPLAY_OPT_OUT_BEFORE_SEND_PASS" /tmp/moa-neural921-evidence/runtime.txt

grep -F "R955_READER_PREVIEW_ACTIVE_HEADER_SHORTCUT_BODY_GEOMETRY_PASS" /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R957_DETAIL_JOURNAL_SOURCE_VALIDATION_LEGACY_AND_SHELF_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R957_RECORDING_STAGE_COUNTERS_AND_CHUNK_DEDUP_PASS' /tmp/moa-neural921-evidence/runtime.txt
adb shell pm clear com.moa.pipelineqa
timeout 120 adb shell am instrument -w -r com.moa.pipelineqa/.Probe957Swipe | tee /tmp/moa-neural921-evidence/swipe957.txt
grep -F 'R957_ACTUAL_READER_LIVE_INDEX_AND_FIXED_DOCK_PASS' /tmp/moa-neural921-evidence/swipe957.txt

grep -F 'R959_METRIC_LIST_EXACT_MEMBERS_AND_READ_ONLY_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R959_BODY_EXAMPLE_ANSWER_SHARED_PLAYBACK_ROUTE_PASS' /tmp/moa-neural921-evidence/swipe957.txt

grep -F 'R961_SHELF_TODAY_DUE_DEDUP_STRUCTURED_SNAPSHOT_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R961_QUIET_DEFAULT_TOGGLE_AND_BORDERED_CARD_SAVE_PASS' /tmp/moa-neural921-evidence/swipe957.txt

grep -F 'R963_AUTO_START_DEFAULT_TOGGLE_AND_64_GUARD_STATES_PASS' /tmp/moa-neural921-evidence/runtime.txt

grep -F 'R965_ATTENTION_TRASH_RESTORE_SHARED_JOB_SOURCE_PRESERVATION_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R965_SOURCE_EXAMPLE_ANSWER_PLAY_PAUSE_RESUME_RANGE_SEEK_AND_ROW_ACTIONS_PASS' /tmp/moa-neural921-evidence/swipe957.txt

grep -F 'R967_PERSISTENT_PURGE_BULK_RESTORE_SOURCE_SAFE_PASS' /tmp/moa-neural921-evidence/runtime.txt
grep -F 'R967_TRASH_BORDER_AND_ROW_ACTIONS_PASS' /tmp/moa-neural921-evidence/swipe957.txt
