"""The native mesh/phase used to review each human painting, including the Drisking cast."""
from paint_character_skins import LOOKS

HOTEL = ['porter','bartender','scarred_guest','pianist','dancer','dancer_dress','bath_ghost']
GHOSTS = {'marjorie':'GHOST_MARJORIE','merry':'GHOST_MERRY','john':'GHOST_JOHN','sarah':'GHOST_SARAH','barry':'GHOST_PRODUCER','father_wanderly':'GHOST_PRIEST'}
LITERARY = {'mother':'MOTHER','dancer':'DANCER','red_figure':'RED_FIGURE','coffin_woman':'COFFIN_WOMAN','lady':'LADY','brother':'BROTHER','father':'FATHER','visitor':'VISITOR','killer':'KILLER','family_father':'FAMILY_FATHER','family_mother':'FAMILY_MOTHER','family_child':'FAMILY_CHILD','old_man':'OLD_MAN','lake_tess':'LAKE_TESS','lake_theo':'LAKE_THEO','lake_wax':'LAKE_WAX','miniature_mother':'LADY'}
MOVIE=['ray','dot','frank','june','jamie','bobby','lynn']
COSTUME=['hank','tina','danny','ron','kaylee','marcus','shelly','owen','brooke','wes','rosa','pip','lyle']
WINTER=['bud','hank','clay','lonnie']
USHER=['roderick']
CLOSING=['chad','daisy']
POLYBIUS=['a','b']
CLUB=['dancer_male','dancer_female','dancer_vest','dancer_copper','dancer_mustard','dancer_silver','dancer_brick','dancer_braids','dj']


def entry(name,logical):
    row={'name':name,'logical':logical,'model':'player','number':0,'phase':0}
    if name=='backseat_stowaway':
        row.update(model='backseat',phase=1)
    elif name=='caged_child':
        # 0.4.585: the boy in the cell has the slim player model's arms (tools/draw_caged_boy.py).
        row.update(model='player_slim')
    elif name.startswith('borrasca_'):
        row.update(model='borrasca',number=['kyle','kimber','sheriff','prescott','worker','worker_two','eli','wren','kelly_grown','dana','dana_aside','dana_scream'].index(name[9:]))
    elif name.startswith('uncanny_'):
        role=32 if name.startswith('uncanny_family_') else 35 if name=='uncanny_bent_neck' else 37 if name.startswith('uncanny_peeler') else 38 if name=='uncanny_visitor' else 34 if name.startswith('uncanny_second_') else 33
        phase=int(name[-1])+1 if role==32 else 3 if name.endswith('_split') else 0 if role==33 or name=='uncanny_peeler' else 2 if name.endswith('_exhausted') else 1
        row.update(model='uncanny',number=role,phase=phase)
    elif name.startswith('harrigan'):
        row.update(model='harrigan',number=4+int(name[-1]) if 'mourner' in name else 2 if name.endswith('dead') else 1)
    elif name.startswith('ghosts_'):
        role=name[7:];phase=0
        if role.endswith('_dinner'):role=role[:-7];phase=8  # GhostsSet.VOMIT
        if role.endswith('_hand'):role=role[:-5];phase=9
        row.update(model='ghosts',role=GHOSTS[role],phase=phase)
    elif name.startswith(('hotel_','stanley_')):
        role=name.split('_',1)[1];row.update(model='hotel',number=HOTEL.index(role))
    elif name.startswith('nightclub_'):
        role=name[10:];despair=role.endswith('_despair');unsure=role.endswith('_unsure')
        if despair:role=role[:-8]
        if unsure:role=role[:-7]
        row.update(model='club',number=CLUB.index(role),phase=int(despair))
    elif name.startswith('seance_'):
        row.update(model='seance',number=['medium','mother','father','daughter'].index(name[7:]))
    elif name.startswith('lake_witch'):
        row.update(model='witch',phase=0 if name.endswith('memory') else 1)
    elif name.startswith('trailer_child_'):
        row.update(model='cousin',number=int(name[-1]))
    elif name.startswith('literary_'):
        role=name[9:];phase=0
        if role.startswith('bar_'):
            row.update(model='literary',role='STRANGER',phase=4+['marla','russ','denny','wade','hollis'].index(role[4:]));return row
        if role.startswith('stranger_'):
            row.update(model='literary',role='STRANGER',phase=int(role[-1]));return row
        if role.startswith(('crew_','guest_')):
            row.update(model='corpse',number=int(role[-1]));return row
        if role.endswith('_changed'):role=role[:-8];phase=1
        if role.endswith('_bandaged'):role='father';phase=2
        if role.endswith('_mangled'):role='father';phase=3
        if role=='father' and phase==0:phase=1
        row.update(model='literary',role=LITERARY[role],phase=phase)
    return row


def entries():
    rows=[entry('backseat_stowaway',64)]+[entry(name,look.logical) for name,look in sorted(LOOKS.items()) if not name.startswith(('literary_cold_','literary_lowry_','literary_paw_','literary_longer_','literary_movie_','literary_costume_','literary_hollow_','literary_winter_','literary_usher_','literary_closing_','literary_polybius_','literary_replacement','literary_swimmer_','literary_vacant_','literary_pitt_','literary_window_','literary_night_','literary_people_','literary_place_','literary_truant','literary_flat_','literary_supper_','literary_kitchen_','literary_marsh_','literary_grass_','literary_crossing_','literary_pinehook_','literary_drawing_','literary_corner_','literary_kept_','literary_orders_','literary_drisking_','literary_bike_','literary_calder_','literary_pell_','literary_lodging_','literary_king','literary_notyet_','literary_wax_','literary_lastseen_','literary_fallow_','literary_list_','literary_repair_','literary_collection_','literary_goodnight_','literary_offseason_','literary_hedidit_'))]
    for i,name in enumerate(['walter','ruth','will','sergeant','messenger']):
        rows.append({'name':'literary_paw_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':9+i})
    # Movie Night (0.4.102): the lake's audience on stranger phases fourteen to twenty.
    for i,name in enumerate(MOVIE):
        rows.append({'name':'literary_movie_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':14+i})
    # Costume Night (0.4.103): Hank and the twelve entrants on stranger phases twenty-one to thirty-three.
    for i,name in enumerate(COSTUME):
        rows.append({'name':'literary_costume_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':21+i})
    # Winter Lake (0.4.104): the four boys from the shallows, that winter, on stranger phases thirty-four to thirty-seven.
    for i,name in enumerate(WINTER):
        rows.append({'name':'literary_winter_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':34+i})
    # Usher (0.4.182): Roderick on stranger phase thirty-eight.
    for i,name in enumerate(USHER):
        rows.append({'name':'literary_usher_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':38+i})
    # The closing hall (0.4.209): Chad and Daisy on stranger phases thirty-nine and forty.
    for i,name in enumerate(CLOSING):
        rows.append({'name':'literary_closing_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':39+i})
    # Polybius (0.4.217): the two men by the black cabinet on stranger phases forty-one and forty-two.
    for i,name in enumerate(POLYBIUS):
        rows.append({'name':'literary_polybius_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':41+i})
    # The replacement (0.4.218) on stranger phase forty-three.
    rows.append({'name':'literary_replacement','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':43})
    # God of the Pitt (0.4.220): Brad on stranger phase forty-four (his lamp dark; forty-five and forty-six light it).
    rows.append({'name':'literary_pitt_brad','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':44})
    # Polybius (0.4.221): the arcade's three regulars on stranger phases forty-seven to forty-nine.
    for i,name in enumerate(['kid_a','kid_b','kid_c']):
        rows.append({'name':'literary_polybius_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':47+i})
    # Polybius (0.4.224): the teenager behind the pizza counter on stranger phase fifty.
    rows.append({'name':'literary_polybius_teen','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':50})
    # Vacant Possession (0.4.228): the tenant on stranger phase fifty-three.
    rows.append({'name':'literary_vacant_tenant','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':53})
    # The last swimmer (0.4.227): the attendant on stranger phase fifty-one, the swimmer on fifty-two.
    rows.append({'name':'literary_swimmer_attendant','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':51})
    rows.append({'name':'literary_swimmer_swimmer','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':52})
    # The window cleaner (0.4.251) on stranger phase fifty-four.
    rows.append({'name':'literary_window_cleaner','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':54})
    rows.append({'name':'literary_night_operator','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':55})
    rows.append({'name':'literary_night_operator_bare','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':56})
    # After the People Lights (0.4.253): Kelly on stranger phase fifty-seven (her chair, floor, drag, bed and likeness phases share her skin), Mark on sixty-one, Stan on sixty-two.
    for name,phase in (('kelly',57),('mark',61),('stan',62)):
        rows.append({'name':'literary_people_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # A Place for You (0.4.257): Mara on stranger phase sixty-five, Kit on sixty-six (Alex and Ren wear the shelter strangers' own skins).
    for name,phase in (('mara',65),('kit',66)):
        rows.append({'name':'literary_place_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # And Theo (0.4.688), let in, on stranger phase two hundred and thirty-eight.
    rows.append({'name':'literary_place_theo','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':238})
    # Johnny Truant (0.4.264): his tired face on stranger phase seventy-three, the leer round the corner on seventy-four.
    rows.append({'name':'literary_truant','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':73})
    rows.append({'name':'literary_truant_leer','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':74})
    # Second Person (0.4.274): Iris Dunne on stranger phase seventy-five, Sam on seventy-six (the resident wears the reader's own House body);
    # 0.4.633, the letting agent on seventy-seven.
    # 0.4.640: Dev, Hannah and Marcus, the other guests, on two hundred and fourteen to sixteen.
    for name,phase in (('iris',75),('sam',76),('agent',77),('dev',214),('hannah',215),('marcus',216)):
        rows.append({'name':'literary_flat_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # 0.4.641: the King of the ruled country, asleep, on stranger phase two hundred and seventeen.
    rows.append({'name':'literary_king','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':217})
    # 0.4.643: the two brothers in the wood, on two hundred and eighteen and nineteen.
    # 0.4.644: the Queen on the hill and the Guard on the train, on two hundred and twenty and twenty-one.
    # 0.4.645: the Caterpillar on the mushroom, on two hundred and twenty-two.
    # 0.4.646: the court of cards: the King and Queen of Hearts, the herald and the Cat, on two hundred and twenty-three to six.
    # 0.4.647: the Knight in the forest, on two hundred and twenty-seven.
    for name,phase in (('dum',218),('dee',219),('queen',220),('guard',221),('caterpillar',222),('hearts_king',223),('hearts_queen',224),('herald',225),('cat',226),('knight',227)):
        rows.append({'name':'literary_king_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # 0.4.749, the waxworks: Merriman's twenty-four figures, on two hundred and ninety to three hundred and thirteen.
    for i,name in enumerate(['founder', 'doorman', 'tickets', 'statesman_lapel', 'statesman_scroll', 'statesman_mirror', 'statesman_general', 'statesman_judge', 'statesman_lady', 'statesman_orator', 'father', 'mother', 'daughter', 'son', 'risen', 'gravedigger', 'sleepwalker', 'hooded', 'count', 'apprentice', 'modeller', 'unfinished', 'covered', 'stranger']):
        rows.append({'name':'literary_wax_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':290+i})
    # 0.4.754, the cold room: the mother, her daughter and the priest, on three hundred and fourteen to sixteen.
    for i,name in enumerate(['mother','girl','priest']):
        rows.append({'name':'literary_cold_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':314+i})
    # 0.4.771, Until Evening: Lowry Transfer's people, on three hundred and seventeen to forty-one (labyrinth/LowryPeople); 0.4.792: Lonnie,
    # on three hundred and forty-two.
    for i,name in enumerate(['walt','odile','benny','ro','tran','daniel','rudd','dena','cope','gil','marnie','lyle','ada','driver','clerk','corliss_a','corliss_b','corliss_c','sumner_a','sumner_b','walker','gannett_a','gannett_b','gannett_c','gannett_d','lonnie']):
        rows.append({'name':'literary_lowry_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':317+i})
    # 0.4.772: the reader's camp thinner by stages, on their own phases; their marks pick the sheet.
    for i,name in enumerate(['walt','odile','benny','ro','tran','daniel']):
        for stage in ('thinner','thin'):
            rows.append({'name':'literary_lowry_'+name+'_'+stage,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':317+i})
    # 0.4.807, the Repair Visit: the tenant of 31 Weir Terrace, on three hundred and sixty.
    rows.append({'name':'literary_repair_resident','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':360})
    rows.append({'name':'literary_collection_first','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':362})
    rows.append({'name':'literary_collection_second','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':363})
    # 0.4.810, A Good Night Out: Ruth, the bartender and the guests, on three hundred and sixty-four to seventy-two (December 8: four more).
    for i,name in enumerate(['ruth','barman','guest_a','guest_b','guest_c','guest_d','guest_e','guest_f','guest_g']):
        rows.append({'name':'literary_goodnight_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':364+i})
    # 0.4.814, Off Season: Mrs. Penrose and the thing in the spare bed, on three hundred and seventy-three and seventy-four.
    rows.append({'name':'literary_offseason_landlady','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':373})
    rows.append({'name':'literary_offseason_linen','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':374})
    # He Did It: Bea, plain, scowling and smiling, on three hundred and seventy-five (her mark picks the sheet), and her friend, the drawing
    # brought to life, on seventy-six.
    for name in ('bea','bea_scowl','bea_smile'):
        rows.append({'name':'literary_hedidit_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':375})
    rows.append({'name':'literary_hedidit_friend','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':376})
    # 0.4.663, Not Yet: the three the machine has mended too often, lying in its long room, on two hundred and forty to forty-two.
    for name,phase in (('ines',240),('bram',241),('odile',242)):
        rows.append({'name':'literary_notyet_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # 0.4.667, Last Seen: the ten who come back to the park and the three at the archive, on two hundred and forty-three to fifty-five.
    for name,phase in (('rocio',243),('tomas',244),('micaela',245),('brian',246),('daiana',247),('lautaro',248),('abril',249),('joel',250),('yanina',251),('santino',252),('nora',253),('patricia',254),('luz',255)):
        rows.append({'name':'literary_lastseen_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # 0.4.672, Fallow: the five at the station and the stranger, on two hundred and sixty-three to sixty-eight.
    for name,phase in (('harlan',263),('faye',264),('opal',265),('boyd',266),('otis',267),('stranger',268)):
        rows.append({'name':'literary_fallow_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # 0.4.702, The list: the town's people on two hundred and sixty-nine to two hundred and eighty.
    for i,name in enumerate(('amber','jenna','janice','deek','wes','mel','lesley','shannon','stace','deputy','mother','father')):
        rows.append({'name':'literary_list_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':269+i})
    # Speak Up (0.4.327): Joan, Pat, Dell and Ruth on stranger phases ninety to ninety-three.
    for name,phase in (('joan',90),('pat',91),('dell',92),('ruth',93)):
        rows.append({'name':'literary_supper_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # The familiar kitchen's visitors (0.4.331): Holloway on stranger phase one hundred and one (the others wear Johnny's, the tenant's and a stranger's).
    rows.append({'name':'literary_kitchen_holloway','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':101})
    # The Supper (0.4.348): Ida, Royce, Del, Nana and Corinne on stranger phases one hundred and ten to one hundred and fourteen.
    for name,phase in (('ida',110),('royce',111),('del',112),('nana',113),('corinne',114)):
        rows.append({'name':'literary_marsh_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # In the Tall Grass (0.4.349): the driver of the next car on stranger phase one hundred and fifteen.
    rows.append({'name':'literary_grass_driver','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':115})
    # The Last Crossing (0.4.351): Vera, the keeper, on stranger phase one hundred and sixteen.
    rows.append({'name':'literary_crossing_vera','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':116})
    # Last Weekend at Pinehook (0.4.364): Casey, Jude, the costume masked and with the mask off, Nina and Len on stranger phases one hundred and seventeen to one hundred and twenty-two.
    for name,phase in (('casey',117),('jude',118),('masked',119),('coverall',120),('nina',121),('len',122)):
        rows.append({'name':'literary_pinehook_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # The Drawing (0.4.407): the village on stranger phases one hundred and twenty-three to one hundred and thirty.
    for name,phase in (('albright',123),('rudd',124),('nell',125),('dale',126),('bess',127),('pike',128),('dunn',129),('ricky',130)):
        rows.append({'name':'literary_drawing_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    for name,phase in (('romina',131),('nacho',132),('luli',133),('nacho_grown',134)):
        rows.append({'name':'literary_corner_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # The Kept (0.4.410): the four the machine keeps on stranger phases one hundred and thirty-five to one hundred and thirty-eight.
    for name,phase in (('silas',135),('petra',136),('wendell',137),('tamsin',138)):
        rows.append({'name':'literary_kept_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # Last orders (0.4.416): the bar's seven on stranger phases one hundred and thirty-nine to one hundred and forty-five.
    for name,phase in (('stranger',139),('ferris',140),('mags',141),('hob',142),('ott',143),('cass',144),('benny',145)):
        rows.append({'name':'literary_orders_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # Borrasca's town (0.4.425, 0.4.426, 0.4.428): the keepers, Earl, the patrons and the mail carrier on stranger phases one hundred and forty-six to one hundred and sixty.
    for name,phase in (('lorna',146),('ames',147),('rowe',148),('kurt',149),('odell',150),('fenn',151),('gus',152),('earl',153),('webb',154),('sherry',155),('roy',156),('jolene',157),('dutch',158),('merle',159),('dorsey',160),
                       # The church supper (0.4.461): the driver, three of the street's mothers and the pastor, on one hundred and sixty-one to one hundred and sixty-five.
                       ('vern',161),('hollis',162),('pruitt',163),('corley',164),('neal',165)):
        rows.append({'name':'literary_drisking_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # Bike night (0.4.476): Gus, in his cap and without it, on stranger phases one hundred and sixty-six and sixty-seven.
    for name,phase in (('gus',166),('gus_bare',167),('tully',168),('ray',169),('duff',170),('tully_cap',171)):
        rows.append({'name':'literary_bike_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # Bike night's people on the pavements (0.4.485): four children out for sweets, six in the theater's line and four on two cars'
    # hoods, and (0.4.488) the grocery's stock boy, on stranger phases one hundred and seventy-two to one hundred and eighty-six.
    for phase,name in enumerate(('ghost','skeleton','pumpkin','vampire','monster','skull','robot','mummy','cat','scarecrow','letterman','denim','sweater','cap','stock'),172):
        rows.append({'name':'literary_calder_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # The Hollow's specters (0.4.499), each private to the reader it is after: the witch, on stranger phase one hundred and eighty-seven.
    rows.append({'name':'literary_hollow_witch','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':187})
    # And the ghosts (0.4.500), on phases one hundred and eighty-eight to ninety.
    for phase,name in enumerate(('a','b','c'),188):
        rows.append({'name':'literary_hollow_ghost_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # And the werewolf (0.4.501), on phase one hundred and ninety-one.
    rows.append({'name':'literary_hollow_wolf','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':191})
    # And the headless rider (0.4.502), on phase one hundred and ninety-two.
    rows.append({'name':'literary_hollow_rider','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':192})
    # And what jumps out (0.4.503): the ghoul and the goblin, on phases one hundred and ninety-three and ninety-four.
    for phase,name in enumerate(('ghoul','goblin'),193):
        rows.append({'name':'literary_hollow_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # The Pell house (0.4.524): June, Tilly, Callum and Gail, on stranger phases one hundred and ninety-five to ninety-eight.
    for phase,name in enumerate(('june','tilly','callum','gail'),195):
        rows.append({'name':'literary_pell_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # And (0.4.533) June at the pool at first light: in her robe, and in the water. Both are hers, on her phase; her gesture picks the sheet.
    # And (0.4.535) June with her hand wrapped after the laundry, picked by the mark she carries.
    for name in ('june_robe','june_swim','june_hand'):
        rows.append({'name':'literary_pell_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':195})
    # And (0.4.541) Callum on the front step at first light, his shoes on: his, on his phase; his gesture picks the sheet.
    rows.append({'name':'literary_pell_callum_shoes','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':197})
    # And (0.4.540) Nessa, as she is in the freezer, on phase one hundred and ninety-nine.
    rows.append({'name':'literary_pell_nessa','logical':128,'model':'literary','role':'STRANGER','number':0,'phase':199})
    # The Ones Already Inside (0.4.602): Rae, Dan, Vera and Daniel, and the three failed bodies, on stranger phases two hundred to two
    # hundred and six.
    for phase,name in enumerate(('rae','dan','vera','daniel','failed_post','failed_dress','failed_shirt'),200):
        rows.append({'name':'literary_lodging_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # And (0.4.606) Dan and Daniel with the glass's cut and the pin's prick on their hands, on their own phases; their marks pick the sheet.
    for name,phase in (('dan_cut',201),('dan_prick',201),('daniel_cut',203),('daniel_prick',203)):
        rows.append({'name':'literary_lodging_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    # A Little Longer (0.4.622): Rowan, the woman and the man, on stranger phases two hundred and ten and two hundred and eleven.
    for phase,name in enumerate(('woman','man','woman_coat','man_coat'),210):
        rows.append({'name':'literary_longer_rowan_'+name,'logical':128,'model':'literary','role':'STRANGER','number':0,'phase':phase})
    return rows
