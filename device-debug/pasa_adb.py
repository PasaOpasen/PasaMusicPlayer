#!/usr/bin/env python3
"""ADB-хелпер для ручной проверки Pasa Music Player на телефоне."""

from __future__ import annotations

import argparse
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent
OUT = ROOT / "out"
PACKAGE = "com.pasa.musicplayer.debug"
ACTIVITY = f"{PACKAGE}/com.pasa.musicplayer.MainActivity"
TABS = [
    "Главное",
    "Песни",
    "Очереди",
    "Станции",
    "Теги",
    "Исполнители",
    "Альбомы",
    "Папки",
]


def adb(*args: str, timeout: int = 25, binary: bool = False) -> subprocess.CompletedProcess:
    return subprocess.run(
        ["adb", *args],
        capture_output=True,
        timeout=timeout,
        text=not binary,
    )


def ensure_out() -> Path:
    OUT.mkdir(parents=True, exist_ok=True)
    return OUT


def dump_xml(path: Path | None = None) -> ET.Element:
    ensure_out()
    target = path or (OUT / "cur.xml")
    adb("shell", "uiautomator", "dump", "/sdcard/pasa-ui.xml")
    pulled = adb("pull", "/sdcard/pasa-ui.xml", str(target))
    if pulled.returncode != 0 or not target.is_file() or target.stat().st_size == 0:
        time.sleep(0.4)
        adb("shell", "uiautomator", "dump", "/sdcard/pasa-ui.xml")
        adb("pull", "/sdcard/pasa-ui.xml", str(target))
    return ET.parse(target).getroot()


def parse_bounds(bounds: str) -> tuple[int, int, int, int]:
    left, right = bounds.split("][")
    x1, y1 = map(int, left[1:].split(","))
    x2, y2 = map(int, right[:-1].split(","))
    return x1, y1, x2, y2


def center(bounds: str) -> tuple[int, int]:
    x1, y1, x2, y2 = parse_bounds(bounds)
    return (x1 + x2) // 2, (y1 + y2) // 2


def nodes(root: ET.Element) -> list[ET.Element]:
    found = []
    for node in root.iter("node"):
        bounds = node.attrib.get("bounds", "")
        if bounds and bounds != "[0,0][0,0]":
            found.append(node)
    return found


def label(node: ET.Element) -> str:
    return (node.attrib.get("text") or node.attrib.get("content-desc") or "").strip()


def find_nodes(root: ET.Element, text: str, exact: bool = False) -> list[ET.Element]:
    hits = []
    for node in nodes(root):
        value = label(node)
        if not value:
            continue
        if value == text if exact else text in value:
            hits.append(node)
    return hits


def tap_xy(x: int, y: int) -> None:
    adb("shell", "input", "tap", str(x), str(y))


def tap_bounds(bounds: str) -> tuple[int, int]:
    x, y = center(bounds)
    tap_xy(x, y)
    return x, y


def swipe(x1: int, y1: int, x2: int, y2: int, ms: int = 280) -> None:
    adb("shell", "input", "swipe", str(x1), str(y1), str(x2), str(y2), str(ms))


def screenshot(name: str) -> Path:
    ensure_out()
    path = OUT / f"{name}.png"
    with path.open("wb") as handle:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=handle, check=True)
    return path


def window_dump() -> str:
    return adb("shell", "dumpsys", "window").stdout


def media_dump() -> str:
    return adb("shell", "dumpsys", "media_session").stdout


def playback_block() -> str:
    lines = media_dump().splitlines()
    for index, line in enumerate(lines):
        if f"package={PACKAGE}" in line:
            return "\n".join(lines[index : index + 14])
    return "no session"


def status() -> dict[str, str]:
    devices = adb("devices", "-l").stdout.strip()
    pid = adb("shell", "pidof", PACKAGE).stdout.strip()
    power = adb("shell", "dumpsys", "power").stdout
    window = window_dump()
    playback = playback_block()
    wakefulness = next((line.strip() for line in power.splitlines() if "mWakefulness=" in line), "")
    locked = "isKeyguardShowing=true" in window
    focus = next((line.strip() for line in window.splitlines() if "mCurrentFocus=" in line), "")
    keep = "KEEP_SCREEN_ON" in adb("shell", "dumpsys", "window", "windows").stdout
    playing = "state=3" in playback
    paused = "state=2" in playback
    return {
        "devices": devices,
        "pid": pid or "-",
        "wakefulness": wakefulness,
        "locked": str(locked),
        "focus": focus,
        "keep_screen_on": str(keep),
        "playing": str(playing),
        "paused": str(paused),
        "playback": playback,
    }


def print_status() -> int:
    info = status()
    for key in ("devices", "pid", "wakefulness", "locked", "focus", "keep_screen_on", "playing", "paused"):
        print(f"{key}: {info[key]}")
    print(info["playback"])
    if info["locked"] == "True":
        print("Телефон заблокирован. Нужен PIN пользователя, угадывать его нельзя.")
        return 2
    if not info["pid"] or info["pid"] == "-":
        print("Приложение не запущено.")
        return 1
    return 0


def keep_awake() -> None:
    adb("shell", "svc", "power", "stayon", "usb")
    print("stayon usb включён. Для этой проверки музыка должна играть, а «Не гасить экран» должна быть включена.")


def wait_ui(seconds: float = 1.2) -> None:
    time.sleep(seconds)


def tap_text(text: str, exact: bool = False) -> int:
    root = dump_xml()
    hits = find_nodes(root, text, exact=exact)
    visible = []
    for node in hits:
        _, y1, _, y2 = parse_bounds(node.attrib["bounds"])
        if 80 <= y1 <= 1500 and y2 > y1:
            visible.append(node)
    if not visible:
        print(f"Не найдено: {text}")
        return 2
    x, y = tap_bounds(visible[0].attrib["bounds"])
    print(f"tap {label(visible[0])!r} @ {x},{y}")
    return 0


def open_settings() -> int:
    root = dump_xml()
    labels = [label(node) for node in nodes(root)]
    if "Поиск по настройкам" in labels:
        print("settings already open")
        return 0
    gears = [node for node in nodes(root) if node.attrib.get("content-desc") == "Настройки"]
    if not gears:
        print("Шестерёнка настроек не найдена")
        return 2
    tap_bounds(gears[0].attrib["bounds"])
    wait_ui()
    print("settings opened")
    return 0


def open_tab(name: str) -> int:
    if name not in TABS:
        print("Неизвестная вкладка:", name)
        print("Доступны:", ", ".join(TABS))
        return 2
    for _ in range(10):
        root = dump_xml()
        hits = [
            node
            for node in nodes(root)
            if node.attrib.get("content-desc") == name
            and parse_bounds(node.attrib["bounds"])[1] >= 1350
        ]
        if hits:
            tap_bounds(hits[0].attrib["bounds"])
            wait_ui()
            print(f"tab {name}")
            return 0
        swipe(80, 1416, 640, 1416, 250)
        wait_ui(0.5)
    print(f"Вкладка не найдена: {name}")
    return 2


def scroll_settings_to(text: str) -> ET.Element | None:
    open_settings()
    for _ in range(8):
        swipe(360, 420, 360, 1050, 250)
        time.sleep(0.2)
    for _ in range(18):
        root = dump_xml()
        hits = find_nodes(root, text, exact=True)
        for node in hits:
            _, y1, _, _ = parse_bounds(node.attrib["bounds"])
            if 180 <= y1 <= 1180:
                return node
        swipe(360, 1050, 360, 420, 280)
        time.sleep(0.3)
    return None


def toggle_setting(title: str) -> int:
    node = scroll_settings_to(title)
    if node is None:
        print(f"Пункт не найден: {title}")
        return 2
    root = dump_xml()
    _, y1, _, y2 = parse_bounds(node.attrib["bounds"])
    cy = (y1 + y2) // 2
    switch = None
    for candidate in nodes(root):
        if candidate.attrib.get("checkable") != "true":
            continue
        _, sy1, _, sy2 = parse_bounds(candidate.attrib["bounds"])
        if abs(((sy1 + sy2) // 2) - cy) < 80:
            switch = candidate
            break
    target = switch if switch is not None else node
    before = target.attrib.get("checked")
    tap_bounds(target.attrib["bounds"])
    wait_ui(0.6)
    print(f"toggle {title}: before={before}")
    return 0


def print_dump() -> None:
    root = dump_xml()
    for node in nodes(root):
        value = label(node)
        if not value:
            continue
        extra = ""
        if node.attrib.get("checkable") == "true":
            extra = f" checked={node.attrib.get('checked')}"
        print(f"{node.attrib.get('bounds')} {value}{extra}")


def prepare() -> int:
    keep_awake()
    info = status()
    if "device" not in info["devices"]:
        print(info["devices"])
        return 1
    if info["locked"] == "True":
        print("Разблокируйте телефон PIN-кодом.")
        return 2
    if info["pid"] == "-":
        adb("shell", "am", "start", "-n", ACTIVITY)
        wait_ui(1.5)
    if info["playing"] != "True":
        print("Музыка сейчас не играет. Запустите песню, иначе через ~30 секунд экран погаснет.")
    if info["keep_screen_on"] != "True":
        print("Нет флага KEEP_SCREEN_ON. Включите в настройках «Не гасить экран».")
    return print_status()


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="Проверка Pasa Music Player по USB")
    sub = parser.add_subparsers(dest="cmd", required=True)
    sub.add_parser("status")
    sub.add_parser("prepare")
    sub.add_parser("keep-awake")
    sub.add_parser("dump")
    shot = sub.add_parser("shot")
    shot.add_argument("name")
    tap = sub.add_parser("tap")
    tap.add_argument("text")
    tap.add_argument("--exact", action="store_true")
    tab = sub.add_parser("tab")
    tab.add_argument("name")
    sub.add_parser("settings")
    toggle = sub.add_parser("toggle")
    toggle.add_argument("title")
    find = sub.add_parser("goto-setting")
    find.add_argument("title")
    return parser


def main() -> int:
    args = build_parser().parse_args()
    if args.cmd == "status":
        return print_status()
    if args.cmd == "prepare":
        return prepare()
    if args.cmd == "keep-awake":
        keep_awake()
        return 0
    if args.cmd == "dump":
        print_dump()
        return 0
    if args.cmd == "shot":
        path = screenshot(args.name)
        print(path)
        return 0
    if args.cmd == "tap":
        return tap_text(args.text, exact=args.exact)
    if args.cmd == "tab":
        return open_tab(args.name)
    if args.cmd == "settings":
        return open_settings()
    if args.cmd == "toggle":
        return toggle_setting(args.title)
    if args.cmd == "goto-setting":
        node = scroll_settings_to(args.title)
        if node is None:
            print("MISSING")
            return 2
        print(node.attrib.get("bounds"), label(node))
        return 0
    return 1


if __name__ == "__main__":
    sys.exit(main())
