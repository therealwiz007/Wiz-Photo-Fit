"""Rebuild presets.json as a VERIFIED-ONLY set (Play: every government figure needs an original, working source).
Each kept preset points to the specific official notice it was read from; numbers were re-read from that document on verifiedOn."""
import json,sys
P='app/src/main/assets/presets.json'
d=json.load(open(P,encoding='utf-8'))
by={p['id']:p for p in d['presets']}
V='2026-12-15'
NTA_NOTE=" The notice gives file sizes only; the pixel size is our suggestion. Specs change every cycle: check the current notice."
def keep(id_,name,url,remarks,**ch):
    p=by[id_]; p['name']=name; p['officialUrl']=url; p['sources']=[]; p['remarks']=remarks+' Checked '+V+'.'; p['verifiedOn']=V
    for k,v in ch.items():
        part,field=k.split('__'); p[part][field]=v
    return p
out=[]
out.append(keep('neet-ug','NEET UG','https://cdnbbsr.s3waas.gov.in/s37bc1ec1d9c3426357e69acd5bf320061/uploads/2025/02/2025020754.pdf',
  'From the NEET (UG) 2025 information bulletin: photo 10-200 KB, signature 10-50 KB, left thumb 10-200 KB, colour photo.'+NTA_NOTE,signature__kb=[10,50]))
out.append(keep('jee-main','JEE Main','https://cdnbbsr.s3waas.gov.in/s3f8e59f4b2fe7c5705bf878bbd494ccdf/uploads/2025/11/202511021649722475.pdf',
  'From the JEE (Main) 2026 information bulletin: photo 10-200 KB, signature 10-100 KB.'+NTA_NOTE,photo__kb=[10,200],signature__kb=[10,100]))
out.append(keep('cuet-ug','CUET (UG)','https://cdnbbsr.s3waas.gov.in/s3d1a21da7bca4abff8b0b61b87597de73/uploads/2026/01/202601031633478370.pdf',
  'From the CUET (UG) 2026 information bulletin: photo 10-200 KB, signature 10-50 KB.'+NTA_NOTE,photo__kb=[10,200],signature__kb=[10,50]))
out.append(keep('ugc-csir-net','UGC NET','https://ugcnet.nta.ac.in/images/information-bulletin-for-ugc-net-june-2025-16042025.pdf',
  'From the UGC NET June 2025 information bulletin: photo 10-200 KB, signature 4-30 KB.'+NTA_NOTE,photo__kb=[10,200],signature__kb=[4,30]))
out.append(keep('gate','GATE 2026','https://gate2026.iitg.ac.in/photograph-and-signature.html',
  'From the GATE 2026 (IIT Guwahati) photograph and signature page: photo 200x260 to 530x690 px, 5-600 KB; signature 250x80 to 580x180 px, 3-300 KB. A newer GATE cycle may change these.'))
out.append(keep('upsc-cse','UPSC online application','https://upsconline.nic.in/caf/assets/PDF/instruction-photo-signature-upload-upsc.pdf',
  'From the UPSC photo and signature upload instructions: photo 20-200 KB; signature (three signatures in one image) 20-100 KB, 350-500 px. Live photo capture may also be asked.'))
out.append(keep('ssc-cgl-chsl-mts','SSC CGL','https://ssc.gov.in/api/attachment/uploads/masterData/NoticeBoards/Notice_of_adv_cgl_2025.pdf',
  'From the SSC CGL 2025 notice: signature 10-20 KB, about 6.0 x 2.0 cm. The SSC portal takes the photo live; the notice gives no upload size for it, so the photo size here is our suggestion.'))
out.append(keep('wbjee','WBJEE','https://wbjeeb.in/wp-content/uploads/2023/12/Information-Bulletin-WBJEE-2024-Final211223-7-50PM.pdf',
  'From the WBJEE 2024 information bulletin: photo 10-200 KB, signature 4-30 KB, JPG. Dimensions are our suggestion; check the newest bulletin.'))
m=keep('mpsc','MPSC (Maharashtra)','https://mpsconline.gov.in/downloads/Instructions-for-Filling-the-Application-Form.pdf',
  'From the MPSC application instructions: photo 3.5 x 4.5 cm, max 50 KB; signature 3.5 x 1.5 cm, max 50 KB, JPG. The notice gives no minimum; 1 KB is ours.')
m['photo']={"px":None,"cm":[3.5,4.5],"dpi":200,"kb":[1,50],"format":"jpg","background":"white"}
m['signature']={"px":None,"cm":[3.5,1.5],"dpi":200,"kb":[1,50],"format":"jpg"}
out.append(m)
out.append(by['custom'])
d['presets']=out
used={p['group'] for p in out}
d['groups']=[g for g in d['groups'] if g['id'] in used|{'docs'}]
d['schema']=d.get('schema',1); d['compiled']=V
d['note']="Wiz Photo Fit exam presets. Not affiliated with any government or exam body. Every preset here was re-read on its verifiedOn date from the specific official notice in officialUrl (no third-party sources). Specs change every cycle; always check the current notice."
json.dump(d,open(P,'w',encoding='utf-8'),ensure_ascii=False,indent=1)
print(len(out),'presets;',sorted(used))
