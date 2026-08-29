with open("/app/applet/app/src/main/java/com/example/ui/components/SearchableTopAppBar.kt", "r") as f:
    lines = f.readlines()

new_lines = []
skip = False
for i, line in enumerate(lines):
    if "onClick = onSwitchEcosystem" in line and "IconButton(" in lines[i-1]:
        # we need to pop the previous line from new_lines
        new_lines.pop()
        skip = True
        skip_count = 7
        continue
    if skip and skip_count > 0:
        skip_count -= 1
        continue
    skip = False
    new_lines.append(line)

with open("/app/applet/app/src/main/java/com/example/ui/components/SearchableTopAppBar.kt", "w") as f:
    f.writelines(new_lines)
