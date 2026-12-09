"""Add example/exampleTranslation to the original expressions that shipped without one."""
import glob, json, re, sys
EX = {
"Dzień dobry.": ("Dzień dobry, czy jest pan Nowak?", "İyi günler, Nowak Bey burada mı?"),
"Jak masz na imię?": ("Cześć, jestem Ola. A ty, jak masz na imię?", "Merhaba, ben Ola. Peki senin adın ne?"),
"Mam na imię Anna.": ("Dzień dobry, mam na imię Anna i jestem z Krakowa.", "İyi günler, adım Anna ve Krakowluyum."),
"Miło mi cię poznać.": ("To jest mój brat Tomek. – Miło mi cię poznać!", "Bu kardeşim Tomek. – Tanıştığıma memnun oldum!"),
"Ile to kosztuje?": ("Przepraszam, ile to kosztuje? – Dwadzieścia złotych.", "Affedersiniz, bu ne kadar? – Yirmi zloti."),
"Poproszę to.": ("Ten chleb wygląda świetnie. Poproszę to.", "Bu ekmek harika görünüyor. Bunu alayım lütfen."),
"Czy mogę zapłacić kartą?": ("Czy mogę zapłacić kartą? – Tak, oczywiście.", "Kartla ödeyebilir miyim? – Evet, tabii ki."),
"Gdzie jest kasa?": ("Przepraszam, gdzie jest kasa? – Tam, przy wyjściu.", "Affedersiniz, kasa nerede? – Orada, çıkışın yanında."),
"Poproszę menu.": ("Dzień dobry, poproszę menu.", "İyi günler, menüyü alabilir miyim?"),
"Poproszę rachunek.": ("Wszystko było pyszne. Poproszę rachunek.", "Her şey çok lezzetliydi. Hesabı alabilir miyim?"),
"Smacznego!": ("Proszę, oto pana zupa. Smacznego!", "Buyurun, çorbanız. Afiyet olsun!"),
"Na miejscu czy na wynos?": ("Jedna kawa. – Na miejscu czy na wynos?", "Bir kahve. – Burada mı, paket mi?"),
"O której odjeżdża autobus?": ("O której odjeżdża autobus do Zakopanego?", "Zakopane otobüsü saat kaçta kalkıyor?"),
"Czy ten tramwaj jedzie do centrum?": ("Przepraszam, czy ten tramwaj jedzie do centrum? – Tak, proszę wsiadać.", "Affedersiniz, bu tramvay merkeze gidiyor mu? – Evet, binin lütfen."),
"Poproszę bilet normalny.": ("Poproszę bilet normalny do Gdańska.", "Gdańsk'a tam bilet lütfen."),
"Gdzie mogę skasować bilet?": ("Jestem tu pierwszy raz. Gdzie mogę skasować bilet?", "Buraya ilk kez geliyorum. Bileti nerede onaylatabilirim?"),
"Przepraszam, jak dojść do dworca?": ("Przepraszam, jak dojść do dworca? – Prosto, a potem w lewo.", "Affedersiniz, gara nasıl gidilir? – Düz gidin, sonra sola dönün."),
"Czy to daleko stąd?": ("Szukam muzeum. Czy to daleko stąd?", "Müzeyi arıyorum. Buradan uzak mı?"),
"Zgubiłem się.": ("Przepraszam, zgubiłem się. Gdzie jest rynek?", "Affedersiniz, kayboldum. Çarşı meydanı nerede?"),
"Proszę mi pokazać na mapie.": ("Nie rozumiem. Proszę mi pokazać na mapie.", "Anlamıyorum. Lütfen bana haritada gösterin."),
"Boli mnie głowa.": ("Nie pójdę do kina, boli mnie głowa.", "Sinemaya gitmeyeceğim, başım ağrıyor."),
"Źle się czuję.": ("Panie doktorze, od rana źle się czuję.", "Doktor Bey, sabahtan beri kendimi kötü hissediyorum."),
"Czy ma pan coś na kaszel?": ("Dzień dobry, czy ma pan coś na kaszel dla dziecka?", "İyi günler, çocuk için öksürüğe karşı bir şeyiniz var mı?"),
"Chciałbym umówić się na wizytę.": ("Dzień dobry, chciałbym umówić się na wizytę u lekarza rodzinnego.", "İyi günler, aile hekiminden randevu almak istiyorum."),
"Szukam mieszkania do wynajęcia.": ("Szukam mieszkania do wynajęcia blisko uczelni.", "Üniversiteye yakın kiralık bir daire arıyorum."),
"Czy media są wliczone w cenę?": ("Czynsz to dwa tysiące. Czy media są wliczone w cenę?", "Kira iki bin. Faturalar fiyata dahil mi?"),
"Kiedy mogę obejrzeć mieszkanie?": ("Dzwonię w sprawie ogłoszenia. Kiedy mogę obejrzeć mieszkanie?", "İlan için arıyorum. Daireyi ne zaman görebilirim?"),
"Na jak długo jest umowa?": ("Na jak długo jest umowa? – Na rok, z możliwością przedłużenia.", "Sözleşme ne kadar süreli? – Bir yıllık, uzatma imkânıyla."),
"Szukam pracy na pół etatu.": ("Studiuję, więc szukam pracy na pół etatu.", "Öğrenciyim, bu yüzden yarı zamanlı iş arıyorum."),
"Mam doświadczenie w obsłudze klienta.": ("Pracowałem w hotelu, więc mam doświadczenie w obsłudze klienta.", "Otelde çalıştım, bu yüzden müşteri hizmetlerinde deneyimim var."),
"Jakie są godziny pracy?": ("Jakie są godziny pracy? – Od dziewiątej do siedemnastej.", "Çalışma saatleri nedir? – Dokuzdan on yediye kadar."),
"Kiedy mogę zacząć?": ("Bardzo się cieszę z oferty. Kiedy mogę zacząć?", "Teklife çok sevindim. Ne zaman başlayabilirim?"),
"O której zaczynają się zajęcia?": ("O której zaczynają się zajęcia w poniedziałek?", "Pazartesi dersler saat kaçta başlıyor?"),
"Czy mogę prosić o przedłużenie terminu?": ("Byłem chory. Czy mogę prosić o przedłużenie terminu?", "Hastaydım. Teslim süresinin uzatılmasını rica edebilir miyim?"),
"Nie zdążyłem oddać pracy na czas.": ("Przepraszam, nie zdążyłem oddać pracy na czas.", "Özür dilerim, ödevi zamanında teslim edemedim."),
"Gdzie mogę odebrać legitymację studencką?": ("Jestem na pierwszym roku. Gdzie mogę odebrać legitymację studencką?", "Birinci sınıftayım. Öğrenci kimliğimi nereden alabilirim?"),
"Chciałbym złożyć wniosek o kartę pobytu.": ("Dzień dobry, chciałbym złożyć wniosek o kartę pobytu czasowego.", "İyi günler, geçici oturma izni başvurusu yapmak istiyorum."),
"Jakie dokumenty są wymagane?": ("Chcę zarejestrować firmę. Jakie dokumenty są wymagane?", "Şirket kaydettirmek istiyorum. Hangi belgeler gerekli?"),
"Ile trwa rozpatrzenie wniosku?": ("Ile trwa rozpatrzenie wniosku? – Zwykle około dwóch miesięcy.", "Başvurunun değerlendirilmesi ne kadar sürüyor? – Genellikle iki ay kadar."),
"Czy mogę to załatwić przez internet?": ("Nie mam czasu przyjść do urzędu. Czy mogę to załatwić przez internet?", "Daireye gelmeye vaktim yok. Bunu internetten halledebilir miyim?"),
"Chciałbym porozmawiać o podwyżce.": ("Panie dyrektorze, chciałbym porozmawiać o podwyżce.", "Müdür Bey, zam hakkında konuşmak istiyorum."),
"Nie wyrobię się w terminie.": ("Mam za dużo zadań, nie wyrobię się w terminie.", "Çok fazla işim var, süreye yetiştiremeyeceğim."),
"Czy możemy przełożyć spotkanie?": ("Coś mi wypadło. Czy możemy przełożyć spotkanie na czwartek?", "Bir işim çıktı. Toplantıyı perşembeye erteleyebilir miyiz?"),
"Biorę to na siebie.": ("Spokojnie, biorę to na siebie i porozmawiam z klientem.", "Merak etme, bunu üstleniyorum ve müşteriyle konuşacağım."),
"Szczerze mówiąc, nie jestem pewien.": ("Czy to dobry pomysł? – Szczerze mówiąc, nie jestem pewien.", "Bu iyi bir fikir mi? – Açıkçası emin değilim."),
"Co masz na myśli?": ("Mówisz, że to ryzykowne. Co masz na myśli?", "Bunun riskli olduğunu söylüyorsun. Ne demek istiyorsun?"),
"To zależy od sytuacji.": ("Czy warto negocjować pensję? – To zależy od sytuacji.", "Maaş pazarlığı yapmaya değer mi? – Duruma bağlı."),
"Nie ma sprawy.": ("Dzięki, że mnie podwiozłeś. – Nie ma sprawy!", "Beni bıraktığın için sağ ol. – Lafı bile olmaz!"),
}
done = 0
for f in sorted(glob.glob('*/*.json')):
    lines = open(f, encoding='utf-8').read().split('\n')
    changed = False
    for i, l in enumerate(lines):
        s = l.strip()
        if not s.startswith('{"code"'): continue
        item = json.loads(s.rstrip(','))
        if item.get('example') or item['polish'] not in EX: continue
        ex, tr = EX[item['polish']]
        new = {}
        for k, v in item.items():
            new[k] = v
            if k == 'english':
                new['example'] = ex; new['exampleTranslation'] = tr
        lines[i] = l[:len(l) - len(l.lstrip())] + json.dumps(new, ensure_ascii=False) + (',' if s.endswith(',') else '')
        changed = True; done += 1
    if changed:
        open(f, 'w', encoding='utf-8', newline='\n').write('\n'.join(lines))
print('updated', done, 'of', len(EX))
