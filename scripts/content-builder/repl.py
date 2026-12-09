"""Replace source lines: repl.py FILE <<< 'prefix\tnew line' pairs, one per line."""
import sys
p = sys.argv[1]
lines = open(p, encoding='utf-8').read().split('\n')
for pair in sys.stdin.read().strip('\n').split('\n'):
    pre, new = pair.split('\t', 1)
    hits = [i for i, l in enumerate(lines) if l.startswith(pre)]
    if len(hits) != 1:
        sys.exit(f'{len(hits)} matches for {pre!r}')
    lines[hits[0]] = new
open(p, 'w', encoding='utf-8', newline='\n').write('\n'.join(lines))
