import json, glob, sys
sys.path.insert(0, sys.argv[1])
from pfgram import grammar, dump_lesson
G = {
 'a1-dziekuje': 'ipf:podziękować:dziękuję,dziękujesz,dziękuje,dziękujemy,dziękujecie,dziękują:dziękował,dziękowała:dziękuj',
 'a1-prosze': 'ipf:poprosić:proszę,prosisz,prosi,prosimy,prosicie,proszą:prosił,prosiła:proś',
 'a1-przepraszam': 'ipf:przeprosić:przepraszam,przepraszasz,przeprasza,przepraszamy,przepraszacie,przepraszają:przepraszał,przepraszała:przepraszaj',
 'a1-imie': 'n:imiona', 'a1-sklep': 'mi:sklepy', 'a1-chleb': 'mi:chleby', 'a1-mleko': 'n:', 'a1-woda': 'f:wody',
 'a1-kupowac': 'ipf:kupić:kupuję,kupujesz,kupuje,kupujemy,kupujecie,kupują:kupował,kupowała:kupuj',
 'a1-pieniadze': 'pt:', 'a1-kawa': 'f:kawy', 'a1-herbata': 'f:herbaty',
 'a1-jesc': 'ipf:zjeść:jem,jesz,je,jemy,jecie,jedzą:jadł,jadła:jedz',
 'a1-pic': 'ipf:wypić:piję,pijesz,pije,pijemy,pijecie,piją:pił,piła:pij',
 'a1-rachunek': 'mi:rachunki', 'a1-stolik': 'mi:stoliki',
 'a2-bilet': 'mi:bilety', 'a2-przystanek': 'mi:przystanki', 'a2-autobus': 'mi:autobusy', 'a2-tramwaj': 'mi:tramwaje',
 'a2-pociag': 'mi:pociągi',
 'a2-wysiadac': 'ipf:wysiąść:wysiadam,wysiadasz,wysiada,wysiadamy,wysiadacie,wysiadają:wysiadał,wysiadała:wysiadaj',
 'a2-przesiadka': 'f:przesiadki',
 'a2-skrecic': 'pf:skręcać:skręcę,skręcisz,skręci,skręcimy,skręcicie,skręcą:skręcił,skręciła:skręć',
 'a2-ulica': 'f:ulice', 'a2-skrzyzowanie': 'n:skrzyżowania', 'a2-apteka': 'f:apteki', 'a2-lekarz': 'mp:lekarze',
 'a2-lek': 'mi:leki', 'a2-recepta': 'f:recepty', 'a2-bol': 'mi:bóle', 'a2-goraczka': 'f:gorączki',
 'a2-przeziebienie': 'n:przeziębienia',
 'b1-wynajmowac': 'ipf:wynająć:wynajmuję,wynajmujesz,wynajmuje,wynajmujemy,wynajmujecie,wynajmują:wynajmował,wynajmowała:wynajmuj',
 'b1-czynsz': 'mi:czynsze', 'b1-kaucja': 'f:kaucje', 'b1-umowa': 'f:umowy', 'b1-wlasciciel': 'mp:właściciele',
 'b1-wspollokator': 'mp:współlokatorzy', 'b1-oplaty': 'f:opłaty', 'b1-rozmowa-kwalifikacyjna': 'f:rozmowy kwalifikacyjne',
 'b1-doswiadczenie': 'n:doświadczenia', 'b1-wynagrodzenie': 'n:wynagrodzenia', 'b1-etat': 'mi:etaty', 'b1-urlop': 'mi:urlopy',
 'b1-zarabiac': 'ipf:zarobić:zarabiam,zarabiasz,zarabia,zarabiamy,zarabiacie,zarabiają:zarabiał,zarabiała:zarabiaj',
 'b1-zatrudnic': 'pf:zatrudniać:zatrudnię,zatrudnisz,zatrudni,zatrudnimy,zatrudnicie,zatrudnią:zatrudnił,zatrudniła:zatrudnij',
 'b1-obowiazki': 'mi:obowiązki', 'b1-wyklad': 'mi:wykłady', 'b1-egzamin': 'mi:egzaminy', 'b1-zaliczenie': 'n:zaliczenia',
 'b1-stypendium': 'n:stypendia', 'b1-dziekanat': 'mi:dziekanaty', 'b1-semestr': 'mi:semestry',
 'b1-zdac': 'pf:zdawać:zdam,zdasz,zda,zdamy,zdacie,zdadzą:zdał,zdała:zdaj',
 'b1-prowadzacy': 'mp:prowadzący',
 'b2-urzad': 'mi:urzędy', 'b2-wniosek': 'mi:wnioski', 'b2-zezwolenie': 'n:zezwolenia', 'b2-karta-pobytu': 'f:karty pobytu',
 'b2-zameldowanie': 'n:zameldowania', 'b2-zalacznik': 'mi:załączniki',
 'b2-zlozyc': 'pf:składać:złożę,złożysz,złoży,złożymy,złożycie,złożą:złożył,złożyła:złóż',
 'b2-obowiazywac': 'ipf::obowiązuję,obowiązujesz,obowiązuje,obowiązujemy,obowiązujecie,obowiązują:obowiązywał,obowiązywała:',
 'b2-wypowiedzenie': 'n:wypowiedzenia', 'b2-nadgodziny': 'f:nadgodziny', 'b2-podwyzka': 'f:podwyżki', 'b2-awans': 'mi:awanse',
 'b2-termin': 'mi:terminy',
 'b2-negocjowac': 'ipf:wynegocjować:negocjuję,negocjujesz,negocjuje,negocjujemy,negocjujecie,negocjują:negocjował,negocjowała:negocjuj',
 'b2-zobowiazanie': 'n:zobowiązania',
 'b2-zgadzac-sie': 'ipf:zgodzić się:zgadzam się,zgadzasz się,zgadza się,zgadzamy się,zgadzacie się,zgadzają się:zgadzał się,zgadzała się:zgadzaj się',
 'b2-watpic': 'ipf:zwątpić:wątpię,wątpisz,wątpi,wątpimy,wątpicie,wątpią:wątpił,wątpiła:wątp',
 'b2-przekonac': 'pf:przekonywać:przekonam,przekonasz,przekona,przekonamy,przekonacie,przekonają:przekonał,przekonała:przekonaj',
 'b2-nieporozumienie': 'n:nieporozumienia',
 'b2-przesadzac': 'ipf:przesadzić:przesadzam,przesadzasz,przesadza,przesadzamy,przesadzacie,przesadzają:przesadzał,przesadzała:przesadzaj',
 'b2-wrazenie': 'n:wrażenia',
}
used = set()
for f in sorted(glob.glob('*/*.json')):
    lesson = json.load(open(f, encoding='utf-8'))
    for item in lesson['items']:
        if item['code'] in G:
            item.update(grammar(item['partOfSpeech'], G[item['code']])); used.add(item['code'])
        elif item.get('partOfSpeech') in ('NOUN', 'VERB'):
            print('MISSING', item['code'])
    open(f, 'w', encoding='utf-8', newline='\n').write(dump_lesson(lesson))
print('updated', len(used), 'of', len(G))
