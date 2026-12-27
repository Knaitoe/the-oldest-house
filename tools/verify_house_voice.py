#!/usr/bin/env python3
"""0.4.844: what the House says to a reader is said in the House's words, not in a manual's, and in one spelling.

The owner had asked for no hint text and no tutorials, and rule lines had crept back in all the same: "right-click", "sneak", "hostile species",
"within 64 blocks of your Overworld bed", "vignette artifact". This fails where a line of the House's (a string of three or more words in the
sources, or a line of the language file) uses one of the words below. Left out is what belongs to an operator or a tester: commands, logs,
exceptions, settings, the testing panel and the proofs' own captions. NATURAL holds the lines in which such a word is an ordinary one, and a line
let through that is no longer there fails as well.

The House, its halls and most of its stories stand in America and spell so; before this, the same reader read "gray" nine times and "grey"
twenty-nine times. BRITAIN names the stories that stand in Britain, and the family of the staircase, who keep their own spelling and words.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src' / 'main'
JAVA = ROOT / 'java/io/github/knaitoe/theoldesthouse'
WORDS = re.compile(r"\b(keep ?inventory|vignettes?|artifacts?|players?|servers?|(?:right|left|sneak|shift)[- ]?click\w*|sneak\w*|strafe\w*|species|(?:re)?spawn\w*|hot ?bar|off[- ]?hand"
                   r"|main hand|empty[- ]hand\w*|\d+ blocks|blocks of|overworld|mobs?|game ?rule|leave and (?:return|come back)|in chat)\b", re.I)
BRITISH = re.compile(r"\b(grey\w*|\w*colour\w*|centre\w*|(?:kilo|centi|milli)?metres?|(?:un)?labelled|panell\w+|chequer\w*|stencill\w+|draughts?|moustache\w*|favour\w*"
                     r"|mould\w*|tyres?|aeroplanes?|armour\w*|labour\w*|travell\w+|storeys?|parlours?|theatres?|cancell(?:ed|ing)|signall\w+|pencill\w+|modell\w+"
                     r"|recognis\w+|realis(?:e|ed|es|ing)|organis\w+|apologis\w+|rubberis\w+|galvanis\w+|catalogues?|neighbour\w*|honour\w*|harbour\w*|behaviour\w*|rumour\w*"
                     r"|humour\w*|vapour\w*|plough\w*|jewell\w+|kerbs?|licences?|defences?|programmes?|learnt|spelt|smoulder\w*|fibres?|sombre|whilst|louvre\w*|counsell\w+"
                     r"|cheques?|pyjamas?|aluminium|mums?|petrol|cinemas?|carriageway|biros?|skirting"
                     # round, where an American says around: before what it goes around, or at the end of what is said. Not a round thing, a round of the galleries, all round, round and round.
                     r"|(?<!\ball )(?<!\ba )(?<!\banother )(?<!\bthe )(?<!round and )(?<!-)round(?! and round\b)(?=[ ](?:the|a|an|my|your|his|her|its|our|their|it|him|them|you|me|us|mine|each|every"
                     r"|one|and|to|by|at|in|with|from|behind|here|there|again|once|about|where|which)\b|[^\w\s'-]|$))\b", re.I)
STRING = re.compile(r'"((?:[^"\\]|\\.)*)"')
# Lines of code whose strings no reader sees.
UNSEEN = re.compile(r'LOGGER|\bLOG\b|log\.(?:info|warn|error|debug)|\.comment\(|PlaytestLog|throw new|Exception\(|System\.(?:err|out)|sendFailure|sendSuccess|Commands\.|@GameTest|Objects\.require|assert ')
# Files that speak to an operator or a tester.
OPERATOR = re.compile(r'(?:^|/)(?:gametest|command|config|dev|testing)/|^client/\w*(?:Proof|Proofs|SocketClient|ClientProof)\.java$|Command\w*\.java$|Config\.java$|Panel\w*\.java$')
# Whoever asks a command what the House is doing is answered in the workshop's words, in files that also speak to readers.
ANSWERS = {
    'house/HouseLifecycleEvents.java': ('Use /ghosthouse reset', 'is returned to the Overworld spawn'),
    'house/HouseProgression.java': ('The house has not spawned yet.',),
    'house/HouseReturn.java': (' blocks of it, the first at ',),
    'house/HouseTransitionEvents.java': ('the player is no longer there to move', 'the player left '),
    'labyrinth/FinaleController.java': ('the House no longer admits this player',),
    'labyrinth/Growl.java': ('not scheduled for you (only in the labyrinth, outside vignettes)',),
    'labyrinth/HarriganVignette.java': (', vignette complete.',),
    'labyrinth/HomeRooms.java': ('No time counted at home yet',),
    'labyrinth/LabyrinthDoors.java': ('; finished vignettes: ', '% chance of a vignette door (', ' Hillary has your scent:'),
    'labyrinth/VignettePreload.java': ('Every vignette is built (', ', for the testing panel: a button for every vignette.'),
    'opening/OpeningSequence.java': ('no search since the server started', 'Hillary is waiting to be greeted (right-click her'),
}
# The word is an ordinary one here.
NATURAL = {
    'client/WaxCameras.java': ('1-6: a feed   N or right-click',),  # the camera screen's own controls
    'labyrinth/CampThings.java': ('No sneakers.', 'Sneakers, worn down on one side.', 'One sneaker, for a left foot.'),
    'labyrinth/DartBoards.java': ("That game's over. Its players can start another.",),
    'labyrinth/FeetUpTexts.java': ('SNEAK ON THE RAIL', 'Sneak on the rail.'),
    'labyrinth/HouseReadProse.java': ('waited out the clock with empty hands',),
    'labyrinth/MotherOfStrays.java': ('Bow with empty hands to offer the life.', 'You have already come here empty-handed.'),
    'labyrinth/NovelVignettes.java': ('The cat watches your empty hand.',),
    'labyrinth/Pinehook.java': ("somebody's old portable player", 'pick the player up', 'The portable player', 'You set the player down'),
    'labyrinth/PinehookTexts.java': ('The player was running by the back door.',),
    'labyrinth/SiloTexts.java': ('sneakers',),
    'labyrinth/WitnessEnding.java': ('An empty hand is only part of it.',),
}
# The stories that stand in Britain, and the family whose things lie about the staircase: by the beginning of the file's name.
BRITAIN = ('Corner', 'DomesticStories', 'GoodNight', 'King', 'LastOrders', 'Lodging', 'MillLetter', 'Collection', 'NightCollection', 'Pell', 'PlaceForYou', 'Repair', 'SecondPerson',
           'StaircaseHousehold', 'StaircaseLeakChores', 'StaircaseNotes', 'Vacant', 'Wheel')
# A title and a stranger's name are spelled as they are; a trailer's skirt is called skirting in America too; and some things are round.
SPELLED = {
    'labyrinth/DeadAirTexts.java': ('little pirate theatre', 'LITTLE PIRATE THEATRE', 'Little Pirate Theatre', 'harbourlight'),
    'labyrinth/HeDidItTexts.java': ('big and round, holding hands',),
    'labyrinth/StairCompany.java': ('a collector from the night round',),
    'labyrinth/TheListTexts.java': ('The nuts are rusted round.',),
}
SPELLED_NAMES = {'block.the_oldest_house.room_shell_mapping_skirt', 'block.the_oldest_house.fallow_skirting', 'subtitles.the_oldest_house.pell.stir'}
# Lines of the language file: the settings, the keys and the commands belong to whoever runs the game.
SETTINGS = re.compile(r'\.(?:configuration|config|key|commands?|gamerule)\b|^key\.|^gamerule\.|^commands?\.|^config\.')
NATURAL_NAMES = {'item.the_oldest_house.pinehook_player', 'piece.the_oldest_house.pinehook_fitting.stereo', 'piece.the_oldest_house.pinehook_fitting.recorder'}


def lines(path):
    """Every string of a source file with the line it stands on: text blocks line by line, comments left out."""
    comment = block = False
    for n, line in enumerate(path.read_text(encoding='utf-8').splitlines(), 1):
        text = line.strip()
        if comment:
            comment = '*/' not in text
            continue
        if not block and text.startswith('/*'):
            comment = '*/' not in text
            continue
        if not block and text.startswith('//'):
            continue
        if line.count('"""') % 2:
            block = not block
            continue
        if block:
            yield n, text
        elif not UNSEEN.search(line):
            for m in STRING.finditer(line):
                yield n, m.group(1)


def main():
    seen, wrong, used = 0, [], set()
    let = {name: ANSWERS.get(name, ()) + NATURAL.get(name, ()) + SPELLED.get(name, ()) for name in {**ANSWERS, **NATURAL, **SPELLED}}
    for path in sorted(JAVA.rglob('*.java')):
        name = path.relative_to(JAVA).as_posix()
        if OPERATOR.search(name):
            continue
        british = path.name.startswith(BRITAIN)
        for n, text in lines(path):
            words = len(text.split())
            if words < 2:
                continue
            seen += words > 2
            m = words > 2 and WORDS.search(text) or not british and BRITISH.search(text)
            if not m:
                continue
            keys = [k for k in let.get(name, ()) if k in text]
            used.update((name, k) for k in keys)
            if not keys:
                wrong.append(f'{name}:{n}: "{m.group(0)}" in: {text[:160]}')
    names = json.loads((ROOT / 'resources/assets/the_oldest_house/lang/en_us.json').read_text(encoding='utf-8'))
    for key, text in names.items():
        if SETTINGS.search(key):
            continue
        seen += 1
        m = WORDS.search(text) or BRITISH.search(text)
        if m and key not in NATURAL_NAMES | SPELLED_NAMES:
            wrong.append(f'en_us.json: {key}: "{m.group(0)}" in: {text[:160]}')
    if '--list' in sys.argv:
        print('\n'.join(wrong))
        print(len(wrong), 'of', seen)
        return
    if seen < 15000:
        sys.exit(f"the check has lost sight of the House's lines: {seen}")
    stale = [f'{f}: "{k}" is let through and no longer there' for f, ks in let.items() for k in ks if (f, k) not in used]
    stale += [f'en_us.json: {k} is let through and no longer there' for k in NATURAL_NAMES | SPELLED_NAMES if k not in names]
    if wrong or stale:
        sys.exit('\n'.join(wrong + stale))
    print(f"the House's voice: {seen} lines, none of them a manual's, in one spelling")


if __name__ == '__main__':
    main()
