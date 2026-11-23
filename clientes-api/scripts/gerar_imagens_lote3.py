"""Baixa fotos do 3º lote de lançamentos da padaria."""
from pathlib import Path
import ssl
import urllib.request

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/seed/padaria"
OUT.mkdir(parents=True, exist_ok=True)

ITEMS = [
    ("mousse-maracuja", "https://images.unsplash.com/photo-1488477181946-6428a0291777?auto=format&fit=crop&w=800&h=800&q=80"),
    ("torta-holandesa", "https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=800&h=800&q=80"),
    ("eclair-chocolate", "https://images.unsplash.com/photo-1608198093002-ad4e505484ba?auto=format&fit=crop&w=800&h=800&q=80"),
    ("canele", "https://images.unsplash.com/photo-1509365465985-25d11c17e812?auto=format&fit=crop&w=800&h=800&q=80"),
    ("beijinho", "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pao-alho", "https://images.unsplash.com/photo-1549931319-a545dcf3bc73?auto=format&fit=crop&w=800&h=800&q=80"),
    ("ciabatta", "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=800&h=800&q=80"),
    ("quiche-lorraine", "https://images.unsplash.com/photo-1608039829572-78524f79c4c7?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pastel-pizza", "https://images.unsplash.com/photo-1601050690597-df0568f70950?auto=format&fit=crop&w=800&h=800&q=80"),
    ("hot-dog-gourmet", "https://images.unsplash.com/photo-1612392166886-ee8475b03af2?auto=format&fit=crop&w=800&h=800&q=80"),
    ("milkshake-chocolate", "https://images.unsplash.com/photo-1572490122747-3968b75cc699?auto=format&fit=crop&w=800&h=800&q=80"),
    ("smoothie-morango", "https://images.unsplash.com/photo-1553530666-ba11a7da3888?auto=format&fit=crop&w=800&h=800&q=80"),
    ("cafe-com-leite", "https://images.unsplash.com/photo-1572442388796-11668a67e53d?auto=format&fit=crop&w=800&h=800&q=80"),
    ("panqueca", "https://images.unsplash.com/photo-1567620905732-2d1ec7ab7445?auto=format&fit=crop&w=800&h=800&q=80"),
    ("rocambole-doce-leite", "https://images.unsplash.com/photo-1464349095431-e9a21285b5f3?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pao-hamburguer", "https://images.unsplash.com/photo-1586444248902-2f64eddc13df?auto=format&fit=crop&w=800&h=800&q=80"),
    ("torrada-abacate", "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?auto=format&fit=crop&w=800&h=800&q=80"),
    ("bombom-uva", "https://images.unsplash.com/photo-1481391319762-47dff72954d9?auto=format&fit=crop&w=800&h=800&q=80"),
]

FALLBACKS = {
    "mousse-maracuja": "https://images.unsplash.com/photo-1519915028121-7d3463d20b13?auto=format&fit=crop&w=800&h=800&q=80",
    "torta-holandesa": "https://images.unsplash.com/photo-1533134242443-d4fd215305ad?auto=format&fit=crop&w=800&h=800&q=80",
    "eclair-chocolate": "https://images.unsplash.com/photo-1555507036-ab1f4038808a?auto=format&fit=crop&w=800&h=800&q=80",
    "hot-dog-gourmet": "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?auto=format&fit=crop&w=800&h=800&q=80",
    "milkshake-chocolate": "https://images.unsplash.com/photo-1542990253-0d0f5be5f0ed?auto=format&fit=crop&w=800&h=800&q=80",
    "smoothie-morango": "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?auto=format&fit=crop&w=800&h=800&q=80",
    "panqueca": "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=800&h=800&q=80",
    "rocambole-doce-leite": "https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=800&h=800&q=80",
    "bombom-uva": "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=800&h=800&q=80",
    "beijinho": "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?auto=format&fit=crop&w=800&h=800&q=80",
    "quiche-lorraine": "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?auto=format&fit=crop&w=800&h=800&q=80",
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
    opener.addheaders = [("User-Agent", "Mozilla/5.0 (padaria-seed-lote3)")]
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
