#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""死代码扫描器（泠瀑 bbs_clean 专用）—— 只报告，不删任何东西。

用法：
    python tools/find_dead_code.py            # 文件级：零引用的 .java 文件
    python tools/find_dead_code.py --methods  # 方法级：零调用点的方法（较慢）
    python tools/find_dead_code.py --methods src/client/java/lingfeng/bbsnext/mcef/EditorBridge.java

判定口径（很重要，避免误删）：
  * mixin 类由 *.mixins.json 注册，不走 import —— 已单独识别，不会误报。
  * 抽象基类（被 extends）算"被使用"，不会误报。
  * 字符串/JSON 里出现过的类名视为已使用（防反射 / 资源引用）。
  * 扫描结果是**线索**，不是判决：删之前仍应人工看一眼，尤其注意
    "写了但没接线"的功能（它们也是零调用，删了就丢功能）。
"""
import os
import re
import sys
import json

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "src")
SKIP_DIRS = {".git", "build", ".gradle", "run", "node_modules"}


def collect(exts):
    out = []
    for dp, dn, fn in os.walk(SRC):
        dn[:] = [d for d in dn if d not in SKIP_DIRS]
        for f in fn:
            if f.endswith(exts):
                out.append(os.path.join(dp, f).replace("\\", "/"))
    return out


def read(p):
    with open(p, encoding="utf-8", errors="replace") as fh:
        return fh.read()


def registered_mixins():
    """同时收录 `iris.IrisMixin` 全名和 `IrisMixin` 简单名（漏掉前缀会大量误报）。"""
    names = set()
    for p in collect(".mixins.json"):
        try:
            data = json.load(open(p, encoding="utf-8"))
        except Exception:
            continue
        for key in ("mixins", "client", "server", "common"):
            for entry in (data.get(key) or []):
                names.add(entry)
                names.add(entry.split(".")[-1])
    return names


def scan_files():
    java = collect(".java")
    code = {p: read(p) for p in java}
    mixins = registered_mixins()

    # 资源文件里出现过的标识符，一律视为"已使用"（防反射 / 资源引用）
    res_pool = "\n".join(read(p) for p in collect((".json", ".xml", ".properties", ".toml")))

    # 倒排索引：标识符 -> 出现过它的文件集合
    index = {}
    for p, c in code.items():
        for token in set(re.findall(r"[A-Za-z_$][A-Za-z0-9_$]*", c)):
            index.setdefault(token, set()).add(p)

    rows = []
    for p in java:
        cls = os.path.basename(p)[:-5]
        if cls in mixins:
            continue
        if index.get(cls, set()) - {p}:
            continue
        if re.search(r"\b" + re.escape(cls) + r"\b", res_pool):
            continue
        rows.append((code[p].count("\n") + 1, p))

    rows.sort(reverse=True)
    print("=== 零引用 java 文件（%d 个，%d 行）===" % (len(rows), sum(r[0] for r in rows)))
    for lines, p in rows:
        print("  %5d  %s" % (lines, os.path.relpath(p, ROOT).replace("\\", "/")))
    print("\n提示：抽象基类 / mixin / 资源引用已排除；其余仍需人工过目。")


def scan_methods(target):
    java = collect(".java")
    code = {p: read(p) for p in java}
    # 所有源码拼成池子，用于统计跨文件调用
    all_tokens = []
    for p, c in code.items():
        for m in re.finditer(r"\b([A-Za-z_$][A-Za-z0-9_$]*)\s*\(", c):
            line_start = c.rfind("\n", 0, m.start()) + 1
            line = c[line_start:c.find("\n", m.start())]
            # 跳过方法定义行本身
            if re.match(r"\s*(?:@|private|public|protected|static|final|abstract|synchronized|\w+<)", line):
                continue
            all_tokens.append(m.group(1))
    calls = {}
    for t in all_tokens:
        calls[t] = calls.get(t, 0) + 1

    targets = [target] if target else java
    print("=== 零调用点的方法 ===")
    total = 0
    for p in targets:
        if not os.path.exists(p):
            print("  (不存在) %s" % p)
            continue
        src = code.get(p.replace("\\", "/"))
        if src is None:
            src = read(p)
        dead = []
        for m in re.finditer(
            r"^\s*(?:private|public|protected)\s+(?:static\s+)?(?:final\s+)?[\w<>\[\],\.\?]+\s+(\w+)\s*\(",
            src, re.M,
        ):
            name = m.group(1)
            if name in ("handle", "main", "equals", "hashCode", "toString", "run", "call", "apply"):
                continue  # 框架回调 / 重写，天然零调用
            if calls.get(name, 0) == 0:
                dead.append(name)
        if dead:
            total += len(dead)
            print("\n  %s" % os.path.relpath(p, ROOT).replace("\\", "/"))
            for n in sorted(set(dead)):
                print("     - %s" % n)
    print("\n共 %d 个（重写方法/框架回调已按黑白名单跳过；仍需人工确认为“写了没接线”还是真废弃）" % total)


def strip_noise(src):
    """剥掉注释和字符串字面量。

    这一步是可达性分析能不能用的关键：注释里只要提到某个类名（甚至只是
    解释"我把 Foo 删掉了"），朴素的文本匹配就会把 Foo 判成"可达"。本仓库
    里就踩过：BBSModClient 的注释写着 TitleToolbarWidget，于是一整条已经
    断掉的原生顶栏链被误判成活的。
    """
    src = re.sub(r"/\*.*?\*/", " ", src, flags=re.S)
    src = re.sub(r"//[^\n]*", " ", src)
    src = re.sub(r'"(?:\\.|[^"\\\n])*"', '""', src)
    src = re.sub(r"'(?:\\.|[^'\\\n])*'", "''", src)
    return src


def scan_islands():
    """从真正的入口做可达性分析，报告不可达的"孤岛"。

    入口 = fabric.mod.json 的 entrypoint + 所有已注册 mixin。
    DTO/数据类会被入口间接拉到；只有自成闭环、谁都不引用的文件才被判为孤岛。
    """
    import collections

    java = collect(".java")
    raw = {p: read(p) for p in java}
    # 分析用"去注释 + 去 import 行"的正文：残留 import 同样会造成假可达
    body = {}
    for p, c in raw.items():
        b = strip_noise(c)
        b = re.sub(r"^\s*import[^\n]*$", " ", b, flags=re.M)
        body[p] = b

    by_class = collections.defaultdict(set)
    for p, c in raw.items():
        for m in re.finditer(r"\b(?:class|interface|enum|record)\s+(\w+)", c):
            by_class[m.group(1)].add(p)

    roots = set()
    for p in collect("fabric.mod.json"):
        try:
            data = json.load(open(p, encoding="utf-8"))
        except Exception:
            continue
        for group in (data.get("entrypoints") or {}).values():
            for entry in group:
                name = entry if isinstance(entry, str) else (entry.get("value") or "")
                for piece in re.split(r"[,:\s]+", str(name)):
                    piece = piece.strip()
                    if piece:
                        roots |= by_class.get(piece.split(".")[-1], set())
    for name in registered_mixins():
        roots |= by_class.get(name.split(".")[-1], set())

    toks = {p: set(re.findall(r"[A-Za-z_$][A-Za-z0-9_$]*", b)) for p, b in body.items()}
    reach, queue = set(roots), list(roots)
    while queue:
        for t in toks.get(queue.pop(), ()):
            for nxt in by_class.get(t, ()):
                if nxt not in reach:
                    reach.add(nxt)
                    queue.append(nxt)

    dead = sorted((p for p in java if p not in reach), key=lambda p: -raw[p].count("\n"))
    print("入口 %d 个；不可达文件 %d 个 / %d 行" % (len(roots), len(dead), sum(raw[p].count("\n") + 1 for p in dead)))
    for p in dead:
        print("  %5d  %s" % (raw[p].count("\n") + 1, os.path.relpath(p, ROOT).replace("\\", "/")))
    print("\n注意：这里列的是无人引用的孤岛；被宿主间接引用、但已经没有 UI 入口的代码不在其中。")


if __name__ == "__main__":
    args = sys.argv[1:]
    if args and args[0] == "--methods":
        scan_methods(args[1] if len(args) > 1 else None)
    elif args and args[0] == "--islands":
        scan_islands()
    else:
        scan_files()
