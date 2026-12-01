package com.juhyeon.moacollector;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Plain-Java core (no Android classes): walks the phone storage including every sub-folder,
 * picks the MOA source files Claude needs, and writes them into Download/moa_sources_*.zip.
 */
public final class Collector {

    public interface Progress {
        void update(String message);
    }

    public static final class Req {
        public final String name;
        public final String why;
        public final String lib;
        public final boolean optional;
        final Pattern key;
        final String ext;
        public final List<File> files = new ArrayList<File>();
        public boolean fuzzy;

        Req(String name, String key, String why, String lib, boolean optional) {
            this.name = name;
            this.key = Pattern.compile(key);
            this.why = why;
            this.lib = lib;
            this.optional = optional;
            this.ext = name.substring(name.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        }
    }

    static final class Item {
        final String tag;
        final String entry;
        final File file;

        Item(String tag, String entry, File file) {
            this.tag = tag;
            this.entry = entry;
            this.file = file;
        }
    }

    public static final class Result {
        public final List<Req> reqs = requirements();
        public final List<File> extras = new ArrayList<File>();
        public final List<File> skippedBig = new ArrayList<File>();
        public final List<String> listing = new ArrayList<String>();
        public final List<String> errors = new ArrayList<String>();
        public final List<File> outputs = new ArrayList<File>();
        public int dirs;
        public int files;
        public String rootPath = "";
    }

    static final Pattern OKEXT = Pattern.compile("\\.(zip|json|txt|md|java|kt|7z|b64|py|xml|gradle)$");
    static final Pattern EXTRA = Pattern.compile("source|native|소스|iconhost");
    static final Pattern DUP = Pattern.compile("\\s*[(\\[]\\d+[)\\]](?=\\.[^.]*$)");
    static final long BIG = 50L * 1024 * 1024;
    static final long PART = 190L * 1024 * 1024;

    static List<Req> requirements() {
        List<Req> r = new ArrayList<Req>();
        r.add(new Req("MOA_R725_source_QA.zip", "r725.*source", "동기화 핵심 소스 6개", "에어팟안드로이드/", false));
        r.add(new Req("MOA_R727_source_QA.zip", "r727.*source", "페어링·허브·LAN 소스 3개", "에어팟안드로이드/", false));
        r.add(new Req("native_sources.json", "native_sources", "원격·업데이트 소스 4개", "에어팟안드로이드/MOA_R731_WIP_20261126/", false));
        r.add(new Req("moa-r753-native-dex-qa.zip", "r753.*native", "기기 간 연결 소스 2개", "에어팟안드로이드/MOA_Intelligence_Plus_First_20261127/R753_NATIVE_LEARNING_20261127/", false));
        r.add(new Req("MOA_R721_Release_And_Source.zip", "r721.*(release|source)", "촬영 썸네일 소스 1개", "에어팟안드로이드/", false));
        r.add(new Req("MOA_R245_SOURCE_ONLY_NO_KEYS.zip", "r245.*source", "네이버 저장 소스", "모아_프로젝트_근거_20261103/R245_NATIVE_ACCESSIBILITY_COVER_BETA_20261110/", false));
        r.add(new Req("MOA_R249_SOURCE_ONLY_NO_KEYS.zip", "r249.*source", "네이버 저장 소스", "모아_프로젝트_근거_20261103/R249_REAL_MOA_INTERACTIVE_RELAY_20261110/", false));
        r.add(new Req("MOA_R251_SOURCE_ONLY_NO_KEYS.zip", "r251.*source", "네이버 저장 소스", "모아_프로젝트_근거_20261103/R251_ACCESSIBILITY_RESTORE_STATUS_POPUP_20261110/", false));
        r.add(new Req("MOA_R781_ENGLISH_FIRST_SCENE_LED_DEX_QA_NOT_APK.zip", "r781.*english", "Sol 엔진 남은 문구", "에어팟안드로이드/MOA_R781_REGION_SOL_RESILIENT_20261128/", true));
        r.add(new Req("MOA_R781_SOURCE_DEX_QA_NOT_APK.zip", "r781_source", "Sol 엔진 R781 소스", "에어팟안드로이드/MOA_R781_REGION_SOL_RESILIENT_20261128/", true));
        r.add(new Req("MOA_PC_P04_R709_sync_source.zip", "p04.*sync|r709.*sync_source", "PC 동기화 소스", "(최상위)/", true));
        return r;
    }

    static String norm(String s) {
        return DUP.matcher(s.toLowerCase(Locale.ROOT)).replaceFirst("");
    }

    static String rel(String rootPath, File f) {
        String a = f.getAbsolutePath();
        return a.startsWith(rootPath + "/") ? a.substring(rootPath.length() + 1) : a;
    }

    static String clean(String s) {
        return s.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ');
    }

    static boolean listed(String rel) {
        String l = rel.toLowerCase(Locale.ROOT);
        return l.startsWith("download/") || l.startsWith("documents/");
    }

    static String iso(long t) {
        return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.ROOT).format(new Date(t));
    }

    public static String mb(long b) {
        if (b < 1024 * 1024) return Math.max(1, Math.round(b / 1024.0)) + " KB";
        return String.format(Locale.ROOT, "%.1f MB", b / 1048576.0);
    }

    static void addUnique(List<File> list, File f) {
        for (int i = 0; i < list.size(); i++) {
            File g = list.get(i);
            if (g.length() == f.length()) {
                // same file twice (e.g. "name (1).zip"): keep the plain name
                if (f.getName().length() < g.getName().length()) list.set(i, f);
                return;
            }
        }
        list.add(f);
    }

    static String unique(Set<String> names, String entry) {
        String e = entry;
        int i = 1;
        while (!names.add(e.toLowerCase(Locale.ROOT))) {
            i++;
            int dot = entry.lastIndexOf('.');
            int slash = entry.lastIndexOf('/');
            e = dot > slash ? entry.substring(0, dot) + "__" + i + entry.substring(dot) : entry + "__" + i;
        }
        return e;
    }

    public static Result run(File root, File outDir, Progress p) throws IOException {
        Result res = new Result();
        res.rootPath = root.getAbsolutePath();
        Map<String, Req> exact = new HashMap<String, Req>();
        for (Req q : res.reqs) exact.put(norm(q.name), q);

        // 1) walk every folder (Android/ and hidden folders skipped)
        List<File> pool = new ArrayList<File>();
        ArrayDeque<File> stack = new ArrayDeque<File>();
        Set<String> seenDirs = new HashSet<String>();
        stack.push(root);
        while (!stack.isEmpty()) {
            File d = stack.pop();
            String canon;
            try {
                canon = d.getCanonicalPath();
            } catch (IOException e) {
                canon = d.getAbsolutePath();
            }
            if (!seenDirs.add(canon)) continue;
            File[] kids = d.listFiles();
            if (kids == null) continue;
            res.dirs++;
            for (File f : kids) {
                String name = f.getName();
                if (f.isDirectory()) {
                    if (name.startsWith(".")) continue;
                    if (d == root && name.equals("Android")) continue;
                    stack.push(f);
                    continue;
                }
                if (!f.isFile()) continue;
                res.files++;
                String rel = rel(res.rootPath, f);
                if (listed(rel)) res.listing.add(clean(rel) + "\t" + f.length() + "\t" + iso(f.lastModified()));
                if (name.toLowerCase(Locale.ROOT).startsWith("moa_sources_")) continue; // earlier outputs
                Req q = exact.get(norm(name));
                if (q != null) addUnique(q.files, f);
                else pool.add(f);
            }
            if (p != null && res.dirs % 50 == 0) {
                p.update("찾는 중… 폴더 " + res.dirs + "개 · 파일 " + res.files + "개");
            }
        }

        // 2) originals not found by exact name: same extension + key words
        Set<File> used = new HashSet<File>();
        for (Req q : res.reqs) {
            if (!q.files.isEmpty()) continue;
            for (File f : pool) {
                String n = norm(f.getName());
                if (n.endsWith(q.ext) && q.key.matcher(n).find()) {
                    addUnique(q.files, f);
                    used.add(f);
                }
            }
            q.fuzzy = !q.files.isEmpty();
        }

        // 3) other source files: name has source/native/소스, or any .java
        Set<String> seen = new HashSet<String>();
        for (File f : pool) {
            if (used.contains(f)) continue;
            String n = norm(f.getName());
            boolean src = n.endsWith(".java") || (OKEXT.matcher(n).find() && EXTRA.matcher(n).find());
            if (!src) continue;
            if (!seen.add(n + "|" + f.length())) continue;
            if (f.length() > BIG) res.skippedBig.add(f);
            else res.extras.add(f);
        }
        final String rp = res.rootPath;
        Comparator<File> byPath = new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return rel(rp, a).compareTo(rel(rp, b));
            }
        };
        Collections.sort(res.extras, byPath);
        Collections.sort(res.skippedBig, byPath);
        Collections.sort(res.listing);

        // 4) zip items, split into parts of about 190 MB
        Set<String> names = new HashSet<String>();
        List<Item> items = new ArrayList<Item>();
        for (Req q : res.reqs) {
            for (int i = 0; i < q.files.size(); i++) {
                File f = q.files.get(i);
                String entry = "required/" + ((i == 0 && !q.fuzzy) ? q.name : clean(rel(rp, f)));
                items.add(new Item(q.fuzzy ? "required-similar" : "required", unique(names, entry), f));
            }
        }
        for (File f : res.extras) items.add(new Item("extra", unique(names, "extra/" + clean(rel(rp, f))), f));

        List<List<Item>> parts = new ArrayList<List<Item>>();
        List<Item> cur = new ArrayList<Item>();
        long sz = 0;
        long total = 0;
        for (Item it : items) {
            long l = it.file.length();
            total += l;
            if (!cur.isEmpty() && sz + l > PART) {
                parts.add(cur);
                cur = new ArrayList<Item>();
                sz = 0;
            }
            cur.add(it);
            sz += l;
        }
        parts.add(cur);

        if (!outDir.isDirectory() && !outDir.mkdirs()) throw new IOException("저장 폴더를 만들 수 없습니다: " + outDir);
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.ROOT).format(new Date());
        byte[] buf = new byte[1 << 16];
        long done = 0;
        int count = 0;
        for (int pi = 0; pi < parts.size(); pi++) {
            String nm = "moa_sources_" + stamp + (parts.size() > 1 ? "_part" + (pi + 1) + "of" + parts.size() : "") + ".zip";
            File out = new File(outDir, nm);
            ZipOutputStream z = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(out), 1 << 16));
            try {
                z.setLevel(1);
                if (pi == 0) putText(z, "_file_list.tsv", listingText(res));
                for (Item it : parts.get(pi)) {
                    InputStream in;
                    try {
                        in = new BufferedInputStream(new FileInputStream(it.file), 1 << 16);
                    } catch (IOException e) {
                        res.errors.add(it.entry + "\t열기 실패: " + e.getMessage());
                        continue;
                    }
                    try {
                        ZipEntry ze = new ZipEntry(it.entry);
                        ze.setTime(it.file.lastModified());
                        z.putNextEntry(ze);
                        try {
                            int n;
                            while ((n = in.read(buf)) > 0) {
                                z.write(buf, 0, n);
                                done += n;
                            }
                        } catch (IOException e) {
                            res.errors.add(it.entry + "\t읽기 실패: " + e.getMessage());
                        }
                        z.closeEntry();
                    } finally {
                        in.close();
                    }
                    count++;
                    if (p != null) p.update("묶는 중… " + count + "/" + items.size() + " · " + mb(done) + " / " + mb(total));
                }
                putText(z, "_manifest.txt", manifest(res, parts.get(pi), pi, parts.size()));
            } finally {
                z.close();
            }
            res.outputs.add(out);
        }
        return res;
    }

    static void putText(ZipOutputStream z, String name, String text) throws IOException {
        ZipEntry ze = new ZipEntry(name);
        ze.setTime(System.currentTimeMillis());
        z.putNextEntry(ze);
        z.write(text.getBytes("UTF-8"));
        z.closeEntry();
    }

    static String listingText(Result r) {
        StringBuilder sb = new StringBuilder("path\tbytes\tmodified\n");
        for (String s : r.listing) sb.append(s).append('\n');
        return sb.toString();
    }

    static String manifest(Result r, List<Item> part, int pi, int parts) {
        StringBuilder sb = new StringBuilder();
        sb.append("MOA collector APK manifest\n");
        sb.append("created\t").append(iso(System.currentTimeMillis())).append('\n');
        sb.append("root\t").append(r.rootPath).append('\n');
        sb.append("scanned\tdirs=").append(r.dirs).append("\tfiles=").append(r.files).append('\n');
        sb.append("part\t").append(pi + 1).append('/').append(parts).append('\n');
        sb.append("\n[required]\n");
        for (Req q : r.reqs) {
            if (q.files.isEmpty()) {
                sb.append("MISSING\t").append(q.name).append("\tlibrary=").append(q.lib).append('\n');
            } else {
                for (File f : q.files) {
                    sb.append(q.fuzzy ? "SIMILAR\t" : "OK\t").append(q.name).append('\t').append(clean(rel(r.rootPath, f)))
                            .append('\t').append(f.length()).append('\t').append(iso(f.lastModified())).append('\n');
                }
            }
        }
        sb.append("\n[extra_count]\t").append(r.extras.size()).append('\n');
        sb.append("\n[skipped_over_50MB]\n");
        for (File f : r.skippedBig) sb.append(clean(rel(r.rootPath, f))).append('\t').append(f.length()).append('\n');
        sb.append("\n[errors]\n");
        for (String e : r.errors) sb.append(clean(e)).append('\n');
        sb.append("\n[entries_in_this_part]\ntag\tentry\tbytes\tmodified\tpath\n");
        for (Item it : part) {
            sb.append(it.tag).append('\t').append(it.entry).append('\t').append(it.file.length()).append('\t')
                    .append(iso(it.file.lastModified())).append('\t').append(clean(rel(r.rootPath, it.file))).append('\n');
        }
        return sb.toString();
    }

    public static String summary(Result r) {
        int need = 0, needGot = 0, opt = 0, optGot = 0;
        for (Req q : r.reqs) {
            boolean got = !q.files.isEmpty();
            if (q.optional) {
                opt++;
                if (got) optGot++;
            } else {
                need++;
                if (got) needGot++;
            }
        }
        StringBuilder sb = new StringBuilder("끝났습니다.\n\n");
        sb.append("필수 원본 ").append(needGot).append('/').append(need)
                .append(" · 권장 ").append(optGot).append('/').append(opt).append('\n');
        sb.append("함께 넣은 소스 ").append(r.extras.size()).append("개 · 파일 이름 목록 ").append(r.listing.size()).append("줄\n\n");
        for (File o : r.outputs) sb.append("저장됨: 다운로드/").append(o.getName()).append(" (").append(mb(o.length())).append(")\n");
        sb.append("\n이제 Claude 대화에서 첨부 버튼으로 위 zip 파일").append(r.outputs.size() > 1 ? "들을" : "을").append(" 보내면 끝입니다.");
        return sb.toString();
    }

    public static String details(Result r) {
        StringBuilder sb = new StringBuilder();
        for (Req q : r.reqs) {
            if (q.files.isEmpty()) {
                sb.append("✗ ").append(q.name).append(q.optional ? " (권장)" : "").append("\n   폰에 없음 · ChatGPT 라이브러리 › ").append(q.lib).append("\n\n");
            } else {
                sb.append("✓ ").append(q.name).append(q.fuzzy ? "  (비슷한 이름)" : "").append('\n');
                for (File f : q.files) sb.append("   ").append(rel(r.rootPath, f)).append(" · ").append(mb(f.length())).append('\n');
                sb.append('\n');
            }
        }
        if (!r.skippedBig.isEmpty()) {
            sb.append("50 MB가 넘어 뺀 파일 ").append(r.skippedBig.size()).append("개\n");
            for (File f : r.skippedBig) sb.append("   ").append(rel(r.rootPath, f)).append(" · ").append(mb(f.length())).append('\n');
            sb.append('\n');
        }
        if (!r.errors.isEmpty()) {
            sb.append("읽지 못한 파일 ").append(r.errors.size()).append("개\n");
            for (String e : r.errors) sb.append("   ").append(e).append('\n');
        }
        return sb.toString();
    }
}
