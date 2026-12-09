"""Turkish-reader pronunciation hints for Polish, in the style of the hand-written A1 hints
(çeşç, dobje, hlep, pşepraşam, gwodnı): Polish spelling is regular, so rules are enough."""
import re
V = 'aeiouyąęó'
VOICELESS = set('ptkfsşçh') | {'ts'}
DEVOICE = {'b': 'p', 'd': 't', 'g': 'k', 'v': 'f', 'z': 's', 'j': 'ş', 'dz': 'ts', 'c': 'ç', 'ž': 'ş'}

def tokens(word):
    w = word.lower(); out = []; i = 0
    def nxt(k): return w[i + k] if i + k < len(w) else ''
    while i < len(w):
        ch = w[i]; rest = w[i:]
        soft_v = lambda n: nxt(n) != '' and nxt(n) in V
        if rest.startswith('szcz'): out += ['ş', 'ç']; i += 4; continue
        if rest.startswith('dzi') : out.append('c'); i += 3 if soft_v(3) else 2; continue
        if rest.startswith('dż') or rest.startswith('dź'): out.append('c'); i += 2; continue
        if rest.startswith('dz'): out.append('dz'); i += 2; continue
        if rest.startswith('cz'): out.append('ç'); i += 2; continue
        if rest.startswith('sz'): out.append('ş'); i += 2; continue
        if rest.startswith('ch'): out.append('h'); i += 2; continue
        if rest.startswith('rz'):
            out.append('ş' if out and out[-1] in ('p', 't', 'k', 'h') else 'j'); i += 2; continue
        if ch in 'scz' and nxt(1) == 'i':
            out.append({'s': 'ş', 'c': 'ç', 'z': 'j'}[ch])
            if soft_v(2): i += 2          # sie -> şe: the i only softens
            else: out.append('i'); i += 2  # si  -> şi: the i is the vowel
            continue
        if ch == 'n' and nxt(1) == 'i' and soft_v(2): out += ['n', 'y']; i += 2; continue
        if ch in 'pbmwfkgl' and nxt(1) == 'i' and soft_v(2):
            out += [{'w': 'v'}.get(ch, ch), 'y']; i += 2; continue
        if ch == 'ą':
            out += ['o', 'm' if nxt(1) in ('p', 'b') else 'n']; i += 1; continue
        if ch == 'ę':
            if nxt(1) == '' or nxt(1) in 'lł': out.append('e')
            else: out += ['e', 'm' if nxt(1) in ('p', 'b') else 'n']
            i += 1; continue
        m = {'ś': 'ş', 'ć': 'ç', 'ź': 'j', 'ż': 'j', 'ń': 'n', 'ł': 'w', 'w': 'v', 'y': 'ı', 'j': 'y',
             'c': 'ts', 'ó': 'u'}
        out.append(m.get(ch, ch)); i += 1
    return out

def assimilate(t):
    # voiced obstruent before a voiceless one, or at the end of a word, loses its voice;
    # w after a voiceless consonant becomes f (twój → tfuy, kwiat → kfyat)
    for k in range(len(t) - 1, -1, -1):
        after = t[k + 1] if k + 1 < len(t) else None
        before = t[k - 1] if k > 0 else None
        if t[k] in ('b', 'd', 'g', 'v', 'z', 'dz', 'j') and (after is None or after in VOICELESS):
            t[k] = DEVOICE[t[k]]
        elif t[k] == 'v' and before in VOICELESS:
            t[k] = 'f'
    return t

def word(w):
    if not re.search(r'[a-ząćęłńóśźż]', w.lower()): return w.lower()
    return ''.join(assimilate(tokens(w)))

def pronounce(text):
    parts = re.findall(r"[A-Za-zĄĆĘŁŃÓŚŹŻąćęłńóśźż]+|[^A-Za-zĄĆĘŁŃÓŚŹŻąćęłńóśźż]+", text)
    out = ''.join(word(p) if p[0].isalpha() else p for p in parts)
    out = re.sub(r'[.!?…]+$', '', out.strip())
    return out.replace('–', '-').strip()
