"""Writes the keep wand item texture (16x16 PNG) and an optional scaled-up preview. No dependencies."""
import struct
import sys
import zlib

PALETTE = {
    '.': (0, 0, 0, 0),
    'K': (43, 29, 14, 255),     # handle outline
    'w': (110, 72, 36, 255),    # wood
    'W': (168, 117, 62, 255),   # wood highlight
    'g': (242, 201, 76, 255),   # gold
    'G': (176, 128, 40, 255),   # gold shade
    'O': (14, 66, 34, 255),     # gem outline
    'E': (30, 138, 67, 255),    # gem shade
    'e': (63, 209, 107, 255),   # gem
    'L': (205, 255, 220, 255),  # gem shine
}

SPRITE = [
    "..........OOOO..",
    ".........OeeLLO.",
    "........OeeeeLeO",
    "........OEeeeeeO",
    "........OEEeeeEO",
    ".........OEEEEO.",
    "........gGOOOO..",
    ".......gGg......",
    "......KwWG......",
    ".....KwWK.......",
    "....KwWK........",
    "...KwWK.........",
    "..KwWK..........",
    ".KwWK...........",
    ".KKK............",
    "................",
]


def png(rows, scale):
    raw = b''.join(
        b'\x00' + b''.join(bytes(PALETTE[c]) * scale for c in row)
        for row in rows for _ in range(scale))
    size = len(rows[0]) * scale

    def chunk(kind, data):
        return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))

    return (b'\x89PNG\r\n\x1a\n'
            + chunk(b'IHDR', struct.pack('>IIBBBBB', size, size, 8, 6, 0, 0, 0))
            + chunk(b'IDAT', zlib.compress(raw, 9))
            + chunk(b'IEND', b''))


if __name__ == '__main__':
    assert len(SPRITE) == 16 and all(len(r) == 16 for r in SPRITE)
    with open(sys.argv[1], 'wb') as f:
        f.write(png(SPRITE, 1))
    if len(sys.argv) > 2:
        with open(sys.argv[2], 'wb') as f:
            f.write(png(SPRITE, 16))
