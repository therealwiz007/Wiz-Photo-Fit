#!/usr/bin/env python3
"""Frames the REAL emulator captures (store-assets/raw/*.png) into 1080x1920 store screenshots + the feature graphic.
HTML here is only the frame and headline; every device screen is an unedited adb screencap.
Run: python tools/store-art/make_shots.py"""
import pathlib, subprocess
root = pathlib.Path(__file__).resolve().parents[2]
art = root / "tools/store-art"; out = root / "store-assets/screenshots"; out.mkdir(parents=True, exist_ok=True)
import os, tempfile, sys
tmp = pathlib.Path(os.environ.get("SHOT_TMP", tempfile.gettempdir())) / "wpf-shots"; tmp.mkdir(exist_ok=True, parents=True)
# Real captures only. EN set = raw*_en.png ; HI set = raw*_hi.png (Hindi UI). Shot 7 is the Hindi home in both sets.
# Headline <= 32 chars, subline <= 60 chars.
SHOTS = {
 "en": [
  ("raw1_en.png", "Photo + signature.<br>One go.", "Every exam links to its official notice"),
  ("raw2_en.png", "Fix a size error.<br>In seconds.", "Type what the portal asked for"),
  ("raw3_en.png", "Every size<br>has a source.", "Not a government app. Check the official notice"),
  ("raw4_en.png", "Name and date strip.", "Added on the photo for forms that ask"),
  ("raw5_en.png", "Compress to any KB.", "Many photos at once, each under your limit"),
  ("raw6_en.png", "Passport and ID prints.", "Cut-line sheets on 4x6 or A4 paper"),
  ("raw7_hi.png", "Works in Hindi.", "10 languages, the same simple screens"),
  ("raw8_en.png", "Light and dark.", "Follows your phone's theme"),
 ],
 "hi": [
  ("raw1_hi.png", "फोटो + हस्ताक्षर।<br>एक साथ।", "हर परीक्षा का आधिकारिक नोटिस लिंक के साथ"),
  ("raw2_hi.png", "साइज़ एरर ठीक करें।<br>सेकंडों में।", "पोर्टल ने जो माँगा, वही लिखें"),
  ("raw3_hi.png", "हर साइज़ का<br>स्रोत।", "सरकारी ऐप नहीं। आधिकारिक नोटिस देखें"),
  ("raw4_hi.png", "नाम और तारीख़ की पट्टी।", "जिन फ़ॉर्म में माँगी जाए, फोटो पर जोड़ें"),
  ("raw5_hi.png", "जितने KB चाहिए, उतने।", "कई फोटो एक साथ, हर एक आपकी सीमा में"),
  ("raw6_hi.png", "पासपोर्ट और ID प्रिंट।", "4x6 या A4 शीट, कट-लाइन के साथ"),
  ("raw7_hi.png", "हिंदी में भी।", "10 भाषाएँ, वही आसान स्क्रीन"),
  ("raw8_hi.png", "लाइट और डार्क।", "आपके फ़ोन की थीम के हिसाब से"),
 ]}
HI_CSS = "h1{letter-spacing:0;font-size:70px;line-height:98px;top:56px}.sub{top:272px}"
OUTDIR = {"en": out, "hi": root / "store-assets/screenshots-hi-IN"}
FONT = f"@font-face{{font-family:J;src:url('{art.as_uri()}/jakarta.ttf');font-weight:200 800}}@font-face{{font-family:M;src:url('{art.as_uri()}/dmmono.ttf')}}"
def render(html, png, w, h):
    f = tmp / (pathlib.Path(png).stem + ".html"); f.write_text(html, encoding='utf-8')
    subprocess.run(["sh", str(art / "render.sh"), str(f), str(png), str(w), str(h)], check=True)
for lang, shots in SHOTS.items():
  OUTDIR[lang].mkdir(parents=True, exist_ok=True)
  for i, (raw, head, sub) in enumerate(shots, 1):
    html = f"""<!doctype html><meta charset=utf-8><style>{FONT}
html,body{{margin:0}}body{{width:1080px;height:1920px;background:#F7F8FC;position:relative;overflow:hidden;font-family:J,'Nirmala UI','Noto Sans Devanagari',sans-serif}}
.blob{{position:absolute;right:-220px;top:400px;width:760px;height:760px;border-radius:50%;background:linear-gradient(135deg,#4338CA,#312E81)}}
.blob2{{position:absolute;left:-260px;bottom:120px;width:520px;height:520px;border-radius:50%;background:#EEF0F9}}
h1{{position:absolute;left:70px;right:70px;top:72px;margin:0;font-size:78px;line-height:88px;font-weight:800;color:#12142A;letter-spacing:-1.5px}}
.sub{{position:absolute;left:70px;right:70px;top:262px;margin:0;font-size:36px;line-height:44px;font-weight:600;color:#5A5F7D}}
.bar{{position:absolute;left:70px;top:340px;width:140px;height:10px;border-radius:5px;background:#38BDF8}}
.dev{{position:absolute;left:70px;top:420px;width:940px;height:1500px;border-radius:84px 84px 0 0;border:14px solid #12142A;border-bottom:0;overflow:hidden;box-shadow:0 30px 80px rgba(18,20,42,.35);background:#000}}
.dev img{{width:912px;display:block}}{HI_CSS if lang == 'hi' else ''}</style>
<div class=blob></div><div class=blob2></div><h1>{head}</h1><p class=sub>{sub}</p><div class=bar></div>
<div class=dev><img src="{root.as_uri()}/store-assets/raw/{raw}"></div>"""
    render(html, OUTDIR[lang] / f"{i}.png", 1080, 1920)
# feature graphic: wordmark + value line + real capture card + Snip
card = f"{root.as_uri()}/store-assets/raw/raw1_result.png"
fg = f"""<!doctype html><meta charset=utf-8><style>{FONT}
html,body{{margin:0}}body{{width:1024px;height:500px;background:#F7F8FC;position:relative;overflow:hidden;font-family:J,sans-serif}}
.blob{{position:absolute;right:-120px;top:-90px;width:620px;height:620px;border-radius:50%;background:linear-gradient(135deg,#4338CA,#312E81)}}
.w{{position:absolute;left:96px;top:150px;font-size:64px;font-weight:800;color:#12142A;letter-spacing:-1px;white-space:nowrap}}.w b{{color:#4338CA}}
.v{{position:absolute;left:98px;top:238px;font-size:30px;font-weight:600;color:#5A5F7D}}
.bar{{position:absolute;left:98px;top:300px;width:110px;height:8px;border-radius:4px;background:#38BDF8}}
.card{{position:absolute;left:590px;top:150px;width:340px;height:152px;border-radius:26px;overflow:hidden;background:#fff;box-shadow:0 14px 40px rgba(18,20,42,.35)}}
.card div{{position:absolute;inset:0;background:url('{card}') -14.7px -416px/369.4px auto no-repeat}}
.pill{{position:absolute;left:590px;top:326px;padding:10px 20px;border-radius:30px;background:#fff;font-family:M;font-size:22px;color:#12142A;box-shadow:0 10px 30px rgba(18,20,42,.3)}}
.snip{{position:absolute;left:700px;top:290px;width:190px;height:190px}}</style>
<div class=blob></div><div class=w>Wiz Photo <b>Fit</b></div><div class=v>Exam photo & sign, exact KB</div><div class=bar></div>
<div class=card><div></div></div><img class=snip src="{root.as_uri()}/store-assets/mascot/snip-proud.svg">"""
render(fg, root / "store-assets/feature-graphic-1024x500.png", 1024, 500)
print("done")
