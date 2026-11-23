"""Baixa fotos do 4º lote de lançamentos da padaria."""
from pathlib import Path
import ssl
import urllib.request

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/seed/padaria"
OUT.mkdir(parents=True, exist_ok=True)

ITEMS = [
    ("pave-chocolate", "https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=800&h=800&q=80"),
    ("torta-banana", "https://images.unsplash.com/photo-1464349095431-e9a21285b5f3?auto=format&fit=crop&w=800&h=800&q=80"),
    ("macaron", "https://images.unsplash.com/photo-1569864358642-9d1684040f43?auto=format&fit=crop&w=800&h=800&q=80"),
    ("palmier", "https://images.unsplash.com/photo-1555507036-ab1f4038808a?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pretzel", "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pao-centeio", "https://images.unsplash.com/photo-1549931319-a545dcf3bc73?auto=format&fit=crop&w=800&h=800&q=80"),
    ("esfirra-queijo", "https://images.unsplash.com/photo-1601050690597-df0568f70950?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pastel-palmito", "https://images.unsplash.com/photo-1608039829572-78524f79c4c7?auto=format&fit=crop&w=800&h=800&q=80"),
    ("salgado-assado", "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?auto=format&fit=crop&w=800&h=800&q=80"),
    ("waffle", "https://images.unsplash.com/photo-1562376552-0d160a2f238d?auto=format&fit=crop&w=800&h=800&q=80"),
    ("crepe-doce", "https://images.unsplash.com/photo-1519676867240-f03562e64548?auto=format&fit=crop&w=800&h=800&q=80"),
    ("vitamina-banana", "https://images.unsplash.com/photo-1553530666-ba11a7da3888?auto=format&fit=crop&w=800&h=800&q=80"),
    ("agua-coco", "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pizza-marguerita", "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=800&h=800&q=80"),
    ("bolo-pote", "https://images.unsplash.com/photo-1488477181946-6428a0291777?auto=format&fit=crop&w=800&h=800&q=80"),
]

FALLBACKS = {
    "macaron": "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?auto=format&fit=crop&w=800&h=800&q=80",
    "waffle": "https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?auto=format&fit=crop&w=800&h=800&q=80",
    "crepe-doce": "https://images.unsplash.com/photo-1551024506-0bccd828d307?auto=format&fit=crop&w=800&h=800&q=80",
    "vitamina-banana": "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?auto=format&fit=crop&w=800&h=800&q=80",
    "bolo-pote": "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=800&h=800&q=80",
    "pretzel": "https://images.unsplash.com/photo-1586444248902-2f64eddc13df?auto=format&fit=crop&w=800&h=800&q=80",
}


def download(url: str, dest: Path) -> int:
    urllib.request.urlretrieve(url, dest)
    size = dest.stat().st_size
    if size < 5000:
        raise RuntimeError(f"arquivo muito pequeno: {size}")
    return size


def main() -> None:
    ctx = ssl.create_default_context()
    opener = urllib.request.build_opener(urllib.request.HTTPSHandler(context=ctx))
    opener.addheaders = [("User-Agent", "Mozilla/5.0 (padaria-seed-lote4)")]
    urllib.request.install_opener(opener)

    ok = 0
    for prefix, url in ITEMS:
        dest = OUT / f"{prefix}-1.jpg"
        try:
            size = download(url, dest)
            print(f"OK {dest.name} ({size // 1024} KB)")
            ok += 1
        except Exception as exc:
            fb = FALLBACKS.get(prefix)
            if not fb:
                print(f"FAIL {prefix}: {exc}")
                continue
            try:
                size = download(fb, dest)
                print(f"OK {dest.name} via fallback ({size // 1024} KB)")
                ok += 1
            except Exception as exc2:
                print(f"FAIL {prefix}: {exc2}")
    print(f"done {ok}/{len(ITEMS)}")


if __name__ == "__main__":
    main()
