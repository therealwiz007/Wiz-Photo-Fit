# Step 2 of the 1.4.0 (5) gov-source fix: en + hi list EVERY named exam/body with its own official URL (exam-name list merged into "Official sources").
L=[("UPSC CSE / NDA / CDS / CAPF","https://upsc.gov.in"),("SSC CGL / CHSL / MTS / GD","https://ssc.gov.in"),
("NTA: NEET UG, JEE Main, CUET UG / PG, UGC NET, CSIR NET, ICAR AIEEA PG, AISSEE","https://nta.ac.in"),
("NEET PG / MDS","https://nbe.edu.in"),("RRB NTPC / Group D / ALP / JE","https://indianrailways.gov.in"),
("IBPS PO / Clerk / SO / RRB","https://ibps.in"),("SBI PO / Clerk","https://sbi.co.in"),("RBI Grade B / Assistant","https://opportunities.rbi.org.in"),
("JEE Advanced","https://jeeadv.ac.in"),("BITSAT","https://www.bitsadmission.com"),("MHT CET","https://cetcell.mahacet.org"),
("WBJEE","https://wbjeeb.nic.in"),("COMEDK UGET","https://www.comedk.org"),("GATE","https://gate2026.iitg.ac.in"),("CAT","https://iimcat.ac.in"),
("XAT","https://xatonline.in"),("CLAT","https://consortiumofnlus.ac.in"),("NIFT","https://www.nift.ac.in"),("NATA","https://www.nata.in"),
("CTET","https://ctet.nic.in"),("BPSC","https://bpsc.bihar.gov.in"),("MPSC","https://mpsc.gov.in"),("UP Police","https://uppbpb.gov.in"),
("Agniveer","https://joinindianarmy.nic.in"),("Navodaya JNVST","https://navodaya.gov.in"),("PAN card (NSDL / Protean)","https://tinpan.proteantech.in"),
("PAN card (UTIITSL)","https://www.pan.utiitsl.com")]
import json
json.dump(L,open('../../../tools/official_urls.json','w'),ensure_ascii=False,indent=0)
def block(h): return h+'\n'+'\n'.join(f"{n}: {u}" for n,u in L)
for loc,h in (('en-US','★ OFFICIAL SOURCES (EXAMS SUPPORTED)'),('hi-IN','★ आधिकारिक स्रोत (सपोर्टेड परीक्षाएं)')):
    p=loc+'/full_description.txt'; ps=open(p,encoding='utf8').read().rstrip('\n').split('\n\n')
    out=[]
    for x in ps:
        if x.startswith('★ EXAMS SUPPORTED') or x.startswith('★ सपोर्टेड परीक्षाएं'): continue
        if x.startswith('★ OFFICIAL SOURCES') or x.startswith('★ आधिकारिक स्रोत'): x=block(h)
        out.append(x)
    open(p,'w',encoding='utf8',newline='').write('\n\n'.join(out)+'\n')
