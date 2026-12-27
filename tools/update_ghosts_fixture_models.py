#!/usr/bin/env python3
"""The states of the crew's camera case. No picture is written.

Until 0.4.841 this refitted every model of the block ghosts_set to the painted atlases as well; tools/draw_ghosts_set.py draws those now,
and tools/draw_barrett_home.py the open and the closed case.

0.4.846: the camcorder was the last thing whose faces were cut out of the atlases here. tools/draw_first_items.py draws it now, on a small
sheet of its own; the two atlases stay where they are, because the character review names them."""
from pathlib import Path
import flicker

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'

def main():
    # Native case contents and lid state are independent of private filming days.
    (A/'blockstates/ghosts_case.json').write_text(flicker.dumps({'variants':{f'facing={face},open={str(opened).lower()}':{'model':'the_oldest_house:block/ghosts_case_'+('open' if opened else 'closed'),'y':angle} for face,angle in [('north',0),('east',90),('south',180),('west',270)] for opened in [False,True]}},indent=2)+'\n')

if __name__=='__main__':main()
