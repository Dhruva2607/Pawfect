"""
Regression tests for demo pet photos.

The original seed rotated one species-wide photo pool, so a 72 lb Labrador could
be shown a Yorkie's photo and an "Australian Cattle Dog" could be a floral
painting. These tests pin the guarantee that a pet's photo matches its size and
species, and that a breed with several photos does not show one image to every
pet.
"""

from app.scripts.pet_photo_pool import (
    BREED_ALIASES,
    PHOTO_POOL,
    all_attributions,
    assign_photos,
    attribution_for,
    photo_for,
    photos_for,
)


def _index():
    """url -> (breed, species, size)"""
    out = {}
    for (species, size), photos in PHOTO_POOL.items():
        for p in photos:
            out[p["url"]] = (p["breed"], species, size)
    return out


def test_every_bucket_has_photos():
    for key in (("dog", "small"), ("dog", "medium"), ("dog", "large"),
                ("cat", "small"), ("cat", "medium"), ("cat", "large")):
        assert photos_for(*key), f"no photos curated for {key}"


def test_photos_live_in_their_own_size_bucket():
    """A photo filed under 'large' must not be reachable from a 'small' pet."""
    for (species, size), photos in PHOTO_POOL.items():
        for p in photos:
            chosen = photo_for(species, size, p["breed"])
            assert chosen is not None
            assert chosen["url"] in {q["url"] for q in photos}


def test_photo_matches_requested_size():
    index = _index()
    for species in ("dog", "cat"):
        for size in ("small", "medium", "large"):
            photo = photo_for(species, size, None)
            assert photo is not None, f"no fallback photo for {species}/{size}"
            _, p_species, p_size = index[photo["url"]]
            assert (p_species, p_size) == (species, size), (
                f"{species}/{size} was given a {p_species}/{p_size} photo"
            )


def test_exact_breed_preferred_over_bucket_fallback():
    photo = photo_for("dog", "large", "Labrador Retriever")
    assert photo is not None
    assert photo["breed"] == "Labrador Retriever"


def test_unknown_breed_falls_back_within_size():
    index = _index()
    photo = photo_for("dog", "large", "Kuvasz")
    assert photo is not None
    _, p_species, p_size = index[photo["url"]]
    assert (p_species, p_size) == ("dog", "large")


def test_breed_aliases_resolve_to_a_photo():
    for alias in BREED_ALIASES:
        photo = photo_for("dog", "small", alias) or photo_for("dog", "medium", alias) \
            or photo_for("dog", "large", alias) or photo_for("cat", "small", alias) \
            or photo_for("cat", "medium", alias) or photo_for("cat", "large", alias)
        assert photo is not None, f"alias {alias!r} resolved to no photo at all"


def test_corgi_alias_gets_an_actual_corgi_not_a_random_small_dog():
    """'Corgi (Pembroke Welsh)' is the catalogue's spelling."""
    photo = photo_for("dog", "small", "Corgi (Pembroke Welsh)")
    assert photo is not None
    assert "corgi" in photo["breed"].lower(), f"got {photo['breed']}"


def test_rotation_spreads_a_breeds_photos():
    """Four Bichon photos must not all collapse onto the first one."""
    titles = {
        photo_for("dog", "small", "Bichon Frise", index=i)["title"] for i in range(8)
    }
    assert len(titles) > 1, "every Bichon was given the same picture"


def test_assign_photos_matches_size_and_species():
    pets = [
        {"_id": "p1", "species": "dog", "size": "large", "breed": "Labrador Retriever"},
        {"_id": "p2", "species": "dog", "size": "small", "breed": "Pug"},
        {"_id": "p3", "species": "cat", "size": "large", "breed": "Maine Coon Mix"},
        {"_id": "p4", "species": "cat", "size": "small", "breed": "Siamese Mix"},
    ]
    index = _index()
    assigned = assign_photos(pets)

    assert len(assigned) == len(pets)
    for pet in pets:
        photo = assigned[pet["_id"]]
        _, p_species, p_size = index[photo["url"]]
        assert p_species == pet["species"], f"{pet['_id']} species mismatch"
        assert p_size == pet["size"], f"{pet['_id']} size mismatch"


def test_assign_photos_gives_every_pet_a_photo():
    pets = [
        {"_id": f"x{i}", "species": "dog", "size": "small", "breed": "Bichon Frise"}
        for i in range(7)
    ]
    assigned = assign_photos(pets)
    assert len(assigned) == 7
    assert all(photo for photo in assigned.values())


def test_attribution_names_the_licence_and_source():
    photo = photo_for("dog", "large", "Great Dane")
    credit = attribution_for(photo)
    assert "Wikimedia Commons" in credit
    assert photo["license"] in credit
    assert "https://commons.wikimedia.org/wiki/File:" in credit


def test_every_photo_has_a_licence():
    for (species, size), photos in PHOTO_POOL.items():
        for p in photos:
            assert p.get("license"), f"{p['title']} has no licence recorded"
            assert p.get("page", "").startswith("https://commons.wikimedia.org/")


def test_photos_are_bundled_not_fetched_remotely():
    """
    Photos ship with the app. A remote URL would make the demo depend on an
    external CDN that can rate-limit or go down mid-presentation.
    """
    for (species, size), photos in PHOTO_POOL.items():
        for p in photos:
            url = p["url"]
            assert url.startswith("/static/pet_photos/"), (
                f"{p['title']} still points at {url}; bundle the image instead"
            )


def test_every_referenced_photo_file_exists():
    from pathlib import Path

    assets = Path(__file__).resolve().parents[1] / "assets" / "pet_photos"
    missing = []
    for (species, size), photos in PHOTO_POOL.items():
        for p in photos:
            name = p["url"].rsplit("/", 1)[-1]
            if not (assets / name).is_file():
                missing.append(name)
    assert not missing, f"referenced but not on disk: {missing[:5]}"


def test_no_orphan_photo_files():
    """Every bundled file should be referenced, so the repo has no dead weight."""
    from pathlib import Path

    assets = Path(__file__).resolve().parents[1] / "assets" / "pet_photos"
    if not assets.is_dir():
        return
    referenced = {
        p["url"].rsplit("/", 1)[-1]
        for photos in PHOTO_POOL.values()
        for p in photos
    }
    on_disk = {f.name for f in assets.glob("*.jpg")}
    orphans = on_disk - referenced
    assert not orphans, f"bundled but unused: {sorted(orphans)[:5]}"


def test_all_attributions_are_unique_and_sorted():
    lines = all_attributions()
    assert lines == sorted(lines)
    assert len(lines) == len(set(lines))
    total = sum(len(v) for v in PHOTO_POOL.values())
    assert len(lines) <= total
