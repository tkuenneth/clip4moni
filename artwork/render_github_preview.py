import os
import random
import subprocess
import sys
import tempfile

ARTWORK = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(ARTWORK)
FONTS = os.path.join(ARTWORK, "fonts")
PREVIEW = "artwork/GitHub social media preview.png"

WIDTH, HEIGHT = 1280, 640
CENTRE = WIDTH / 2

LIGHT_VIOLET = "#4A1FB8"
DARK_VIOLET = "#290870"
VIOLET_OF_THE_SLIPS = "#5B38B4"
PALE_VIOLET_OF_THE_SNIPPETS = "#A48BE6"
SOFT_WHITE = "#DDD2FF"
LAVENDER = "#E9DDFF"
WHITE = "#FFFFFF"
AMBER = "#FFB95C"
LAVENDER_GREY_METAL = "#C9BEE8"
DARKER_LAVENDER_GREY_METAL = "#8F7FC0"
NEAR_BLACK = "#100502"

SENTENCE = "Keeps text snippets and puts them on the clipboard"
SENTENCE_SIZE, SENTENCE_BASELINE = 42, 130

NAME_BEFORE_THE_CLIPBOARD, NAME_AFTER_THE_CLIPBOARD = "Clip", "Moni"
NAME_SIZE, NAME_BASELINE = 238, 440
CLIP_ENDS_AT, MONI_STARTS_AT = 468, 718

CLIPBOARD_CENTRE_X, CLIPBOARD_CENTRE_Y = 592, 348
BOARD_WIDTH, BOARD_HEIGHT = 198, 268
BOARD_LEANS_TO_THE_RIGHT_BY_DEGREES = 7.4
PAPER_LEANS_FURTHER_THAN_THE_BOARD_BY_DEGREES = 3
PAPER_WIDTH, PAPER_HEIGHT = 162, 228
PAPER_TOP = -110
DIGIT_SIZE, DIGIT_BASELINE = 209, 88
METAL_CLIP_TOP, METAL_CLIP_BOTTOM = -147, -96
METAL_CLIP_WIDTH_AT_THE_TOP, METAL_CLIP_WIDTH_AT_THE_BOTTOM = 95, 131

SIGNATURE = "tkuenneth.dev"
SIGNATURE_SIZE, SIGNATURE_BASELINE = 34, 565

SNIPPETS_PEOPLE_TYPE_AGAIN_AND_AGAIN = (
    "Best regards", "Thank you!", "See you soon", "On my way", "Kind regards", "Good morning",
    "Any news?", "Sounds good", "Dear all,", "Happy birthday!", "Talk later", "Well done",
)
FIRST_ROW_OF_SLIPS, DISTANCE_BETWEEN_ROWS = -10, 92
SLIP_HEIGHT, GAP_BETWEEN_SLIPS = 66, 26
SNIPPET_SIZE, SNIPPET_INDENT, WIDTH_PER_LETTER = 32, 28, 17
SLIPS_LIE_CROOKED_BY_UP_TO_DEGREES = 4
SEED_THAT_ALWAYS_SCATTERS_THE_SLIPS_THE_SAME_WAY = 4
AREA_OF_THE_SENTENCE = (130, 70, 1150, 150)
AREA_OF_THE_SIGNATURE = (490, 520, 790, 590)


def box(left, top, width, height, colour, extra=""):
    return f'<rect x="{left}" y="{top}" width="{width}" height="{height}" fill="{colour}"{extra}/>'


def text(x, baseline, size, content, colour, weight, anchor):
    return (f'<text x="{x}" y="{baseline}" font-family="Barlow" font-weight="{weight}" font-size="{size}" '
            f'text-anchor="{anchor}" fill="{colour}">{content}</text>')


def tilted(degrees, parts):
    return [f'<g transform="rotate({degrees})">', *parts, "</g>"]


def violet_ground_lighter_at_the_top_left():
    return box(0, 0, WIDTH, HEIGHT, "url(#ground)")


def touches(area, left, top, width, height):
    area_left, area_top, area_right, area_bottom = area
    return left < area_right and left + width > area_left and top < area_bottom and top + height > area_top


def violet_slip_with_a_snippet(snippet, left, top, width, degrees):
    return [
        f'<g transform="rotate({degrees:.1f} {left + width / 2} {top + SLIP_HEIGHT / 2})" opacity="0.42">',
        box(left, top, width, SLIP_HEIGHT, VIOLET_OF_THE_SLIPS, ' rx="10"'),
        text(left + SNIPPET_INDENT, top + 44, SNIPPET_SIZE, snippet, PALE_VIOLET_OF_THE_SNIPPETS, 500, "start"),
        "</g>",
    ]


def rows_of_faint_slips_all_over_the_ground_but_not_behind_the_sentence_or_the_signature():
    chance = random.Random(SEED_THAT_ALWAYS_SCATTERS_THE_SLIPS_THE_SAME_WAY)
    drawn, number = [], 0
    for top in range(FIRST_ROW_OF_SLIPS, HEIGHT, DISTANCE_BETWEEN_ROWS):
        left = -60 - chance.randint(0, 120)
        while left < WIDTH:
            snippet = SNIPPETS_PEOPLE_TYPE_AGAIN_AND_AGAIN[number % len(SNIPPETS_PEOPLE_TYPE_AGAIN_AND_AGAIN)]
            width = len(snippet) * WIDTH_PER_LETTER + 2 * SNIPPET_INDENT
            degrees = chance.uniform(-SLIPS_LIE_CROOKED_BY_UP_TO_DEGREES, SLIPS_LIE_CROOKED_BY_UP_TO_DEGREES)
            if not any(touches(area, left, top, width, SLIP_HEIGHT) for area in (AREA_OF_THE_SENTENCE, AREA_OF_THE_SIGNATURE)):
                drawn += violet_slip_with_a_snippet(snippet, left, top, width, degrees)
            left += width + GAP_BETWEEN_SLIPS
            number += 1
    return drawn


def dark_violet_veil_that_calms_the_slips():
    return box(0, 0, WIDTH, HEIGHT, DARK_VIOLET, ' opacity="0.35"')


def soft_shadow_of_the_board_a_little_to_the_lower_right():
    return box(-BOARD_WIDTH / 2 + 8, -BOARD_HEIGHT / 2 + 12, BOARD_WIDTH, BOARD_HEIGHT, NEAR_BLACK,
               ' rx="14" opacity="0.5" filter="url(#soft)"')


def amber_board_with_round_corners():
    return box(-BOARD_WIDTH / 2, -BOARD_HEIGHT / 2, BOARD_WIDTH, BOARD_HEIGHT, AMBER, ' rx="14"')


def white_paper_and_the_4_on_it_with_the_same_tilt():
    return tilted(PAPER_LEANS_FURTHER_THAN_THE_BOARD_BY_DEGREES, [
        box(-PAPER_WIDTH / 2, PAPER_TOP, PAPER_WIDTH, PAPER_HEIGHT, WHITE, ' rx="4"'),
        text(0, DIGIT_BASELINE, DIGIT_SIZE, "4", DARK_VIOLET, 700, "middle"),
    ])


def metal_clip_at_the_top_wider_below_holding_the_paper():
    top, bottom = METAL_CLIP_WIDTH_AT_THE_TOP / 2, METAL_CLIP_WIDTH_AT_THE_BOTTOM / 2
    return (f'<path fill="{LAVENDER_GREY_METAL}" d="M{-top} {METAL_CLIP_TOP} L{top} {METAL_CLIP_TOP} '
            f'L{bottom} {METAL_CLIP_BOTTOM} L{-bottom} {METAL_CLIP_BOTTOM} Z"/>')


def three_darker_stripes_on_the_metal_clip_longer_towards_the_bottom():
    return [box(-length / 2, top, length, 4, DARKER_LAVENDER_GREY_METAL, ' rx="2"')
            for top, length in ((-138, 75), (-126, 85), (-114, 95))]


def clipboard_that_carries_the_4_in_the_middle_of_the_name():
    return [
        f'<g transform="translate({CLIPBOARD_CENTRE_X} {CLIPBOARD_CENTRE_Y})">',
        *tilted(BOARD_LEANS_TO_THE_RIGHT_BY_DEGREES, [
            soft_shadow_of_the_board_a_little_to_the_lower_right(),
            amber_board_with_round_corners(),
            *white_paper_and_the_4_on_it_with_the_same_tilt(),
            metal_clip_at_the_top_wider_below_holding_the_paper(),
            *three_darker_stripes_on_the_metal_clip_longer_towards_the_bottom(),
        ]),
        "</g>",
    ]


def app_name_in_large_white_letters_with_the_clipboard_as_its_4():
    return [
        text(CLIP_ENDS_AT, NAME_BASELINE, NAME_SIZE, NAME_BEFORE_THE_CLIPBOARD, WHITE, 700, "end"),
        text(MONI_STARTS_AT, NAME_BASELINE, NAME_SIZE, NAME_AFTER_THE_CLIPBOARD, WHITE, 700, "start"),
        *clipboard_that_carries_the_4_in_the_middle_of_the_name(),
    ]


def one_sentence_above_the_name():
    return text(CENTRE, SENTENCE_BASELINE, SENTENCE_SIZE, SENTENCE, SOFT_WHITE, 500, "middle")


def signature_below_the_name():
    return text(CENTRE, SIGNATURE_BASELINE, SIGNATURE_SIZE, SIGNATURE, LAVENDER, 700, "middle")


def drawing():
    return "\n".join([
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{WIDTH}" height="{HEIGHT}" viewBox="0 0 {WIDTH} {HEIGHT}">',
        "<defs>",
        '<linearGradient id="ground" x1="0" y1="0" x2="1" y2="1">'
        f'<stop offset="0" stop-color="{LIGHT_VIOLET}"/><stop offset="1" stop-color="{DARK_VIOLET}"/></linearGradient>',
        '<filter id="soft" x="-30%" y="-30%" width="160%" height="160%"><feGaussianBlur stdDeviation="9"/></filter>',
        "</defs>",
        violet_ground_lighter_at_the_top_left(),
        *rows_of_faint_slips_all_over_the_ground_but_not_behind_the_sentence_or_the_signature(),
        dark_violet_veil_that_calms_the_slips(),
        one_sentence_above_the_name(),
        *app_name_in_large_white_letters_with_the_clipboard_as_its_4(),
        signature_below_the_name(),
        "</svg>",
    ]) + "\n"


def environment_that_knows_only_the_fonts_in_this_folder(workshop):
    configuration = os.path.join(workshop, "fonts.conf")
    with open(configuration, "w", encoding="utf-8") as target:
        target.write('<?xml version="1.0"?><!DOCTYPE fontconfig SYSTEM "fonts.dtd"><fontconfig>'
                     f'<dir>{FONTS}</dir><cachedir>{os.path.join(workshop, "cache")}</cachedir></fontconfig>')
    return dict(os.environ, FONTCONFIG_FILE=configuration, PANGOCAIRO_BACKEND="fc")


def write_the_preview(root):
    preview = os.path.join(root, PREVIEW)
    os.makedirs(os.path.dirname(preview), exist_ok=True)
    with tempfile.TemporaryDirectory() as workshop:
        source, picture = os.path.join(workshop, "preview.svg"), os.path.join(workshop, "preview.png")
        with open(source, "w", encoding="utf-8", newline="\n") as target:
            target.write(drawing())
        subprocess.run(["rsvg-convert", "-w", str(WIDTH), "-h", str(HEIGHT), "-o", picture, source],
                       check=True, env=environment_that_knows_only_the_fonts_in_this_folder(workshop))
        subprocess.run(["magick", picture, "-strip", "-alpha", "off", "PNG24:" + preview], check=True)
    print("writing " + PREVIEW)


write_the_preview(sys.argv[1] if len(sys.argv) > 1 else ROOT)
