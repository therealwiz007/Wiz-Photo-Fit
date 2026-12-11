#!/bin/sh
# Renders store art with headless Chrome: sh tools/store-art/render.sh <in.html|svg> <out.png> <w> <h>
# Chrome path: set CHROME, else the Windows or macOS default.
if [ -z "$CHROME" ]; then
  if [ -f "/c/Program Files/Google/Chrome/Application/chrome.exe" ]; then CHROME="/c/Program Files/Google/Chrome/Application/chrome.exe"
  else CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"; fi
fi
"$CHROME" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 --window-size="$3,$4" --default-background-color=00000000 --screenshot="$2" "file:///$(cd "$(dirname "$1")" && (pwd -W 2>/dev/null || pwd))/$(basename "$1")" 2>/dev/null
