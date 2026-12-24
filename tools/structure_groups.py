"""The complete native suite, in five parts that run at the same time.

The complete suite runs every namespace in build.gradle's default list. Until run 1576 (13 November 2026) it ran in one game test server;
run 1575 took 97m48s for it and run 1576 was stopped by the job's limit. It then ran in two halves, and by run 2309 (21 December) the main
half alone took 66 minutes. The parts, each with its minutes in run 2309:

  drawn  the cases that write what the build job's client draws, in the build job (20);
  books  the literary cases, the ordinary halls', The List's and Borrasca's, in the structure job (36 since 0.4.826);
  rest   the long vignettes in REST, in the structure job (43 since 0.4.826);
  main   every other namespace in the default list, in the structure job (25);
  sweep  the multiplayer sweep and the checks of every place in SWEEP (0.4.740), in the structure job (22 since 0.4.826).

A namespace added to the default list is run in main without a second list to keep here. A case's namespace is the one NeoForge filters it
by: its @GameTest templateNamespace when it has one, otherwise its class's @GameTestHolder.

Usage:
  python3 tools/structure_groups.py namespaces PART      the part's namespaces, comma-separated, for -PgameTestNamespaces
  python3 tools/structure_groups.py declared PART        how many cases the part declares
  python3 tools/structure_groups.py count NAME,NAME      how many cases the_oldest_house_NAME declares, for a job that runs those alone
  python3 tools/structure_groups.py --check              every namespace named here is in the default list and in one part, every declared
                                                         case is in a namespace the default list runs, the parts add up to every case, and
                                                         the workflow runs every part; every job that runs some namespaces alone
                                                         counts its cases with this script, for the namespaces it runs; and while the
                                                         repository is private a push runs the gate alone, and the others, run by hand,
                                                         keep no file past a day
"""
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
MOD = 'the_oldest_house'
SOURCES = 'src/main/java'
# What the build job's client draws is written by cases: the architecture exports (ArchitectureTests, StaircaseLeakTests in multiplayer,
# PlaytestScenery130Tests and VignetteInteriorTests in interior_review, and one of LiteraryTests' own, given the architecture namespace,
# for the two homes copied for a reader alone) and the serial pages (WritingTests). They run in that job, before the client. With them the
# base namespace, the shortest cases there are, and the two October 12 groups that ran there on their own.
DRAWN = ['', 'architecture', 'multiplayer', 'interior_review', 'writing', 'playtest488', 'nightclub', 'house_read']
# 0.4.826: borrasca, a quarter of an hour of cases, moved here from the longest part: run 2322 took 57 of its 70 minutes there.
BOOKS = ['literary', 'exploration', 'the_list', 'borrasca']
# 0.4.564: together, the two-reader cast checks (each builds a copy for a private story's second reader). 0.4.770: until_evening, whose
# rides run minutes each. All of them but together have a focused job of their own besides.
REST = ['bike_night', 'together', 'until_evening']
# 0.4.740: the multiplayer sweep (GroupSweepTests), every story with as many readers as its door is written for and one more. 0.4.826:
# with it, the checks that walk every place there is: each built and looked over (BuiltPlacesTests), and each one's ground still on its
# way (GroundAskedForTests).
SWEEP = ['group', 'places']
NAMED = {'drawn': DRAWN, 'books': BOOKS, 'rest': REST, 'sweep': SWEEP}
GROUPS = (*NAMED, 'main')


def default_namespaces():
    """The namespaces runGameTestServer runs when none are given (build.gradle's gameTestServer run)."""
    line = next(l for l in (ROOT / 'build.gradle').read_text().splitlines()
                if "gradleProperty('gameTestNamespaces').getOrElse(" in l)
    expression = line.split('getOrElse(', 1)[1].replace('project.mod_id', "'" + MOD + "'")
    names = [n for n in ''.join(re.findall(r"'([^']*)'", expression)).split(',') if n]
    if len(names) != len(set(names)):
        raise SystemExit(f'a namespace is listed twice in build.gradle: {names}')
    return names


def namespace(expression):
    expression = re.sub(r'\s+', '', expression)
    if expression == 'TheOldestHouse.MOD_ID':
        return MOD
    match = re.fullmatch(r'TheOldestHouse\.MOD_ID\+"([^"]+)"', expression) or re.fullmatch(r'"([^"]+)"', expression)
    if not match:
        raise SystemExit(f'a namespace this script cannot read: {expression}')
    text = match.group(1)
    return text if text.startswith(MOD) else MOD + text


def sources():
    """The committed Java sources (local probes that are never committed are not cases CI runs)."""
    try:
        listed = subprocess.check_output(['git', 'ls-files', SOURCES], cwd=ROOT, text=True).split()
        return [ROOT / name for name in listed if name.endswith('.java')]
    except (OSError, subprocess.CalledProcessError):
        return sorted((ROOT / SOURCES).rglob('*.java'))


def cases():
    """One namespace for each declared @GameTest case."""
    found = []
    for source in sources():
        text = source.read_text()
        starts = [m.end() for m in re.finditer(r'@GameTest\s*\(', text)]
        if not starts:
            continue
        holder = re.search(r'@GameTestHolder\(([^)]*)\)', text)
        for start in starts:
            depth, end = 1, start
            while depth:
                depth += {'(': 1, ')': -1}.get(text[end], 0)
                end += 1
            arguments = text[start:end - 1]
            override = re.search(r'templateNamespace\s*=\s*([^,]+)', arguments)
            if override:
                found.append(namespace(override.group(1)))
            elif holder:
                found.append(namespace(holder.group(1)))
            else:
                raise SystemExit(f'{source.relative_to(ROOT)} declares a case without a namespace')
    return found


def groups():
    """Each part's namespaces."""
    every = default_namespaces()
    named = {part: [MOD + ('_' + name if name else '') for name in names] for part, names in NAMED.items()}
    taken = [n for names in named.values() for n in names]
    unknown = [n for n in taken if n not in every]
    if unknown or len(taken) != len(set(taken)):
        raise SystemExit(f'a part names a namespace build.gradle does not run, or two name the same: {unknown or taken}')
    return {**named, 'main': [n for n in every if n not in taken]}


def declared(part):
    spaces = set(groups()[part])
    return sum(1 for n in cases() if n in spaces)


def count(names):
    """How many cases these namespaces hold, by the names they have after the mod's own."""
    spaces = {MOD + '_' + name for name in names}
    unknown = sorted(spaces - set(default_namespaces()))
    if unknown:
        raise SystemExit(f'build.gradle does not run {unknown}')
    return sum(1 for n in cases() if n in spaces)


def miscounted(workflow):
    """The steps that run some namespaces alone and do not hold the result against `count` for those very namespaces.

    A step that counts @GameTest( in files it names goes wrong as soon as a case of its namespace is written in another file, and as soon as
    a case in one of its files is given another namespace (literary-gameplay in run 2318, multiplayer-story in run 2320: all passed, red).
    Cases picked by name (the_oldest_house_selected) are counted by their names."""
    wrong = []
    for step in re.split(r'\n      - ', workflow):
        run = re.search(r'-PgameTestNamespaces=(' + MOD + r'\S*)', step)
        if not run or run.group(1) == MOD + '_selected':
            continue
        names = ','.join(name.removeprefix(MOD + '_') for name in run.group(1).split(','))
        if f"'tools/structure_groups.py','count','{names}']" not in step or '@GameTest' in step:
            wrong.append(step.split('\n', 1)[0].removeprefix('name: '))
    return wrong


def costly(workflow):
    """The jobs that would run at every push to a private repository, which has the minutes for about five full runs a month, and those that
    would keep their files there for longer than a day. The gate, quick, runs at every push, and keeps main's jar alone."""
    rule = "\n    if: github.event_name == 'workflow_dispatch' || !github.event.repository.private\n"
    wrong = []
    for job in re.split(r'\n(?=  [\w-]+:\n)', '\n' + workflow.split('\njobs:\n', 1)[1])[1:]:
        name = re.search(r'^  ([\w-]+):$', job, re.M).group(1)
        if name == 'quick':
            continue
        if '\n    needs: quick\n' not in job or rule not in job:
            wrong.append(f'{name} (its rule)')
        if job.count('uses: actions/upload-artifact@') != job.count('retention-days: ${{ env.KEEP_DAYS }}'):
            wrong.append(f'{name} (its files)')
    return wrong


def check():
    parts = groups()
    every = {n for names in parts.values() for n in names}
    all_cases = cases()
    outside = sorted({n for n in all_cases if n not in every})
    if outside:
        raise SystemExit(f'cases are declared in namespaces the complete suite never runs: {outside}')
    counts = {part: declared(part) for part in GROUPS}
    if sum(counts.values()) != len(all_cases) or not all(counts.values()):
        raise SystemExit(f'the parts do not add up to {len(all_cases)}: {counts}')
    workflow = (ROOT / '.github/workflows/build.yml').read_text()
    matrix = re.search(r'^        part: \[([^\]]*)\]', workflow, re.M)
    run = {'drawn', *(name.strip() for name in matrix.group(1).split(','))} if matrix else set()
    if run != set(GROUPS) or '.github/structure.sh drawn' not in workflow:
        raise SystemExit(f'the workflow does not run every part once: {sorted(run)} of {sorted(GROUPS)}')
    wrong = miscounted(workflow)
    if wrong:
        raise SystemExit('these steps do not count the cases of the namespaces they run with this script: ' + '; '.join(wrong))
    wrong = costly(workflow)
    if wrong:
        raise SystemExit('these jobs would spend a private repository\'s free minutes or room: ' + '; '.join(wrong))
    print('; '.join(f'{part} {counts[part]} cases in {len(parts[part])} namespaces' for part in GROUPS) + f'; {len(all_cases)} declared')


def main(argv):
    if argv == ['--check']:
        check()
    elif len(argv) == 2 and argv[0] == 'namespaces' and argv[1] in GROUPS:
        print(','.join(groups()[argv[1]]))
    elif len(argv) == 2 and argv[0] == 'declared' and argv[1] in GROUPS:
        print(declared(argv[1]))
    elif len(argv) == 2 and argv[0] == 'count':
        print(count(argv[1].split(',')))
    else:
        raise SystemExit(__doc__)


if __name__ == '__main__':
    main(sys.argv[1:])
