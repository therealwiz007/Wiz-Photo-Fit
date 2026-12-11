# Step 3 of the gov-source fix: passport/ID official sources, PAN -> incometax.gov.in, Australia + Wiz DNS Changer out, 35 -> 36, disclaimer covers passport offices/embassies.
import re
DIS={
'en-US':"Not affiliated with any government, passport office, embassy or exam body. Photo and signature sizes come from each exam's or passport office's official notice (links in the app and below).",
'hi-IN':"किसी सरकारी संस्था, पासपोर्ट कार्यालय, दूतावास या परीक्षा बोर्ड से जुड़ा नहीं है। फोटो और सिग्नेचर के साइज़ हर परीक्षा या पासपोर्ट कार्यालय के आधिकारिक नोटिस से लिए गए हैं (लिंक ऐप में और नीचे)।",
'es-419':"No está afiliada a ningún organismo gubernamental, oficina de pasaportes, embajada ni entidad de exámenes. Los tamaños de foto y firma provienen del aviso oficial de cada examen u oficina de pasaportes (enlaces en la app y abajo).",
'pt-BR':"Não é afiliado a nenhum órgão do governo, serviço de passaportes, embaixada ou entidade de exames. Os tamanhos de foto e assinatura vêm do aviso oficial de cada exame ou serviço de passaportes (links no app e abaixo).",
'id':"Tidak berafiliasi dengan lembaga pemerintah, kantor paspor, kedutaan, atau badan ujian mana pun. Ukuran foto dan tanda tangan berasal dari pengumuman resmi tiap ujian atau kantor paspor (tautan di aplikasi dan di bawah).",
'ar':"غير تابع لأي جهة حكومية أو مكتب جوازات أو سفارة أو هيئة امتحانات. مقاسات الصورة والتوقيع مأخوذة من الإعلان الرسمي لكل امتحان أو مكتب جوازات (الروابط في التطبيق وأدناه).",
'ru-RU':"Не связано с государственными органами, паспортными службами, посольствами и экзаменационными организациями. Размеры фото и подписи взяты из официальных объявлений экзаменов и паспортных служб (ссылки в приложении и ниже).",
'tr-TR':"Hiçbir devlet kurumu, pasaport dairesi, büyükelçilik veya sınav kuruluşuyla bağlantılı değildir. Fotoğraf ve imza boyutları her sınavın veya pasaport dairesinin resmî duyurusundan alınır (bağlantılar uygulamada ve aşağıda).",
'vi':"Không liên kết với bất kỳ cơ quan chính phủ, cơ quan hộ chiếu, đại sứ quán hay đơn vị tổ chức kỳ thi nào. Kích thước ảnh và chữ ký lấy từ thông báo chính thức của từng kỳ thi hoặc cơ quan hộ chiếu (liên kết trong ứng dụng và bên dưới).",
'fr-FR':"Non affiliée à un organisme gouvernemental, un bureau des passeports, une ambassade ou un organisme d'examen. Les tailles de photo et de signature viennent de l'avis officiel de chaque examen ou service des passeports (liens dans l'appli et ci-dessous).",
}
ID=[("India passport","https://www.passportindia.gov.in"),("OCI","https://ociservices.gov.in"),("USA passport","https://www.usa.gov/passport"),
("UK passport","https://www.gov.uk/photos-for-passports"),("Canada passport","https://www.canada.ca/en/immigration-refugees-citizenship/services/canadian-passports/photos.html"),
("Schengen visa","https://home-affairs.ec.europa.eu/policies/schengen_en"),("UAE visa","https://icp.gov.ae"),("China visa","https://cs.mfa.gov.cn")]
AUS=[r', Australia(?=,)',r', Austrália(?=,)',r', Australie(?=,)',r', Avustralya(?=,)',r', Австралия(?=,)',r', Úc(?=,)',r', ऑस्ट्रेलिया(?=,)',r' وأستراليا']
for loc,dis in DIS.items():
    p=loc+'/full_description.txt'; s=open(p,encoding='utf8').read().rstrip('\n')
    ps=s.split('\n\n'); ps[1]=dis; s='\n\n'.join(ps)
    for a in AUS: s=re.sub(a,'',s)
    s=s.replace(', Wiz DNS Changer','')
    s=re.sub(r'\b35 (EXAM|tamaños|tailles|ukuran|tamanhos|размеров|ölçü|kích)',r'36 \1',s).replace('(35 परीक्षा','(36 परीक्षा').replace('• 35 مقاسا','• 36 مقاسا')
    if loc in('en-US','hi-IN'):
        s=s.replace('PAN card (NSDL / Protean): https://tinpan.proteantech.in','PAN card (NSDL): https://www.incometax.gov.in')
        s=s.replace('PAN card (UTIITSL): https://www.pan.utiitsl.com','PAN card (UTIITSL): https://www.pan.utiitsl.com\n'+'\n'.join(f'{n}: {u}' for n,u in ID))
    else:
        s=re.sub(r'PAN \(Protean\) https://tinpan.proteantech.in','PAN https://www.incometax.gov.in\n'+'\n'.join(f'{n} {u}' for n,u in ID),s)
    open(p,'w',encoding='utf8',newline='').write(s+'\n')
for c,b in {'en-IN':'en-US','en-GB':'en-US','en-AU':'en-US','en-CA':'en-US','es-ES':'es-419','es-US':'es-419','pt-PT':'pt-BR','fr-CA':'fr-FR'}.items():
    open(c+'/full_description.txt','w',encoding='utf8',newline='').write(open(b+'/full_description.txt',encoding='utf8').read())
