"""Compact grammar notation -> lesson JSON fields.

Noun:  "mi:sklepy"  gender code + ':' + nominative plural (may be empty: "n:" for mass nouns)
       gender codes: mp (masc. personal), ma (masc. animate), mi (masc. inanimate), f, n, pt (plural only)
Verb:  "ipf:zrobić:robię,robisz,robi,robimy,robicie,robią:robił,robiła:rób"
       aspect (ipf|pf|bi) : pair (may be empty) : six non-past forms : past m,f : imperative (may be empty)
"""
import json

GENDERS = {'mp': 'MASCULINE_PERSONAL', 'ma': 'MASCULINE_ANIMATE', 'mi': 'MASCULINE_INANIMATE',
           'f': 'FEMININE', 'n': 'NEUTER', 'pt': 'PLURAL_ONLY'}
ASPECTS = {'ipf': 'IMPERFECTIVE', 'pf': 'PERFECTIVE', 'bi': 'BIASPECTUAL'}
FIELD_ORDER = ['code', 'type', 'partOfSpeech', 'polish', 'turkish', 'english', 'pronunciation',
               'example', 'exampleTranslation', 'usageNote', 'gender', 'plural', 'aspect', 'aspectPair', 'conjugation']


def noun(spec):
    g, _, plural = spec.partition(':')
    out = {'gender': GENDERS[g]}
    if plural.strip():
        out['plural'] = plural.strip()
    return out


def verb(spec):
    parts = spec.split(':')
    if len(parts) != 5:
        raise ValueError('verb spec needs 5 parts: ' + spec)
    aspect, pair, present, past, imp = parts
    forms = [x.strip() for x in present.split(',')]
    pm, pf = [x.strip() for x in past.split(',')]
    if len(forms) != 6:
        raise ValueError('six forms needed: ' + spec)
    out = {'aspect': ASPECTS[aspect]}
    if pair.strip():
        out['aspectPair'] = pair.strip()
    out['conjugation'] = {
        'tense': 'FUTURE' if aspect == 'pf' else 'PRESENT',
        'ja': forms[0], 'ty': forms[1], 'onOna': forms[2], 'my': forms[3], 'wy': forms[4], 'oni': forms[5],
        'pastMasculine': pm, 'pastFeminine': pf, 'imperative': imp.strip() or None}
    if out['conjugation']['imperative'] is None:
        del out['conjugation']['imperative']
    return out


def grammar(pos, spec):
    if not spec:
        return {}
    return noun(spec) if pos == 'NOUN' else verb(spec)


def ordered(item):
    return {k: item[k] for k in FIELD_ORDER if k in item and item[k] not in (None, '')}


def dump_lesson(lesson):
    """Same layout as the hand-written files: header fields, then one item per line."""
    head = {k: lesson[k] for k in ('code', 'level', 'sequence', 'topic', 'title')}
    lines = ['{']
    for k, v in head.items():
        lines.append(f'  {json.dumps(k)}: {json.dumps(v, ensure_ascii=False)},')
    lines.append('  "items": [')
    items = [ordered(i) for i in lesson['items']]
    for n, item in enumerate(items):
        comma = ',' if n < len(items) - 1 else ''
        lines.append('    ' + json.dumps(item, ensure_ascii=False, separators=(', ', ': ')) + comma)
    lines.append('  ]')
    lines.append('}')
    return '\n'.join(lines) + '\n'
