import sys
from pathlib import Path

import qrcode

ROOT = Path(__file__).resolve().parents[2]


def main():
    if len(sys.argv) != 2:
        sys.exit("Folosire: python3 tools/beta/make_qr.py https://domeniul-vostru/streets-of-sibiu/")
    image = qrcode.make(sys.argv[1], box_size=12, border=2)
    for target in [ROOT / "beta-site" / "images" / "qr.png", ROOT / "presentation" / "figures" / "qr_beta.png"]:
        target.parent.mkdir(parents=True, exist_ok=True)
        image.save(target)
        print("scris", target)


if __name__ == "__main__":
    main()
