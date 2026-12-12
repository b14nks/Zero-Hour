# Build the bundled index with python places.py path/to/US.zip
# Adapted from https://download.geonames.org/export/zip/US.zip
# GeoNames CC BY 4.0 https://creativecommons.org/licenses/by/4.0/
import collections, re, sys, unicodedata, zipfile
from pathlib import Path

def key(name):
    name = unicodedata.normalize('NFD', name.lower())
    return re.sub('[^a-z0-9]', '', name)

states = {}
cities = collections.defaultdict(list)
entries = {}
with zipfile.ZipFile(sys.argv[1]) as archive:
    for line in archive.read('US.txt').decode().splitlines():
        parts = line.split('\t')
        code, city, state, abbr = parts[1:5]
        if not abbr or abbr == 'MH' or not re.fullmatch('[0-9]{5}', code):
            continue
        point = float(parts[9]), float(parts[10])
        label = city + ', ' + abbr
        states[key(state)] = abbr.lower()
        entries[code] = (label, *point)
        cities[key(city) + abbr.lower()].append((label, *point))

for name, rows in cities.items():
    # Median ZIP center avoids outliers from individual postal facilities.
    entries[name] = tuple(sorted(col)[len(rows)//2] for col in zip(*rows))

assert len(states) == 51 and len(entries) > 60000
path = Path('res/raw/places.txt')
path.parent.mkdir(exist_ok=True)
with path.open('w', encoding='utf8', newline='\n') as out:
    for name in sorted(states, key=lambda x: (-len(x), x)):
        out.write(f'@{name} {states[name]}\n')
    for name, (label, lat, lon) in sorted(entries.items()):
        out.write(f'{name}\t{label}\t{lat:.2f}\t{lon:.2f}\n')
print(len(entries)-len(cities), 'ZIP codes and', len(cities), 'city/state pairs')
