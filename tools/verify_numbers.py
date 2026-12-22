#!/usr/bin/env python3
"""0.4.826: every number a reader sees is written the same way on every computer.

Without a Locale, String.format writes numbers in the digits and decimal marks of the computer's own region. On a computer set to
Egypt, Iran, Bangladesh or Nepal the pockets, scores and clocks of an English text came out in other digits, and the watched hall's
monitor, which draws its clock from ten pictures of digits, closed the game. This fails if any source outside gametest/ calls
String.format without Locale.ROOT first, or calls formatted, printf or new Formatter, which have no place for one or are easily
left without. The same goes for a change of letters: on a computer set to Turkish the small letter of an I has no dot, and a name
put together from it is found nowhere, so toLowerCase and toUpperCase say Locale.ROOT as well.
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src' / 'main' / 'java'
SKIP = 'io/github/knaitoe/theoldesthouse/gametest/'
QUIET = re.compile(r'"""(?:\\.|[^\\])*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])+\'|//[^\n]*|/\*.*?\*/', re.S)
CALLS = (
    (re.compile(r'\bString\s*\.\s*format\s*\((?!\s*(?:java\s*\.\s*util\s*\.\s*)?Locale\s*\.\s*ROOT\s*,)'), 'String.format without Locale.ROOT'),
    (re.compile(r'\.\s*formatted\s*\('), 'formatted takes no Locale; use String.format(Locale.ROOT, ...)'),
    (re.compile(r'\.\s*printf\s*\((?!\s*(?:java\s*\.\s*util\s*\.\s*)?Locale\s*\.\s*ROOT\s*,)'), 'printf without Locale.ROOT'),
    (re.compile(r'\bnew\s+(?:java\s*\.\s*util\s*\.\s*)?Formatter\s*\('), 'a Formatter of its own; use String.format(Locale.ROOT, ...)'),
    (re.compile(r'\.\s*to(?:Lower|Upper)Case\s*\(\s*\)|::\s*to(?:Lower|Upper)Case\b'), 'toLowerCase or toUpperCase without Locale.ROOT'),
)


def problems(text):
    """The line and the fault of every call in a source that would write its numbers or letters the computer's own way."""
    # Words and remarks are blanked, their lines kept, so that only the code is read.
    code = QUIET.sub(lambda m: re.sub(r'[^\n]', ' ', m.group()), text)
    found = [(code.count('\n', 0, m.start()) + 1, why) for call, why in CALLS for m in call.finditer(code)]
    return sorted(found)


def main():
    # The check itself, on lines that must be refused and lines that must not.
    bad = ('String.format("%d",n)', 'String\n .format( "%02d",n)', 'String.format(TEXT[i],n)', '"%d a".formatted(n)', '"""\n%d\n""".formatted(n)',
           'out.printf("%d",n)', 'new java.util.Formatter()', 'String.format(Locale.getDefault(),"%d",n)', 'place.name().toLowerCase()',
           'names.map(String::toUpperCase)')
    good = ('String.format(Locale.ROOT,"%d",n)', 'String.format(java.util.Locale.ROOT, TEXT, n)', '// String.format("%d")', '/* a.formatted( */', 's="String.format(";',
            'place.name().toLowerCase(Locale.ROOT)', 'Character.toUpperCase(c)')
    for line in bad:
        if not problems(line):
            sys.exit(f'this check lets through: {line!r}')
    for line in good:
        if problems(line):
            sys.exit(f'this check refuses: {line!r}')
    found = []
    for path in sorted(ROOT.rglob('*.java')):
        rel = path.relative_to(ROOT).as_posix()
        if not rel.startswith(SKIP):
            found += [f'{rel}:{n}: {why}' for n, why in problems(path.read_text(encoding='utf-8'))]
    if found:
        print('\n'.join(found))
        sys.exit(f'{len(found)} numbers or texts would be written in the digits or letters of the computer\'s own region')
    print('numbers: every text is written with Locale.ROOT, the same digits and letters on every computer')


if __name__ == '__main__':
    main()
