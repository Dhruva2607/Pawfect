"""
Re-point demo pet photos at curated, correctly-matching images.

Why this exists
---------------
The demo dataset used to pick photos by rotating one species-wide pool, so a
pet's picture often showed a different breed or size (a 72 lb Labrador with a
Yorkie's photo, an "Australian Cattle Dog" that was a floral painting).

`app/scripts/pet_photo_pool.py` now holds a curated pool where every image was
checked against its breed and size, and `seed_demo_data.py` uses it. This
script applies just the photo change to a database that is already seeded, so
you do NOT have to re-seed, re-embed, or lose any chats / applications.

It changes exactly two fields per pet, and only on demo pets it recognises:

    photo_url            -> the curated image
    photo_attribution    -> licence credit for that image

Nothing else is touched. `photo_url` is not part of the embedding inputs, so no
re-embedding is needed and search results are unchanged.

Usage
-----
    # 1. See what would change, change nothing
    python -m app.scripts.refresh_pet_photos --dry-run

    # 2. Apply the update
    python -m app.scripts.refresh_pet_photos

    # 3. (optional) print the licence credits
    #    (the committed list lives in assets/pet_photos/ATTRIBUTIONS.md)
    python -m app.scripts.refresh_pet_photos --attributions

    # 4. (optional) list the candidate images in the pool
    python -m app.scripts.refresh_pet_photos --list-candidates

Safe to run repeatedly: it is idempotent and only writes when something
actually differs.
"""

from __future__ import annotations

import argparse
import logging
import sys
from typing import Any, Dict, List, Optional

from app.database.connection import get_sync_db
from app.scripts.pet_photo_pool import (
    PHOTO_POOL,
    all_attributions,
    assign_photos,
    attribution_for,
)

logger = logging.getLogger("refresh_pet_photos")
logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")


def _build_plan(pets: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
    """Work out the new photo for every pet, without touching the database."""
    assigned = assign_photos(pets)
    changes: List[Dict[str, Any]] = []
    for pet in pets:
        photo = assigned.get(str(pet["_id"]))
        if photo is None:
            continue
        wanted_url = photo["url"]
        wanted_credit = attribution_for(photo)
        if pet.get("photo_url") == wanted_url and pet.get("photo_attribution") == wanted_credit:
            continue
        changes.append({
            "_id": pet["_id"],
            "name": pet.get("name"),
            "species": pet.get("species"),
            "size": pet.get("size"),
            "breed": pet.get("breed"),
            "old_url": pet.get("photo_url"),
            "new_url": wanted_url,
            "new_credit": wanted_credit,
        })
    return changes


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(
        description="Re-point demo pet photos at curated breed/size-matched images."
    )
    parser.add_argument("--dry-run", action="store_true",
                        help="Show what would change without writing anything.")
    parser.add_argument("--attributions", action="store_true",
                        help="Print the licence credit line for every image in the pool.")
    parser.add_argument("--list-candidates", action="store_true",
                        help="List every curated image, grouped by species and size.")
    parser.add_argument("--limit", type=int, default=0,
                        help="Only process the first N pets (0 = all).")
    args = parser.parse_args(argv)

    if args.attributions:
        for line in all_attributions():
            print(f"  - {line}")
        return 0

    if args.list_candidates:
        for (species, size) in sorted(PHOTO_POOL):
            print(f"\n{species} / {size}")
            for photo in PHOTO_POOL[(species, size)]:
                print(f"  {photo['breed']:34} {photo['license']:14} {photo['title'][:52]}")
        return 0

    db = get_sync_db()
    query: Dict[str, Any] = {"shelter_id": {"$ne": None}}
    cursor = db["pets"].find(query, {
        "_id": 1, "name": 1, "species": 1, "size": 1, "breed": 1,
        "photo_url": 1, "photo_attribution": 1,
    })
    pets = list(cursor)
    if args.limit:
        pets = pets[: args.limit]

    if not pets:
        print("No pets found. Seed the demo dataset first:")
        print("    python -m app.scripts.seed_demo_data --reset-demo --yes")
        return 1

    changes = _build_plan(pets)

    print(f"pets scanned:   {len(pets)}")
    print(f"photos to set:  {len(changes)}")
    print(f"already correct:{len(pets) - len(changes)}")

    if not changes:
        print("\nNothing to do - every pet already has a matching photo.")
        return 0

    print("\n=== sample of changes ===")
    for c in changes[:15]:
        print(f"  {c['name']:<12} {c['species']:<4} {c['size']:<7} {str(c['breed'])[:26]:<28}")

    if args.dry_run:
        print(f"\nDry run - nothing written. Re-run without --dry-run to apply "
              f"{len(changes)} changes.")
        return 0

    written = 0
    for c in changes:
        db["pets"].update_one(
            {"_id": c["_id"]},
            {"$set": {"photo_url": c["new_url"], "photo_attribution": c["new_credit"]}},
        )
        written += 1

    print(f"\nUpdated {written} pets.")
    print("No embeddings were regenerated: photo_url is not part of the")
    print("embedding inputs, so match results are unchanged.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
