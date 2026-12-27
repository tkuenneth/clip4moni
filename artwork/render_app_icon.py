import os
import re
import shutil
import struct
import subprocess
import sys
import tempfile

ARTWORK = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(ARTWORK)
INKSCAPE = shutil.which("inkscape") or "/Applications/Inkscape.app/Contents/MacOS/inkscape"

GOLDEN_BROWN = "#aa8800"
WHITE = "#ffffff"
BLACK = "#000000"
METAL_GREY = "#b3b3b3"
DARKER_METAL_GREY = "#999999"
SHADOW_GREY = "#4d4d4d"
DARKER_SHADOW_GREY = "#333333"

TILT_OF_THE_BOARD_AND_THE_METAL_CLIP_7_DEGREES = "0.9916608,0.12887535,-0.12887535,0.9916608"
TILT_OF_THE_PAPER_11_DEGREES = "0.98215868,0.18805404,-0.18805404,0.98215868"
TILT_OF_THE_WRITING_11_DEGREES = "0.98255156,0.18599039,-0.18599039,0.98255156"

SIZE_OF_THE_BOARD = '''height="767.71594"
         width="587.90875"'''
SIZE_OF_THE_PAPER = '''height="666.70068"
         width="490.93414"'''


def path(steps):
    return " ".join(line for _, line in steps)

SVG_STARTS = '''<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<!-- Created with Inkscape (http://www.inkscape.org/) -->

<svg
   xmlns:dc="http://purl.org/dc/elements/1.1/"
   xmlns:cc="http://creativecommons.org/ns#"
   xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
   xmlns:svg="http://www.w3.org/2000/svg"
   xmlns="http://www.w3.org/2000/svg"
   xmlns:sodipodi="http://sodipodi.sourceforge.net/DTD/sodipodi-0.dtd"
   xmlns:inkscape="http://www.inkscape.org/namespaces/inkscape"
'''

A4_PAGE = '''   width="210mm"
   height="297mm"
'''

SOFT_BLURS_FOR_THE_THREE_SHADOWS = '''   id="svg2"
   version="1.1"
   inkscape:version="0.48.2 r9819"
   sodipodi:docname="Clip4Moni.svg">
  <defs
     id="defs4">
    <filter
       inkscape:collect="always"
       id="filter3913">
      <feGaussianBlur
         inkscape:collect="always"
         stdDeviation="2.8049066"
         id="feGaussianBlur3915" />
    </filter>
    <filter
       inkscape:collect="always"
       id="filter3952">
      <feGaussianBlur
         inkscape:collect="always"
         stdDeviation="6.773395"
         id="feGaussianBlur3954" />
    </filter>
    <filter
       inkscape:collect="always"
       id="filter3989">
      <feGaussianBlur
         inkscape:collect="always"
         stdDeviation="7.5951324"
         id="feGaussianBlur3991" />
    </filter>
  </defs>
'''

INKSCAPE_NOTES_ABOUT_THE_WINDOW_AND_THE_EXPORT = '''  <sodipodi:namedview
     id="base"
     pagecolor="#ffffff"
     bordercolor="#666666"
     borderopacity="1.0"
     inkscape:pageopacity="0.0"
     inkscape:pageshadow="2"
     inkscape:zoom="0.7"
     inkscape:cx="377.79989"
     inkscape:cy="518.27029"
     inkscape:document-units="px"
     inkscape:current-layer="layer1"
     showgrid="false"
     inkscape:window-width="1372"
     inkscape:window-height="864"
     inkscape:window-x="77"
     inkscape:window-y="13"
     inkscape:window-maximized="0" />
  <metadata
     id="metadata7">
    <rdf:RDF>
      <cc:Work
         rdf:about="">
        <dc:format>image/svg+xml</dc:format>
        <dc:type
           rdf:resource="http://purl.org/dc/dcmitype/StillImage" />
        <dc:title></dc:title>
      </cc:Work>
    </rdf:RDF>
  </metadata>
  <g
     inkscape:label="Ebene 1"
     inkscape:groupmode="layer"
     id="layer1">
    <g
       id="g3993"
       inkscape:export-filename="/Users/thomas/Entwicklung/NetBeans/Clip4Moni/17x22.png"
       inkscape:export-xdpi="2.1264153"
       inkscape:export-ydpi="2.1264153">
'''

SHADOW_OF_THE_BOARD_A_LITTLE_TO_THE_LOWER_RIGHT = f'''      <rect
         transform="matrix({TILT_OF_THE_BOARD_AND_THE_METAL_CLIP_7_DEGREES},279.81225,344.46201)"
         y="-189.34291"
         x="-169.86659"
         {SIZE_OF_THE_BOARD}
         id="rect2985-7"
         style="fill:{SHADOW_GREY};fill-rule:evenodd;stroke:{SHADOW_GREY};stroke-width:1;stroke-linecap:butt;stroke-linejoin:miter;stroke-miterlimit:4;stroke-opacity:1;stroke-dasharray:none;filter:url(#filter3989)" />
'''

LEFTOVER_EMPTY_TEXT_THAT_NOBODY_SEES = '''      <text
         sodipodi:linespacing="125%"
         id="text3850"
         y="351.31631"
         x="218.19295"
         style="font-size:72px;font-style:normal;font-variant:normal;font-weight:normal;font-stretch:normal;line-height:125%;letter-spacing:0px;word-spacing:0px;fill:#000000;fill-opacity:1;stroke:none;font-family:Arial;-inkscape-font-specification:Arial"
         xml:space="preserve"><tspan
           y="351.31631"
           x="218.19295"
           id="tspan3852"
           sodipodi:role="line" /></text>
'''

CLIPBOARD_A_GOLDEN_BROWN_BOARD_HIGHER_THAN_WIDE_LEANING_TO_THE_RIGHT = f'''      <rect
         transform="matrix({TILT_OF_THE_BOARD_AND_THE_METAL_CLIP_7_DEGREES},0,0)"
         y="106.94894"
         x="142.67053"
         {SIZE_OF_THE_BOARD}
         id="rect2985"
         style="fill:{GOLDEN_BROWN};fill-rule:evenodd;stroke:#2b2200;stroke-width:1;stroke-linecap:butt;stroke-linejoin:miter;stroke-miterlimit:4;stroke-opacity:1;stroke-dasharray:none" />
'''

SHADOW_OF_THE_PAPER_A_LITTLE_TO_THE_LOWER_RIGHT = f'''      <rect
         transform="matrix({TILT_OF_THE_PAPER_11_DEGREES},-40.406101,-21.213203)"
         y="138.85573"
         x="268.78143"
         {SIZE_OF_THE_PAPER}
         id="rect3848"
         style="fill:{SHADOW_GREY};stroke:{SHADOW_GREY};stroke-width:0;stroke-miterlimit:4;stroke-dasharray:none;filter:url(#filter3952)" />
'''

WHITE_SHEET_OF_PAPER_ON_THE_BOARD_LEANING_A_LITTLE_MORE = f'''      <rect
         transform="matrix({TILT_OF_THE_PAPER_11_DEGREES},0,0)"
         y="113.26147"
         x="208.37032"
         {SIZE_OF_THE_PAPER}
         id="rect3848-0"
         style="fill:{WHITE};stroke:#000000;stroke-width:0;stroke-miterlimit:4;stroke-dasharray:none" />
'''

THE_NAME_CLIP_4_MONI_WRITTEN_ON_THE_PAPER_IN_THREE_CENTRED_LINES = f'''      <text
         transform="matrix({TILT_OF_THE_WRITING_11_DEGREES},0,0)"
         sodipodi:linespacing="125%"
         id="text3854"
         y="300.99359"
         x="447.41354"
         style="font-size:144px;font-style:normal;font-variant:normal;font-weight:normal;font-stretch:normal;text-align:center;line-height:125%;letter-spacing:0px;word-spacing:0px;text-anchor:middle;fill:{BLACK};fill-opacity:1;stroke:none;font-family:Arial;-inkscape-font-specification:Arial"
         xml:space="preserve"><tspan
           y="300.99359"
           x="447.41354"
           id="tspan3856"
           sodipodi:role="line">Clip</tspan><tspan
           id="tspan3858"
           y="480.99356"
           x="447.41354"
           sodipodi:role="line">4</tspan><tspan
           id="tspan3860"
           y="660.99359"
           x="447.41354"
           sodipodi:role="line">Moni</tspan></text>
'''

SHADOW_OF_THE_METAL_CLIP_A_SHAPE_WIDER_AT_THE_BOTTOM = [
    ("start at the upper left corner", "m 279.78667,85.305154"),
    ("the upper edge, to the right", "306.793,37.833246"),
    ("the right side, down and outwards", "32.98119,122.45295"),
    ("the wide lower edge, back to the left", "-400.69513,-52.07399"),
    ("the left side, up and inwards", "z"),
]

SHADOW_OF_THE_METAL_CLIP_A_LITTLE_TO_THE_LOWER_RIGHT = f'''      <path
         sodipodi:nodetypes="ccccc"
         inkscape:connector-curvature="0"
         id="rect3763-1"
         d="{path(SHADOW_OF_THE_METAL_CLIP_A_SHAPE_WIDER_AT_THE_BOTTOM)}"
         style="fill:{DARKER_SHADOW_GREY};stroke:{DARKER_SHADOW_GREY};stroke-width:0.99635899000000006;stroke-miterlimit:4;filter:url(#filter3913)" />
'''

METAL_CLIP_A_SHAPE_WIDER_AT_THE_BOTTOM = [
    ("start at the upper left corner", "m 218.20125,98.776365"),
    ("the upper edge, to the right", "309.11037,-2.02031"),
    ("the right side, down and outwards", "48.48732,117.181325"),
    ("the wide lower edge, back to the left", "-404.06471,0"),
    ("the left side, up and inwards", "z"),
]

METAL_CLIP_AT_THE_TOP_THAT_HOLDS_THE_PAPER = f'''      <g
         transform="matrix({TILT_OF_THE_BOARD_AND_THE_METAL_CLIP_7_DEGREES},71.112461,-46.930668)"
         id="g3828">
        <path
           style="fill:{METAL_GREY};stroke:{DARKER_METAL_GREY};stroke-width:0.99635899;stroke-miterlimit:4"
           d="{path(METAL_CLIP_A_SHAPE_WIDER_AT_THE_BOTTOM)}"
           id="rect3763"
           inkscape:connector-curvature="0"
           sodipodi:nodetypes="ccccc" />
'''

LOWEST_AND_LONGEST_DARKER_STRIPE_ON_THE_CLIP = f'''        <rect
           style="fill:{DARKER_METAL_GREY};stroke:#2b2200;stroke-width:0;stroke-miterlimit:4;stroke-dasharray:none"
           id="rect3801"
           width="335.37064"
           height="12.121831"
           x="204.05083"
           y="179.59038" />
'''

MIDDLE_DARKER_STRIPE_ON_THE_CLIP = f'''        <rect
           style="fill:{DARKER_METAL_GREY};stroke:#2b2200;stroke-width:0;stroke-miterlimit:4;stroke-dasharray:none"
           id="rect3801-5"
           width="311.12698"
           height="12.121831"
           x="216.17265"
           y="149.2858" />
'''

UPPER_AND_SHORTEST_DARKER_STRIPE_ON_THE_CLIP = f'''        <rect
           style="fill:{DARKER_METAL_GREY};stroke:#2b2200;stroke-width:0;stroke-miterlimit:4;stroke-dasharray:none"
           id="rect3801-58"
           width="264.65994"
           height="12.121831"
           x="236.3757"
           y="118.98123" />
'''

CLIP_ENDS = '''      </g>
'''

DRAWING_ENDS = '''    </g>
  </g>
</svg>
'''

THE_WORD_CLIP_AS_SHAPES = [
    ("the big C, open to the right",
     "m 408.03854,264.85297 13.64063,3.44531 q -4.28906,16.80469 -15.46875,25.66406 -11.10938,8.78906 "
     "-27.21094,8.78906 -16.66406,0 -27.14062,-6.75 -10.40625,-6.82031 -15.89063,-19.6875 "
     "-5.41406,-12.86718 -5.41406,-27.63281 0,-16.10156 6.11719,-28.05469 6.1875,-12.02343 "
     "17.50781,-18.21093 11.39062,-6.25782 25.03125,-6.25782 15.46875,0 26.01562,7.875 10.54688,7.875 "
     "14.69532,22.14844 l -13.42969,3.16406 q -3.58594,-11.25 -10.40625,-16.38281 -6.82031,-5.13281 "
     "-17.15625,-5.13281 -11.88281,0 -19.89844,5.69531 -7.94531,5.69531 -11.17969,15.32813 "
     "-3.23437,9.5625 -3.23437,19.75781 0,13.14844 3.79687,22.99219 3.86719,9.77343 11.95313,14.625 "
     "8.08594,4.85156 17.50781,4.85156 11.46094,0 19.40625,-6.60938 7.94531,-6.60937 "
     "10.75781,-19.61718 z"),
    ("the stem of the small l",
     "m 28.54688,36.14062 V 197.91547 h 12.65625 v 103.07812 z"),
    ("the dot of the small i",
     "m 32.34375,-88.52344 v -14.55468 h 12.65625 v 14.55468 z"),
    ("the stem of the small i",
     "m 0,88.52344 v -74.67187 h 12.65625 v 74.67187 z"),
    ("the small p: its outer edge with the long stem",
     "m 31.92187,28.61719 V 226.32172 h 11.53125 v 9.70312 q 4.07813,-5.69531 9.21094,-8.50781 "
     "5.13281,-2.88281 12.44531,-2.88281 9.5625,0 16.875,4.92187 7.3125,4.92188 11.03907,13.92188 "
     "3.72656,8.92968 3.72656,19.61718 0,11.46094 -4.14844,20.67188 -4.07812,9.14062 -11.95312,14.0625 "
     "-7.80469,4.85156 -16.45313,4.85156 -6.32812,0 -11.39062,-2.67187 -4.99219,-2.67188 "
     "-8.22657,-6.75 v 36.35156 z"),
    ("the small p: the opening in its bowl",
     "m 11.46094,-65.53125 q 0,14.41406 5.83594,21.30469 5.83594,6.89062 14.13281,6.89062 8.4375,0 "
     "14.41406,-7.10156 6.04688,-7.17188 6.04688,-22.14844 0,-14.27344 -5.90625,-21.375 "
     "-5.83594,-7.10156 -13.99219,-7.10156 -8.08594,0 -14.34375,7.59375 -6.1875,7.52344 "
     "-6.1875,21.9375 z"),
]

THE_DIGIT_4_AS_SHAPES = [
    ("the digit 4: its outer edge",
     "M 453.91745,480.99359 V 456.3139 H 409.1987 v -11.60156 l 47.03906,-66.79687 h 10.33594 v "
     "66.79687 h 13.92187 V 456.3139 H 466.5737 v 24.67969 z"),
    ("the digit 4: the triangular opening",
     "m 0,-36.28125 v -46.47656 l -32.27344,46.47656 z"),
]

THE_WORD_MONI_AS_SHAPES = [
    ("the big M",
     "M 302.04245,660.99359 V 557.91547 h 20.53125 l 24.39844,72.98437 q 3.375,10.19531 "
     "4.92187,15.25781 1.75781,-5.625 5.48438,-16.52343 l 24.67968,-71.71875 h 18.35157 V 660.99359 H "
     "387.2612 v -86.27344 l -29.95313,86.27344 h -12.30468 l -29.8125,-87.75 v 87.75 z"),
    ("the small o: its outer edge",
     "m 114.04687,-37.33594 q 0,-20.74218 11.53125,-30.72656 9.63282,-8.29687 23.48438,-8.29687 "
     "15.39844,0 25.17187,10.125 9.77344,10.05468 9.77344,27.84375 0,14.41406 -4.35937,22.71093 "
     "-4.28907,8.22657 -12.58594,12.79688 -8.22656,4.57031 -18,4.57031 -15.67969,0 -25.38281,-10.05469 "
     "-9.63282,-10.05468 -9.63282,-28.96875 z"),
    ("the small o: its opening",
     "m 13.00782,0 q 0,14.34375 6.25781,21.51563 6.25781,7.10156 15.75,7.10156 9.42187,0 "
     "15.67969,-7.17187 6.25781,-7.17188 6.25781,-21.86719 0,-13.85156 -6.32813,-20.95313 "
     "-6.25781,-7.17187 -15.60937,-7.17187 -9.49219,0 -15.75,7.10156 -6.25781,7.10156 "
     "-6.25781,21.44531 z"),
    ("the small n",
     "m 71.78906,37.33594 v -74.67187 h 11.39062 v 10.61718 q 8.22657,-12.30468 23.76563,-12.30468 "
     "6.75,0 12.375,2.46093 5.69531,2.39063 8.50781,6.32813 2.8125,3.9375 3.9375,9.35156 "
     "0.70313,3.51563 0.70313,12.30469 v 45.91406 h -12.65625 v -45.42187 q 0,-7.73438 "
     "-1.47657,-11.53125 -1.47656,-3.86719 -5.27343,-6.11719 -3.72657,-2.32031 -8.78907,-2.32031 "
     "-8.08593,0 -13.99218,5.13281 -5.83594,5.13281 -5.83594,19.47656 v 40.78125 z"),
    ("the dot of the small i",
     "m 80.15625,-88.52344 v -14.55468 h 12.65625 v 14.55468 z"),
    ("the stem of the small i",
     "m 0,88.52344 v -74.67187 h 12.65625 v 74.67187 z"),
]


def clipboard_with_the_name_on_its_paper(writing):
    return "".join([
        CLIPBOARD_A_GOLDEN_BROWN_BOARD_HIGHER_THAN_WIDE_LEANING_TO_THE_RIGHT,
        SHADOW_OF_THE_PAPER_A_LITTLE_TO_THE_LOWER_RIGHT,
        WHITE_SHEET_OF_PAPER_ON_THE_BOARD_LEANING_A_LITTLE_MORE,
        writing,
        SHADOW_OF_THE_METAL_CLIP_A_LITTLE_TO_THE_LOWER_RIGHT,
        METAL_CLIP_AT_THE_TOP_THAT_HOLDS_THE_PAPER,
        LOWEST_AND_LONGEST_DARKER_STRIPE_ON_THE_CLIP,
        MIDDLE_DARKER_STRIPE_ON_THE_CLIP,
        UPPER_AND_SHORTEST_DARKER_STRIPE_ON_THE_CLIP,
        CLIP_ENDS,
    ])

ORIGINAL_DRAWING_ON_AN_A4_PAGE = "".join([
    SVG_STARTS,
    A4_PAGE,
    SOFT_BLURS_FOR_THE_THREE_SHADOWS,
    INKSCAPE_NOTES_ABOUT_THE_WINDOW_AND_THE_EXPORT,
    SHADOW_OF_THE_BOARD_A_LITTLE_TO_THE_LOWER_RIGHT,
    LEFTOVER_EMPTY_TEXT_THAT_NOBODY_SEES,
    clipboard_with_the_name_on_its_paper(THE_NAME_CLIP_4_MONI_WRITTEN_ON_THE_PAPER_IN_THREE_CENTRED_LINES),
    DRAWING_ENDS,
])

LEFT_EDGE_OF_THE_DRAWING_WITH_ITS_SHADOW = 15.8384
UPPER_EDGE_OF_THE_DRAWING_WITH_ITS_SHADOW = 78.0381
WIDTH_OF_THE_DRAWING_WITH_ITS_SHADOW = 723.917
HEIGHT_OF_THE_DRAWING_WITH_ITS_SHADOW = 914.835


def square_page_as_high_as_the_drawing_with_the_drawing_in_the_middle():
    left = LEFT_EDGE_OF_THE_DRAWING_WITH_ITS_SHADOW - (HEIGHT_OF_THE_DRAWING_WITH_ITS_SHADOW - WIDTH_OF_THE_DRAWING_WITH_ITS_SHADOW) / 2
    side = HEIGHT_OF_THE_DRAWING_WITH_ITS_SHADOW
    return f'''   width="{side}"
   height="{side}"
   viewBox="{left:.4f} {UPPER_EDGE_OF_THE_DRAWING_WITH_ITS_SHADOW} {side} {side}"
'''


def the_name_as_shapes_that_need_no_font():
    lines = (THE_WORD_CLIP_AS_SHAPES, THE_DIGIT_4_AS_SHAPES, THE_WORD_MONI_AS_SHAPES)
    shapes = "".join(f'''        <path
           style="fill:{BLACK}"
           d="{path(line)}" />
''' for line in lines)
    return f'''      <g
         transform="matrix({TILT_OF_THE_WRITING_11_DEGREES},0,0)">
{shapes}      </g>
'''

def without_outlines_of_width_0_that_compose_would_draw_as_thin_lines(svg):
    return re.sub("stroke:#[0-9a-f]{6};stroke-width:0;", "stroke:none;", svg)


SQUARE_ICON = without_outlines_of_width_0_that_compose_would_draw_as_thin_lines("".join([
    SVG_STARTS,
    square_page_as_high_as_the_drawing_with_the_drawing_in_the_middle(),
    SOFT_BLURS_FOR_THE_THREE_SHADOWS,
    "  <g>\n    <g>\n",
    SHADOW_OF_THE_BOARD_A_LITTLE_TO_THE_LOWER_RIGHT,
    clipboard_with_the_name_on_its_paper(the_name_as_shapes_that_need_no_font()),
    DRAWING_ENDS,
]))

MAC_ICON_SIZES = (16, 32, 128, 256, 512)
WINDOWS_ICON_SIZE = 256
ABOUT_PICTURE_SIZE = 128


def run(*command):
    subprocess.run(command, check=True, stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL)


def picture_of(icon, size, target):
    run(INKSCAPE, icon, "--export-area-page", "-w", str(size), "-h", str(size), "-o", target)


def windows_icon_of(icon, workshop):
    picture = os.path.join(workshop, "windows.png")
    picture_of(icon, WINDOWS_ICON_SIZE, picture)
    with open(picture, "rb") as file:
        png = file.read()
    one_icon = struct.pack("<HHH", 0, 1, 1)
    size_256_is_written_as_0 = WINDOWS_ICON_SIZE % 256
    where_it_is = struct.pack("<BBBBHHII", size_256_is_written_as_0, size_256_is_written_as_0, 0, 0, 1, 32, len(png), 22)
    return one_icon + where_it_is + png


def mac_icon_of(icon, target, workshop):
    iconset = os.path.join(workshop, "Clip4Moni.iconset")
    os.makedirs(iconset)
    for size in MAC_ICON_SIZES:
        picture_of(icon, size, os.path.join(iconset, f"icon_{size}x{size}.png"))
        picture_of(icon, 2 * size, os.path.join(iconset, f"icon_{size}x{size}@2x.png"))
    run("iconutil", "-c", "icns", iconset, "-o", target)


def place_for(root, name):
    target = os.path.join(root, name)
    os.makedirs(os.path.dirname(target), exist_ok=True)
    print("writing " + name)
    return target


def write(root, name, content):
    target = place_for(root, name)
    with open(target, "wb") as file:
        file.write(content)
    return target


def draw_the_svg_files_and_make_the_icons_from_them(root, drawing_only):
    write(root, "artwork/app_icon.svg", ORIGINAL_DRAWING_ON_AN_A4_PAGE.encode())
    write(root, ".idea/icon.svg", ORIGINAL_DRAWING_ON_AN_A4_PAGE.encode())
    icon = write(root, "src/jvmMain/composeResources/drawable/tray_icon.svg", SQUARE_ICON.encode())
    if drawing_only:
        return
    with tempfile.TemporaryDirectory() as workshop:
        mac_icon_of(icon, place_for(root, "artwork/Clip4Moni.icns"), workshop)
        write(root, "artwork/Clip4Moni.ico", windows_icon_of(icon, workshop))
    picture_of(icon, ABOUT_PICTURE_SIZE, place_for(root, "src/jvmMain/resources/com/thomaskuenneth/clip4moni/graphics/logo.png"))


arguments = sys.argv[1:]
drawing_only = "--drawing-only" in arguments
target_directories = [argument for argument in arguments if argument != "--drawing-only"]
draw_the_svg_files_and_make_the_icons_from_them(target_directories[0] if target_directories else ROOT, drawing_only)
