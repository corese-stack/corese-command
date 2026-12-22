<!-- markdownlint-disable MD033 -->
<!-- markdownlint-disable MD041 -->

## Installation

### Linux

<div style="margin: 10px 5px;">
  <a href="https://flathub.org/fr/apps/fr.inria.corese.CoreseCommand">
    <img src="./_static/logo/badge_flathub.svg" alt="Flathub" width="150">
  </a>
</div>

```bash
curl -fsSL https://raw.githubusercontent.com/corese-stack/corese-command/main/packaging/scripts/install-linux.sh -o /tmp/corese.sh && bash /tmp/corese.sh
```

### macOS

```bash
curl -fsSL https://raw.githubusercontent.com/corese-stack/corese-command/main/packaging/scripts/install-macos.sh -o /tmp/corese.sh && bash /tmp/corese.sh
```

### Windows (Powershell)

```powershell
iwr -useb https://raw.githubusercontent.com/corese-stack/corese-command/main/packaging/scripts/install-windows.ps1 | iex
```

### Manual / Cross-platform Installation

<div style="margin: 10px 5px;">
  <a href="https://github.com/corese-stack/corese-command/releases">
    <img src="./_static/logo/badge_github.svg" alt="GitHub Release" width="150">
  </a>
  <a href="https://central.sonatype.com/artifact/fr.inria.corese/corese-command">
    <img src="./_static/logo/badge_maven.svg" alt="Maven Central" width="150">
  </a>
</div>

> You can update, uninstall, or install a specific Corese-Command version (e.g. `--install v4.7.0`) by rerunning the same script — use `--help` to see all available options.
