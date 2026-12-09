"""Builds lesson JSON files from compact source files and checks them.

Source format (one line each, fields separated by ' | '):
  L <seq> | <TOPIC> | <Turkish title> | <file slug>
  W <POS> | polish | turkish | english | example | example (tr) | grammar | usage note
  E | polish | turkish | english | example | example (tr) | usage note
grammar: see pfgram (nouns 'mi:sklepy', verbs 'ipf:pair:6 forms:past m,f:imperative'); '-' for none.
usage: python build.py <scratch dir> <lessons dir> <level> [--write]
"""
import json, glob, os, re, sys, unicodedata
sys.path.insert(0, sys.argv[1])
from pfgram import grammar, dump_lesson
from pron import pronounce

SCRATCH, LESSONS, LEVEL = sys.argv[1], sys.argv[2], sys.argv[3]
WRITE = '--write' in sys.argv
POS = {'NOUN', 'VERB', 'ADJECTIVE', 'ADVERB', 'PRONOUN', 'PREPOSITION', 'CONJUNCTION', 'NUMERAL', 'INTERJECTION', 'OTHER'}

def slug(text):
    t = text.lower().replace('ł', 'l')
    t = unicodedata.normalize('NFKD', t).encode('ascii', 'ignore').decode()
    return re.sub(r'[^a-z0-9]+', '-', t).strip('-')[:60].rstrip('-')

errors, warnings = [], []
lessons = []
for src in sorted(glob.glob(os.path.join(SCRATCH, 'src', LEVEL, '*.txt'))):
    lesson = None
    for n, raw in enumerate(open(src, encoding='utf-8'), 1):
        line = raw.strip()
        if not line or line.startswith('#'):
            continue
        where = f'{os.path.basename(src)}:{n}'
        head, _, rest = line.partition(' ')
        if rest.startswith('| '):
            rest = rest[2:]  # 'E | polish | ...' has no POS column
        f = [x.strip() for x in rest.split(' | ')]
        if head == 'L':
            seq, topic, title, fslug = f
            lesson = {'code': f'{LEVEL}-{int(seq):02d}-{fslug}', 'level': LEVEL.upper(), 'sequence': int(seq),
                      'topic': topic, 'title': title, 'items': []}
            lessons.append(lesson); continue
        try:
            if head == 'W':
                pos, polish, tr, en, ex, extr, gram = f[:7]
                note = f[7] if len(f) > 7 else ''
                if len(f) > 8: raise ValueError('too many fields')
                if pos not in POS: raise ValueError('bad POS ' + pos)
                item = {'type': 'WORD', 'partOfSpeech': pos}
                if gram != '-':
                    if pos not in ('NOUN', 'VERB'): raise ValueError('grammar on ' + pos)
                    item.update(grammar(pos, gram))
                elif pos in ('NOUN', 'VERB'):
                    raise ValueError('noun/verb without grammar')
            elif head == 'E':
                polish, tr, en, ex, extr = f[:5]
                note = f[5] if len(f) > 5 else ''
                if len(f) > 6: raise ValueError('too many fields')
                item = {'type': 'EXPRESSION'}
            else:
                raise ValueError('unknown line')
        except Exception as e:
            errors.append(f'{where}: {e}'); continue
        item.update({'code': f'{LEVEL}-{slug(polish)}', 'polish': polish, 'turkish': tr, 'english': en or None,
                     'example': ex, 'exampleTranslation': extr, 'usageNote': note or None})
        if LEVEL == 'a1':
            item['pronunciation'] = pronounce(polish)
        if any(str(v).startswith('|') or str(v).endswith('|') for v in item.values() if isinstance(v, str)):
            errors.append(f'{where}: stray separator')
        item['_where'] = where
        lesson['items'].append(item)

# ---- checks against everything already shipped (other files) ----
existing_polish, existing_codes = {}, {}
new_codes = {l['code'] for l in lessons}
for f in glob.glob(os.path.join(LESSONS, '*', '*.json')):
    d = json.load(open(f, encoding='utf-8'))
    if d['code'] in new_codes:
        continue  # a file this build owns
    for i in d['items']:
        existing_polish[i['polish'].lower()] = d['code']; existing_codes[i['code']] = d['code']
    if d['level'] == LEVEL.upper() and d['sequence'] in {l['sequence'] for l in lessons}:
        errors.append(f'sequence {d["sequence"]} already used by {d["code"]}')

seen_p, seen_c = {}, {}
def strip_word(s): return re.sub(r'[^a-ząćęłńóśźż ]', '', s.lower())
for l in lessons:
    w = sum(1 for i in l['items'] if i['type'] == 'WORD'); e = len(l['items']) - w
    if not 5 <= w <= 10 or not 3 <= e <= 5:
        errors.append(f'{l["code"]}: {w} words / {e} expressions (need 5-10 / 3-5)')
    for i in l['items']:
        at = i['_where']; p = i['polish'].lower()
        for other, src in ((existing_polish, 'shipped'), (seen_p, 'new')):
            if p in other: errors.append(f'{at}: "{i["polish"]}" duplicates {src} item in {other[p]}')
        if i['code'] in existing_codes or i['code'] in seen_c:
            errors.append(f'{at}: code {i["code"]} already used')
        seen_p[p] = l['code']; seen_c[i['code']] = l['code']
        for k, lim in (('polish', 200), ('turkish', 300), ('english', 300), ('example', 500), ('exampleTranslation', 500), ('usageNote', 1000)):
            if i.get(k) and len(i[k]) > lim: errors.append(f'{at}: {k} too long')
        if not i['example'] or not i['exampleTranslation'] or not i['turkish']:
            errors.append(f'{at}: missing turkish/example/translation')
        if i['example'] and i['example'][-1] not in '.?!…':
            warnings.append(f'{at}: example has no final punctuation')
        if i['example'] and i['example'][0].islower():
            warnings.append(f'{at}: example starts lowercase')
        # the example should show the word itself (any form): compare the first letters
        if i['type'] == 'WORD':
            forms = [i['polish']] + ([i.get('plural')] if i.get('plural') else [])
            c = i.get('conjugation')
            if c: forms += [c[k] for k in ('ja', 'ty', 'onOna', 'my', 'wy', 'oni', 'pastMasculine', 'pastFeminine', 'imperative') if c.get(k)]
            stems = {strip_word(x).split(' ')[0][:max(3, min(5, len(strip_word(x).split(' ')[0]) - 2))] for x in forms if x}
            exw = strip_word(i['example'])
            if not any(s and s in exw for s in stems):
                warnings.append(f'{at}: example may not contain "{i["polish"]}"')
        c = i.get('conjugation')
        if c and i['polish'].endswith(' się') and not all(c[k].endswith(' się') for k in ('ja', 'ty', 'onOna', 'my', 'wy', 'oni', 'pastMasculine', 'pastFeminine')):
            errors.append(f'{at}: reflexive verb forms lack "się"')
        if c and c['pastFeminine'] and not c['pastFeminine'].replace(' się', '').endswith('a'):
            errors.append(f'{at}: feminine past should end in -a')
        if c and not c['wy'].replace(' się', '').endswith('cie'):
            errors.append(f'{at}: "wy" form should end in -cie')
        if c and not c['my'].replace(' się', '').endswith('my'):
            errors.append(f'{at}: "my" form should end in -my')

for m in errors: print('ERROR', m)
for m in warnings: print('WARN ', m)
total = sum(len(l['items']) for l in lessons)
print(f'{len(lessons)} lessons, {total} items, {len(errors)} errors, {len(warnings)} warnings')
if WRITE and not errors:
    for l in lessons:
        for i in l['items']: i.pop('_where')
        path = os.path.join(LESSONS, LEVEL, l['code'] + '.json')
        open(path, 'w', encoding='utf-8', newline='\n').write(dump_lesson(l))
    print('written')
