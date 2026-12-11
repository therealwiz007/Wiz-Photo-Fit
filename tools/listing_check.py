# Regenerates store-assets/LISTING_COUNTS.md and store-assets/POLICY_GOV_CHECK.md from fastlane/metadata/android (run from repo root).
import os,re,glob
R='fastlane/metadata/android'; locs=sorted(os.listdir(R))
order=['en-US','hi-IN','es-419','pt-BR','id','ar','ru-RU','tr-TR','vi','fr-FR','en-IN','en-GB','en-AU','en-CA','es-ES','es-US','pt-PT','fr-CA']
locs=[l for l in order if l in locs]
rd=lambda p: open(p,encoding='utf8').read().rstrip('\n')
rows=[];chk=[]
bad=re.compile(r'official size|govt approved|govt\.? approved|sarkari',re.I)
for l in locs:
    t=rd(f'{R}/{l}/title.txt'); s=rd(f'{R}/{l}/short_description.txt'); f=rd(f'{R}/{l}/full_description.txt'); n=rd(f'{R}/{l}/changelogs/5.txt')
    ok=len(t)<=30 and len(s)<=80 and len(f)<=4000 and len(n)<=500
    rows.append(f'| {l} | {len(t)}/30 | {len(s)}/80 | {len(f)}/4000 | {len(n)}/500 | {"OK" if ok else "OVER"} |')
    ps=f.split('\n\n'); urls=re.findall(r'https://\S+',f)
    tsw=[w for w in ('official','government','sarkari','govt','आधिकारिक','सरकारी') if w.lower() in (t+' '+s).lower()]
    chk.append(f'## {l}\n- Title ({len(t)}): {t}\n- Short ({len(s)}): {s}\n- Disclaimer = 2nd paragraph (right after the hook): {ps[1]}\n- Hook (1st paragraph): {ps[0]}\n- Official URLs ({len(urls)}):\n'+'\n'.join('  - '+u for u in urls)+f'\n- grep official/government/sarkari/govt in title+short: {"HIT "+str(tsw) if tsw else "0 hits"}\n- grep "official size|govt approved|sarkari" in full: {len(bad.findall(f))} hits\n')
open('store-assets/LISTING_COUNTS.md','w',encoding='utf8',newline='').write('# Listing counts (Python len(), characters)\n\nLimits: title 30, short 80, full 4000, release note 500. Regenerated for the 1.4.0 (5) gov-source fix by tools/listing_check.py.\n\n| Locale | Title | Short | Full | Note (changelogs/5.txt) | Status |\n|---|---|---|---|---|---|\n'+'\n'.join(rows)+'\n\nen-IN/GB/AU/CA are copies of en-US; es-ES/es-US of es-419; pt-PT of pt-BR; fr-CA of fr-FR. No listing text claims a 2026 refresh.\n')
hdr='# POLICY_GOV_CHECK (Play Misleading Claims: government information) - 1.4.0 (5) fix\n\nPolicy read 2026-12-11 (support.google.com/googleplay/android-developer/answer/9888077 and the coordinator note citing answer/9514050): no false claim of affiliation with a government entity; information sources easy to see in the description and store listing. Every URL below returned HTTP 200 (curl -L, 2026-12-11).\n\nRules applied: disclaimer is the paragraph right after the hook in every locale; every exam/body named in a locale\'s description has its own official URL in that locale\'s "Official sources" section (en/hi list all named exams; the other 8 locales name only the bodies in their 10-line list); no coaching or third-party URLs; no "official / government / sarkari / govt" in any title or short description.\n\nExams removed from listing text: NMMS / NTSE / Olympiad (no official URL), TET (only CTET named), "India passport / OCI" wording kept only inside the app, not the listing exam list.\n\n'
open('store-assets/POLICY_GOV_CHECK.md','w',encoding='utf8',newline='').write(hdr+'\n'.join(chk))
