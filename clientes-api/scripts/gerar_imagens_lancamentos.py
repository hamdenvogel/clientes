"""Baixa fotos reais de comida (Unsplash) para seed dos lançamentos — sem texto/overlay."""
from pathlib import Path
import ssl
import urllib.request

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/seed/padaria"
OUT.mkdir(parents=True, exist_ok=True)

ITEMS = [
    ("bem-casado", "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=800&h=800&q=80"),
    ("torta-frango", "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pizza-calabresa", "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pao-batata", "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=800&h=800&q=80"),
    ("esfirra-carne", "https://images.unsplash.com/photo-1601050690597-df0568f70950?auto=format&fit=crop&w=800&h=800&q=80"),
    ("risole-camarao", "https://images.unsplash.com/photo-1559847844-5315695dadae?auto=format&fit=crop&w=800&h=800&q=80"),
    ("bolo-fuba", "https://images.unsplash.com/photo-1464349095431-e9a21285b5f3?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pudim-leite", "https://images.unsplash.com/photo-1488477181946-6428a0291777?auto=format&fit=crop&w=800&h=800&q=80"),
    ("cappuccino", "https://images.unsplash.com/photo-1572442388796-11668a67e53d?auto=format&fit=crop&w=800&h=800&q=80"),
    ("sanduiche-natural", "https://images.unsplash.com/photo-1528735602780-2552fd46c7af?auto=format&fit=crop&w=800&h=800&q=80"),
    ("quibe", "https://images.unsplash.com/photo-1603360946369-dc9bb6258143?auto=format&fit=crop&w=800&h=800&q=80"),
    ("folhado-frango", "https://images.unsplash.com/photo-1555507036-ab1f4038808a?auto=format&fit=crop&w=800&h=800&q=80"),
    ("torta-limao", "https://images.unsplash.com/photo-1519915028121-7d3463d20b13?auto=format&fit=crop&w=800&h=800&q=80"),
    ("pao-sirio", "https://images.unsplash.com/photo-1549931319-a545dcf3bc73?auto=format&fit=crop&w=800&h=800&q=80"),
    ("mini-pizza-mussarela", "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=800&h=800&q=80"),
    ("cookie-chocolate", "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?auto=format&fit=crop&w=800&h=800&q=80"),
    ("suco-laranja", "https://images.unsplash.com/photo-1621506289937-a8e4df240d0b?auto=format&fit=crop&w=800&h=800&q=80"),
    ("empada-palmito", "https://images.unsplash.com/photo-1626700051175-6818013e1d4f?auto=format&fit=crop&w=800&h=800&q=80"),
    ("chouquette", "https://images.unsplash.com/photo-1509365465985-25d11c17e812?auto=format&fit=crop&w=800&h=800&q=80"),
    ("focaccia", "https://images.unsplash.com/photo-1549931319-a545dcf3bc73?auto=format&fit=crop&w=800&h=800&q=80"),
]


def main() -> None:
    ctx = ssl.create_default_context()
    opener = urllib.request.build_opener(urllib.request.HTTPSHandler(context=ctx))
    opener.addheaders = [("User-Agent", "Mozilla/5.0 (padaria-seed)")]
    urllib.request.install_opener(opener)

    ok = 0
    for prefix, url in ITEMS:
        dest = OUT / f"{prefix}-1.jpg"
        try:
            urllib.request.urlretrieve(url, dest)
            size = dest.stat().st_size
            if size < 5000:
                raise RuntimeError(f"arquivo muito pequeno: {size}")
            print(f"OK {dest.name} ({size // 1024} KB)")
            ok += 1
        except Exception as exc:
            print(f"FAIL {prefix}: {exc}")
    print(f"done {ok}/{len(ITEMS)}")


if __name__ == "__main__":
    main()
