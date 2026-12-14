"""Check an InterMenu pack, menus folder or individual .yml files without running scripts."""
import math
import re
import sys
from pathlib import Path

try:
    import yaml
except ImportError:
    sys.exit("需要 PyYAML。可用 python -m pip install PyYAML 安装。")


class Loader(yaml.SafeLoader):
    def construct_mapping(self, node, deep=False):
        seen = set()
        for key, _ in node.value:
            if not isinstance(key, yaml.ScalarNode):
                raise yaml.YAMLError(f"第 {key.start_mark.line + 1} 行需要标量键")
            if key.value in seen:
                raise yaml.YAMLError(f"第 {key.start_mark.line + 1} 行重复键 {key.value!r}")
            seen.add(key.value)
        return super().construct_mapping(node, deep)


CLICKS = set("all left right shift_left shift_right middle number_key double_click drop "
             "control_drop swap_offhand creative window_border_left window_border_right unknown".split())
EVENTS = {"open", "post_open", "click", "close"}
FUNCTION = re.compile(r"(?m)^\s*function\s+([\w$]+)\s*\(")
CALL = re.compile(r"\butils\.([\w$]+)\s*\(")


def strings(value):
    if isinstance(value, dict):
        for child in value.values():
            yield from strings(child)
    elif isinstance(value, list):
        for child in value:
            yield from strings(child)
    elif isinstance(value, str):
        yield value


def seq(value):
    return value if isinstance(value, list) else [value]


def section(value, key):
    if not isinstance(value, dict):
        raise ValueError(f"{key} 应为映射")
    return value


def script(value, key):
    if not isinstance(value, str) or not value.strip():
        raise ValueError(f"{key} 应为非空脚本字符串")


def display(raw, path):
    obj = section(raw, path)
    if "lore" in obj and not isinstance(obj["lore"], list):
        raise ValueError(f"{path}.lore 应为列表")
    if str(obj.get("itembase", obj.get("material", ""))).lower() in ("air", "minecraft:air"):
        raise ValueError(f"{path} 不支持静态 AIR")
    amount = str(obj.get("amount", 1))
    if not any(c in amount for c in "{%@") and not (re.fullmatch(r"[0-9]+", amount) and 1 <= int(amount) <= 99):
        raise ValueError(f"{path}.amount 应为 1 到 99 的整数")


def state(raw, path):
    obj = section(raw, path)
    display(obj.get("display"), path + ".display")
    if "click-condition" in obj:
        script(obj["click-condition"], path + ".click-condition")
    for key, action in section(obj.get("actions", {}), path + ".actions").items():
        if str(key).lower() not in CLICKS:
            raise ValueError(f"{path}.actions.{key} 不是可用的点击类型")
        script(action, f"{path}.actions.{key}")
    return obj


def check_menu(doc, warn):
    layout = seq(doc.get("layout"))
    if not 1 <= len(layout) <= 6:
        raise ValueError("layout 需要 1 至 6 行")
    for i, row in enumerate(layout):
        if type(row) not in (str, int, float) or len(str(row).encode("utf-16-le")) > 18:
            raise ValueError(f"layout[{i}] 应为最多 9 格的字符串")
    chars = set("".join(map(str, layout)))
    if doc.get("on-reload", "keep") not in ("keep", "close", "reopen"):
        raise ValueError("on-reload 应为 keep、close 或 reopen")
    permission = doc.get("permission", "*")
    if not isinstance(permission, str) or not re.fullmatch(r"\S+", permission):
        raise ValueError("permission 需要非空权限节点")

    for event, code in section(doc.get("events", {}), "events").items():
        if event not in EVENTS:
            raise ValueError(f"不支持 events.{event}，可用 open、post_open、click、close")
        script(code, f"events.{event}")

    if "task" in doc:
        task = section(doc["task"], "task")
        period = str(task.get("period", "0"))
        if not re.fullmatch(r"[+-]?\d+", period):
            raise ValueError("task.period 应为整数 tick 数")
        if "script" in task:
            script(task["script"], "task.script")
        if int(period) <= 0 or "script" not in task:
            warn("定时任务缺少正周期或脚本，不会运行")

    icons = section(doc.get("icons", {}), "icons")
    interaction = section(doc.get("interaction", {}), "interaction")
    inputs = {str(c) for c in seq(interaction.get("input-slots", []))}
    icon_keys = set(map(str, icons))
    for key in inputs:
        if key not in chars or key.isspace() or key in icon_keys:
            raise ValueError(f"interaction.input-slots {key!r} 必须在布局中且不能是图标或空白")
    mode = "input" if inputs else "locked"
    if interaction.get("mode", mode) != mode:
        raise ValueError(f"当前 input-slots 对应的 interaction.mode 应为 {mode}")

    for key, raw in icons.items():
        path = f"icons.{key}"
        if len(str(key).encode("utf-16-le")) != 2:
            raise ValueError(f"{path} 需要单个字符")
        if str(key) not in chars:
            warn(f"{path} 未出现在布局中，确认是否仅作为物品模板")
        obj = state(raw, path)
        if not isinstance(obj.get("prevent-reentry", True), bool):
            raise ValueError(f"{path}.prevent-reentry 应为布尔值")
        cooldown = obj.get("cooldown", 0)
        if not re.fullmatch(r"(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?", str(cooldown)) or not math.isfinite(float(cooldown)):
            raise ValueError(f"{path}.cooldown 应为非负秒数")
        for priority, child in section(obj.get("icons", {}), path + ".icons").items():
            sub = f"{path}.icons.{priority}"
            if not re.fullmatch(r"-?\d+", str(priority)):
                raise ValueError(f"{sub} 优先级需要整数")
            script(state(child, sub).get("condition"), sub + ".condition")

    bindings = section(doc.get("bindings", {}), "bindings")
    if not isinstance(bindings.get("require-tag", False), bool):
        raise ValueError("bindings.require-tag 应为布尔值")
    for i, bind in enumerate(seq(bindings.get("items", []))):
        key = f"bindings.items[{i}]"
        item = section(bind, key).get("display")
        display(item, key + ".display")
        name = str(item.get("itembase", item.get("material", "")))
        if not name.strip() or any(c in name for c in "{%@"):
            raise ValueError(f"{key} 要求静态物品")
    for cmd in seq(bindings.get("commands", [])):
        name = cmd.strip().lower().removeprefix("/") if isinstance(cmd, str) else ""
        if name in ("im", "intermenu") or not re.fullmatch(r"[^/:\s]+", name):
            raise ValueError(f"bindings.commands 非法或保留命令 {cmd!r}")
        yield "命令", name


def files(path):
    if path.is_file():
        if path.suffix.lower() != ".yml":
            raise ValueError(f"InterMenu 只读取 .yml 文件 {path}")
        yield path, path.parent.name == "functions"
        return
    if not path.is_dir():
        raise ValueError(f"路径不存在 {path}")
    roots = [path / d for d in ("menus", "functions") if (path / d).is_dir()]
    for folder in roots or [path]:
        for f in sorted(folder.rglob("*.yml")):
            yield f, folder.name == "functions"


def main(args):
    if not args:
        sys.exit("用法：python check_menu.py <菜单包目录、menus 目录或 .yml 文件> [...]")
    seen, calls, checked = {}, set(), set()
    errors = 0
    for arg in args:
        for f, is_func in files(Path(arg)):
            if f.resolve() in checked:
                continue
            checked.add(f.resolve())
            try:
                doc = section(yaml.load(f.read_text(encoding="utf-8-sig"), Loader), str(f))
                if is_func or ("functions" in doc and "layout" not in doc):
                    code = doc.get("functions")
                    script(code, "functions")
                    symbols = [("函数", n) for n in FUNCTION.findall(code)]
                else:
                    symbols = [("菜单 ID", f.stem)]
                    symbols.extend(check_menu(doc, lambda msg: print(f"WARN {f} · {msg}")))
                for key in symbols:
                    if key in seen:
                        raise ValueError(f"{key[0]} {key[1]} 重复，首次出现于 {seen[key]}")
                    seen[key] = f
                for value in strings(doc):
                    calls.update(CALL.findall(value))
            except (OSError, ValueError, yaml.YAMLError) as e:
                print(f"ERROR {f} · {e}")
                errors += 1
    for name in sorted(calls):
        if ("函数", name) not in seen:
            print(f"WARN 未在本次检查范围内找到 utils.{name}，请确认部署依赖")
    if not checked:
        sys.exit("未找到 .yml 文件")
    print(f"静态检查 {len(checked)} 个文件，{errors} 个错误。未执行脚本或解析外部物品库。")
    return int(errors != 0)


if __name__ == "__main__":
    try:
        sys.exit(main(sys.argv[1:]))
    except ValueError as e:
        sys.exit(str(e))
