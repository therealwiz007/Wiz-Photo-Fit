# One-off 1.4.0 (5) gov-source fix for the listing: disclaimer after the hook + "Official sources" section. Run from fastlane/metadata/android.
import os,sys
URLS="""UPSC https://upsc.gov.in
SSC https://ssc.gov.in
NTA (NEET, JEE, CUET) https://nta.ac.in
IBPS https://ibps.in
SBI https://sbi.co.in
RBI https://opportunities.rbi.org.in
RRB / Railways https://indianrailways.gov.in
CTET https://ctet.nic.in
Navodaya https://navodaya.gov.in
PAN (Protean) https://tinpan.proteantech.in"""
D={
'en-US':("Not affiliated with any government or exam body. Photo and signature sizes come from each exam's official notice (links in the app and below).","★ OFFICIAL SOURCES"),
'hi-IN':("किसी सरकारी संस्था या परीक्षा बोर्ड से जुड़ा नहीं है। फोटो और सिग्नेचर के साइज़ हर परीक्षा के आधिकारिक नोटिस से लिए गए हैं (लिंक ऐप में और नीचे)।","★ आधिकारिक स्रोत"),
'es-419':("No está afiliada a ningún organismo gubernamental ni de exámenes. Los tamaños de foto y firma provienen del aviso oficial de cada examen (enlaces en la app y abajo).","★ FUENTES OFICIALES"),
'pt-BR':("Não é afiliado a nenhum órgão do governo ou de exames. Os tamanhos de foto e assinatura vêm do edital oficial de cada exame (links no app e abaixo).","★ FONTES OFICIAIS"),
'id':("Tidak berafiliasi dengan lembaga pemerintah atau badan ujian mana pun. Ukuran foto dan tanda tangan berasal dari pengumuman resmi tiap ujian (tautan di aplikasi dan di bawah).","★ SUMBER RESMI"),
'ar':("غير تابع لأي جهة حكومية أو هيئة امتحانات. مقاسات الصورة والتوقيع مأخوذة من الإعلان الرسمي لكل امتحان (الروابط في التطبيق وأدناه).","★ المصادر الرسمية"),
'ru-RU':("Не связано с государственными органами и экзаменационными организациями. Размеры фото и подписи взяты из официального объявления каждого экзамена (ссылки в приложении и ниже).","★ ОФИЦИАЛЬНЫЕ ИСТОЧНИКИ"),
'tr-TR':("Hiçbir devlet kurumu veya sınav kuruluşuyla bağlantılı değildir. Fotoğraf ve imza boyutları her sınavın resmî duyurusundan alınır (bağlantılar uygulamada ve aşağıda).","★ RESMÎ KAYNAKLAR"),
'vi':("Không liên kết với bất kỳ cơ quan chính phủ hay đơn vị tổ chức kỳ thi nào. Kích thước ảnh và chữ ký lấy từ thông báo chính thức của từng kỳ thi (liên kết trong ứng dụng và bên dưới).","★ NGUỒN CHÍNH THỨC"),
'fr-FR':("Non affiliée à un organisme gouvernemental ou d'examen. Les tailles de photo et de signature viennent de l'avis officiel de chaque examen (liens dans l'appli et ci-dessous).","★ SOURCES OFFICIELLES"),
}
COPY={'en-IN':'en-US','en-GB':'en-US','en-AU':'en-US','en-CA':'en-US','es-ES':'es-419','es-US':'es-419','pt-PT':'pt-BR','fr-CA':'fr-FR'}
for l,(dis,hdr) in D.items():
    p=l+'/full_description.txt'; ps=open(p,encoding='utf8').read().rstrip('\n').split('\n\n')
    if any('OFFICIAL SOURCES' in x or hdr in x for x in ps): continue
    if l=='en-US':
        ps=[x.replace('Ready sizes for government jobs, bank exams','Ready sizes for job, bank exams') for x in ps]
    if l=='hi-IN':
        ps=[x.replace('सरकारी नौकरी, बैंक','नौकरी, बैंक') for x in ps]
    # FAQ -> header + first question only (free room)
    for i,x in enumerate(ps):
        if x.startswith('★') and i>=len(ps)-4 and i<len(ps)-2:
            lines=x.split('\n'); ps[i]='\n'.join(lines[:2]); faq=i
    ps.insert(faq,hdr+'\n'+URLS)
    ps.insert(1,dis)
    open(p,'w',encoding='utf8',newline='').write('\n\n'.join(ps)+'\n')
for c,s in COPY.items():
    open(c+'/full_description.txt','w',encoding='utf8',newline='').write(open(s+'/full_description.txt',encoding='utf8').read())
