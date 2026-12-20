"""Makes the pilot's artwork from the official sources manifest.json names.

    python build.py <folder with the downloaded sources>

Only cropping, scaling and, for the cloud, cutting out: no picture is recoloured or retouched. The sources are large and are
not kept in the repository; each one's address and SHA-256 are in manifest.json, and a source that does not match stops
the build.
"""
import hashlib, json, subprocess, sys, tempfile
from pathlib import Path
from PIL import Image

Image.MAX_IMAGE_PIXELS = None
here, sources = Path(__file__).parent, Path(sys.argv[1])
manifest = json.loads((here / 'manifest.json').read_text(encoding='utf8'))
checked = set()


def source(name):
    path, wanted = sources / name, manifest['sources'][name]['sha256']
    if name not in checked:
        digest = hashlib.file_digest(path.open('rb'), 'sha256').hexdigest()
        if digest != wanted:
            sys.exit(f'{name}: {digest} is not the recorded {wanted}')
        checked.add(name)
    return path


for art in manifest['art']:
    path = source(art['source'])
    if 'at' in art:
        frame = Path(tempfile.mkdtemp()) / 'frame.png'
        subprocess.run(['ffmpeg', '-nostdin', '-v', 'error', '-ss', str(art['at']), '-i', path, '-frames:v', '1', frame], check=True)
        path = frame
    image = Image.open(path).convert('RGB')
    if 'crop' in art:
        image = image.crop(art['crop'])
    if image.width > art['width']:
        image = image.resize((art['width'], round(image.height * art['width'] / image.width)), Image.LANCZOS)
    out = here / 'art' / art['file']
    out.parent.mkdir(exist_ok=True)
    if 'cutout' in art:  # a cloud against blue sky: the sky has far less red in it
        low, high = art['cutout']
        image.putalpha(image.getchannel('R').point(lambda v: max(0, min(255, round((v - low) * 255 / (high - low))))))
        image.save(out, quality=88, method=6)
    elif 'avif' in art:  # AVIF for every current browser, WebP for the rest
        image.save(out, quality=72, method=6)
        image.save(out.with_suffix('.avif'), quality=art['avif'], speed=3)
        print(out.with_suffix('.avif').name, out.with_suffix('.avif').stat().st_size // 1024, 'KB')
    else:
        image.save(out, quality=90, optimize=True, subsampling=0)
    print(art['file'], image.size, out.stat().st_size // 1024, 'KB')
