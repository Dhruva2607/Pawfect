"""
Curated, licence-clean pet photos for the demo dataset.

Why this file exists
--------------------
The demo seed used to pick photos by rotating one species-wide pool
(`photo_pool[i % len(pool)]`), which produced two kinds of nonsense:

  * size was ignored, so a 72 lb Labrador could be shown a Yorkie puppy
  * the old pool held mislabelled images -- a floral painting captioned
    'Australian Cattle Dog', a Corgi captioned 'Siberian Husky'

Every entry below was chosen by looking at the image and confirming it
shows the stated breed. Pets are assigned through
`photo_for(species, size, breed)`, so photo, breed and size agree.

Breeds that appear many times in the catalogue have several photos so the
list does not repeat one picture a dozen times; `assign_photos()` spreads
them across that breed's pets.

Images are bundled in `backend/assets/pet_photos/` and served by FastAPI at
`/static/pet_photos/<file>`, so the demo has no external image dependency and
cannot be broken by a CDN outage or rate limit. They were originally downloaded
from Wikimedia Commons under free licences (CC BY / CC BY-SA / CC0 / public
domain); `attribution_for()` renders the credit line those licences require and
`all_attributions()` renders the full list for a README or an about screen.

Inspect the pool with:

    python -m app.scripts.refresh_pet_photos --list-candidates
"""

from __future__ import annotations

from collections import defaultdict
from typing import Dict, List, Optional, Tuple

SIZES = ("small", "medium", "large")

# The catalogue spells a few breeds differently from the label stored on the
# photo. Resolving them keeps `photo_for()` on the exact-breed path instead
# of falling back to a random photo from the same size bucket.
BREED_ALIASES: Dict[str, str] = {
    "corgi (pembroke welsh)": "Pembroke Welsh Corgi",
    "pembroke welsh corgi": "Pembroke Welsh Corgi",
    "dachshund (miniature)": "Dachshund",
    "miniature dachshund": "Dachshund",
    "chihuahua mix": "Chihuahua",
    "boxer mix": "Boxer",
    "indian pariah (indie)": "Indian Pariah (Indie)",
    "indian pariah dog": "Indian Pariah (Indie)",
    "indian billi (domestic shorthair)": "Indian Billi (Domestic Shorthair)",
    "domestic shorthair": "Indian Billi (Domestic Shorthair)",
    "bombay mix": "Bombay Mix",
    "bombay cat": "Bombay Mix",
    "siamese mix": "Siamese Mix",
    "siamese": "Siamese Mix",
    "persian mix": "Persian Mix",
    "persian": "Persian Mix",
    "bengal mix": "Bengal Mix",
    "bengal": "Bengal Mix",
    "russian blue mix": "Russian Blue Mix",
    "russian blue": "Russian Blue Mix",
    "maine coon mix": "Maine Coon Mix",
    "maine coon": "Maine Coon Mix",
    "ginger tabby mix": "Ginger Tabby Mix",
    "tabby shorthair": "Tabby Shorthair",
}

PHOTO_POOL: Dict[Tuple[str, str], List[Dict[str, str]]] = {
    ("cat", "large"): [
        {
            "breed": "Maine Coon Mix",
            "url": "/static/pet_photos/Halley_the_cat_1.jpg",
            "title": "Halley the cat 1.jpg",
            "license": "CC BY 2.5",
            "page": "https://commons.wikimedia.org/wiki/File:Halley_the_cat_1.jpg",
        },
        {
            "breed": "Maine Coon Mix",
            "url": "/static/pet_photos/Halley_the_cat_2.jpg",
            "title": "Halley the cat 2.jpg",
            "license": "CC BY 2.5",
            "page": "https://commons.wikimedia.org/wiki/File:Halley_the_cat_2.jpg",
        },
        {
            "breed": "Ragdoll",
            "url": "/static/pet_photos/Ragdoll_Kater__drei_Jahre_alt__RAG_n_21_seal_tabby_colourpoi.jpg",
            "title": "Ragdoll Kater, drei Jahre alt, RAG n 21 seal-tabby-colourpoint, Januar 2015.JPG",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Ragdoll_Kater,_drei_Jahre_alt,_RAG_n_21_seal-tabby-colourpoint,_Januar_2015.JPG",
        },
        {
            "breed": "British Shorthair",
            "url": "/static/pet_photos/British_Shorthair__Female__18_months_old.jpg",
            "title": "British Shorthair. Female. 18 months old.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:British_Shorthair._Female._18_months_old.jpg",
        },
        {
            "breed": "Ginger Tabby Mix",
            "url": "/static/pet_photos/OrangeCat_hair.jpg",
            "title": "OrangeCat hair.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:OrangeCat_hair.jpg",
        },
        {
            "breed": "Ginger Tabby Mix",
            "url": "/static/pet_photos/Sunlit_Cat.jpg",
            "title": "Sunlit Cat.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Sunlit_Cat.jpg",
        },
    ],
    ("cat", "medium"): [
        {
            "breed": "Persian Mix",
            "url": "/static/pet_photos/Persian_in_Cat_Cafe.jpg",
            "title": "Persian in Cat Cafe.jpg",
            "license": "CC BY-SA 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:Persian_in_Cat_Cafe.jpg",
        },
        {
            "breed": "Bengal Mix",
            "url": "/static/pet_photos/Bengal___193.jpg",
            "title": "Bengal - 193.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Bengal_-_193.jpg",
        },
        {
            "breed": "Tabby Shorthair",
            "url": "/static/pet_photos/Tabby_cat_with_blue_eyes_3336579.jpg",
            "title": "Tabby cat with blue eyes-3336579.jpg",
            "license": "CC0",
            "page": "https://commons.wikimedia.org/wiki/File:Tabby_cat_with_blue_eyes-3336579.jpg",
        },
    ],
    ("cat", "small"): [
        {
            "breed": "Siamese Mix",
            "url": "/static/pet_photos/Siamese_cat_outside.jpg",
            "title": "Siamese cat outside.jpg",
            "license": "CC BY 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Siamese_cat_outside.jpg",
        },
        {
            "breed": "Siamese Mix",
            "url": "/static/pet_photos/Siam_lilacpoint.jpg",
            "title": "Siam lilacpoint.jpg",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Siam_lilacpoint.jpg",
        },
        {
            "breed": "Siamese Mix",
            "url": "/static/pet_photos/Siamese_cat__female.jpg",
            "title": "Siamese cat, female.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Siamese_cat,_female.jpg",
        },
        {
            "breed": "Siamese Mix",
            "url": "/static/pet_photos/Siamese_cat__modern_style.jpg",
            "title": "Siamese cat, modern-style.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Siamese_cat,_modern-style.jpg",
        },
        {
            "breed": "Scottish Fold",
            "url": "/static/pet_photos/Scottish_Fold_cat__blue.jpg",
            "title": "Scottish Fold cat (blue).jpg",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Scottish_Fold_cat_(blue).jpg",
        },
        {
            "breed": "Abyssinian",
            "url": "/static/pet_photos/Abyssinian_cat___Patricia.jpg",
            "title": "Abyssinian cat - Patricia.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Abyssinian_cat_-_Patricia.jpg",
        },
        {
            "breed": "Russian Blue Mix",
            "url": "/static/pet_photos/Russian_Blue_Cat_American_type.jpg",
            "title": "Russian Blue Cat American type.jpg",
            "license": "CC BY 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:Russian_Blue_Cat_American_type.jpg",
        },
        {
            "breed": "Russian Blue Mix",
            "url": "/static/pet_photos/Male_Russian_Blue_cat_at_the_2011_Moscow_Cat_Show__562485384.jpg",
            "title": "Male Russian Blue cat at the 2011 Moscow Cat Show (5624853840).jpg",
            "license": "CC BY-SA 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:Male_Russian_Blue_cat_at_the_2011_Moscow_Cat_Show_(5624853840).jpg",
        },
        {
            "breed": "Russian Blue Mix",
            "url": "/static/pet_photos/Russian_Blue_Cat_Looking_Up.jpg",
            "title": "Russian Blue Cat Looking Up.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Russian_Blue_Cat_Looking_Up.jpg",
        },
        {
            "breed": "Bombay Mix",
            "url": "/static/pet_photos/Bombay_Katze_Ebene_of_Blue_Sinfonie.jpg",
            "title": "Bombay Katze Ebene of Blue Sinfonie.JPG",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Bombay_Katze_Ebene_of_Blue_Sinfonie.JPG",
        },
        {
            "breed": "Bombay Mix",
            "url": "/static/pet_photos/Bombay_Katze_of_Blue_Sinfonie_1.jpg",
            "title": "Bombay Katze of Blue Sinfonie 1.JPG",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Bombay_Katze_of_Blue_Sinfonie_1.JPG",
        },
    ],
    ("dog", "large"): [
        {
            "breed": "Labrador Retriever",
            "url": "/static/pet_photos/DSC09611a_Search_and_Rescue_Dog__Austrian_Red_Cross_Perchtol.jpg",
            "title": "DSC09611a Search and Rescue Dog, Austrian Red Cross Perchtoldsdorf, 2024-10.jpg",
            "license": "CC BY 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:DSC09611a_Search_and_Rescue_Dog,_Austrian_Red_Cross_Perchtoldsdorf,_2024-10.jpg",
        },
        {
            "breed": "Golden Retriever",
            "url": "/static/pet_photos/Golden_Retriever_Sammy.jpg",
            "title": "Golden Retriever Sammy.jpg",
            "license": "CC BY 2.5",
            "page": "https://commons.wikimedia.org/wiki/File:Golden_Retriever_Sammy.jpg",
        },
        {
            "breed": "German Shepherd",
            "url": "/static/pet_photos/German_shepherd_enjoying_the_sun.jpg",
            "title": "German shepherd enjoying the sun.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:German_shepherd_enjoying_the_sun.jpg",
        },
        {
            "breed": "Great Dane",
            "url": "/static/pet_photos/Dane_fawn1.jpg",
            "title": "Dane-fawn1.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Dane-fawn1.jpg",
        },
        {
            "breed": "Rottweiler",
            "url": "/static/pet_photos/Rotweiller_dog_male_2.jpg",
            "title": "Rotweiller dog male 2.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Rotweiller_dog_male_2.jpg",
        },
        {
            "breed": "Siberian Husky",
            "url": "/static/pet_photos/3218_siberian_husky_dog__19881570453.jpg",
            "title": "3218-siberian-husky-dog (19881570453).jpg",
            "license": "CC BY 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:3218-siberian-husky-dog_(19881570453).jpg",
        },
        {
            "breed": "Bernese Mountain Dog",
            "url": "/static/pet_photos/3_BerneseMountainDogInGrass.jpg",
            "title": "3-BerneseMountainDogInGrass.jpg",
            "license": "CC BY 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:3-BerneseMountainDogInGrass.jpg",
        },
        {
            "breed": "Boxer",
            "url": "/static/pet_photos/1__Brindle_boxer_dog__female.jpg",
            "title": "1. Brindle boxer dog, female.jpg",
            "license": "CC0",
            "page": "https://commons.wikimedia.org/wiki/File:1._Brindle_boxer_dog,_female.jpg",
        },
        {
            "breed": "Mudhol Hound",
            "url": "/static/pet_photos/Mudhol_hound_dog.jpg",
            "title": "Mudhol hound dog.png",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Mudhol_hound_dog.png",
        },
        {
            "breed": "Rajapalayam",
            "url": "/static/pet_photos/2__Isha_female_rajapalayam.jpg",
            "title": "(2) Isha female rajapalayam.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:(2)_Isha_female_rajapalayam.jpg",
        },
        {
            "breed": "Rajapalayam",
            "url": "/static/pet_photos/Rajapaalayam_Dog.jpg",
            "title": "Rajapaalayam Dog.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Rajapaalayam_Dog.jpg",
        },
        {
            "breed": "Poodle (Standard)",
            "url": "/static/pet_photos/Adult_poodle.jpg",
            "title": "Adult poodle.jpg",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Adult_poodle.jpg",
        },
    ],
    ("dog", "medium"): [
        {
            "breed": "Border Collie",
            "url": "/static/pet_photos/Border_Collie_with_Heterochromia_2.jpg",
            "title": "Border Collie with Heterochromia 2.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Border_Collie_with_Heterochromia_2.jpg",
        },
        {
            "breed": "Cocker Spaniel",
            "url": "/static/pet_photos/Cocker_spaniel_angielski_zlotyy.jpg",
            "title": "Cocker spaniel angielski zlotyy.jpg",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Cocker_spaniel_angielski_zlotyy.jpg",
        },
        {
            "breed": "Cocker Spaniel",
            "url": "/static/pet_photos/Black_and_tan_cocker_spaniel.jpg",
            "title": "Black and tan cocker spaniel.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Black_and_tan_cocker_spaniel.jpg",
        },
        {
            "breed": "Basset Hound",
            "url": "/static/pet_photos/BassetHoundDog.jpg",
            "title": "BassetHoundDog.jpg",
            "license": "CC BY-SA 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:BassetHoundDog.jpg",
        },
        {
            "breed": "Whippet",
            "url": "/static/pet_photos/Whippet_2018_6.jpg",
            "title": "Whippet 2018 6.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Whippet_2018_6.jpg",
        },
        {
            "breed": "Australian Shepherd",
            "url": "/static/pet_photos/Wet_Australian_Shepherd_dog__side_view.jpg",
            "title": "Wet Australian Shepherd dog, side view.jpg",
            "license": "CC0",
            "page": "https://commons.wikimedia.org/wiki/File:Wet_Australian_Shepherd_dog,_side_view.jpg",
        },
        {
            "breed": "Australian Cattle Dog",
            "url": "/static/pet_photos/Australian_Cattle_Dog_Side_View.jpg",
            "title": "Australian Cattle Dog Side View.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Australian_Cattle_Dog_Side_View.jpg",
        },
        {
            "breed": "Indian Pariah (Indie)",
            "url": "/static/pet_photos/Indian_pariah_dog_07904.jpg",
            "title": "Indian pariah dog 07904.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Indian_pariah_dog_07904.jpg",
        },
        {
            "breed": "Indian Pariah (Indie)",
            "url": "/static/pet_photos/An_Indian_Pariah_Dog.jpg",
            "title": "An Indian Pariah Dog.jpg",
            "license": "CC0",
            "page": "https://commons.wikimedia.org/wiki/File:An_Indian_Pariah_Dog.jpg",
        },
        {
            "breed": "Indian Pariah (Indie)",
            "url": "/static/pet_photos/Indian_Pariah_Dog_named_Scratchy_standing.jpg",
            "title": "Indian Pariah Dog named Scratchy standing.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Indian_Pariah_Dog_named_Scratchy_standing.jpg",
        },
        {
            "breed": "Indian Pariah (Indie)",
            "url": "/static/pet_photos/Indian_Pariah_Dog_named_Scratchy.jpg",
            "title": "Indian Pariah Dog named Scratchy.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Indian_Pariah_Dog_named_Scratchy.jpg",
        },
    ],
    ("dog", "small"): [
        {
            "breed": "Chihuahua",
            "url": "/static/pet_photos/Blubble_Head_English_Chihuahua___Warhol.jpg",
            "title": "Blubble Head English Chihuahua - Warhol.jpg",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Blubble_Head_English_Chihuahua_-_Warhol.jpg",
        },
        {
            "breed": "Pug",
            "url": "/static/pet_photos/Pug_fawn.jpg",
            "title": "Pug fawn.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Pug_fawn.jpg",
        },
        {
            "breed": "Pug",
            "url": "/static/pet_photos/A_PUG_dog.jpg",
            "title": "A PUG dog.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:A_PUG_dog.jpg",
        },
        {
            "breed": "Pug",
            "url": "/static/pet_photos/Mops_oct09_cropped2.jpg",
            "title": "Mops oct09 cropped2.jpg",
            "license": "CC BY-SA 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:Mops_oct09_cropped2.jpg",
        },
        {
            "breed": "Pug",
            "url": "/static/pet_photos/Pug_dog.jpg",
            "title": "Pug dog.JPG",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Pug_dog.JPG",
        },
        {
            "breed": "Dachshund",
            "url": "/static/pet_photos/Teckel___39.jpg",
            "title": "Teckel - 39.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Teckel_-_39.jpg",
        },
        {
            "breed": "Dachshund",
            "url": "/static/pet_photos/Dachshund_Dog_Breed.jpg",
            "title": "Dachshund Dog Breed.jpg",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Dachshund_Dog_Breed.jpg",
        },
        {
            "breed": "Dachshund",
            "url": "/static/pet_photos/Dachshund_Dog.jpg",
            "title": "Dachshund Dog.jpg",
            "license": "CC0",
            "page": "https://commons.wikimedia.org/wiki/File:Dachshund_Dog.jpg",
        },
        {
            "breed": "Shih Tzu",
            "url": "/static/pet_photos/Shih_Tzu___Brachycephalie___Qualzucht.jpg",
            "title": "Shih Tzu - Brachycephalie - Qualzucht.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Shih_Tzu_-_Brachycephalie_-_Qualzucht.jpg",
        },
        {
            "breed": "Shih Tzu",
            "url": "/static/pet_photos/Shih_Tzu__Dog_Walk.jpg",
            "title": "Shih Tzu (Dog Walk).jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Shih_Tzu_(Dog_Walk).jpg",
        },
        {
            "breed": "Shih Tzu",
            "url": "/static/pet_photos/Shih_Tzu_Dog_In_Iran__Canon_Photography__Mostafa_Meraji_04.jpg",
            "title": "Shih Tzu Dog In Iran, Canon Photography, Mostafa Meraji 04.jpg",
            "license": "CC0",
            "page": "https://commons.wikimedia.org/wiki/File:Shih_Tzu_Dog_In_Iran,_Canon_Photography,_Mostafa_Meraji_04.jpg",
        },
        {
            "breed": "French Bulldog",
            "url": "/static/pet_photos/French_bulldog_head__Josselin_03.jpg",
            "title": "French bulldog head, Josselin 03.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:French_bulldog_head,_Josselin_03.jpg",
        },
        {
            "breed": "Jack Russell Terrier",
            "url": "/static/pet_photos/Adult_Jack_Russell_Terrier.jpg",
            "title": "Adult Jack Russell Terrier.jpg",
            "license": "CC0",
            "page": "https://commons.wikimedia.org/wiki/File:Adult_Jack_Russell_Terrier.jpg",
        },
        {
            "breed": "Pembroke Welsh Corgi",
            "url": "/static/pet_photos/Pembroke_Welsh_Corgi_frontal.jpg",
            "title": "Pembroke Welsh Corgi frontal.jpg",
            "license": "CC BY 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:Pembroke_Welsh_Corgi_frontal.jpg",
        },
        {
            "breed": "Beagle",
            "url": "/static/pet_photos/Beagle_Dog_female.jpg",
            "title": "Beagle Dog female.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Beagle_Dog_female.jpg",
        },
        {
            "breed": "Beagle",
            "url": "/static/pet_photos/Beagle_at_the_dog_park.jpg",
            "title": "Beagle at the dog park.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Beagle_at_the_dog_park.jpg",
        },
        {
            "breed": "Cavalier King Charles Spaniel",
            "url": "/static/pet_photos/Dog_In_The_Grass.jpg",
            "title": "Dog In The Grass.jpg",
            "license": "CC BY-SA 3.0",
            "page": "https://commons.wikimedia.org/wiki/File:Dog_In_The_Grass.jpg",
        },
        {
            "breed": "Bichon Frise",
            "url": "/static/pet_photos/Cheerful_Bichon_Frise.jpg",
            "title": "Cheerful Bichon Frise.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Cheerful_Bichon_Frise.jpg",
        },
        {
            "breed": "Bichon Frise",
            "url": "/static/pet_photos/Bichon_Frise_1.jpg",
            "title": "Bichon Frise 1.jpg",
            "license": "CC BY 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:Bichon_Frise_1.jpg",
        },
        {
            "breed": "Bichon Frise",
            "url": "/static/pet_photos/Bichon_Frise_Pet.jpg",
            "title": "Bichon Frise Pet.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Bichon_Frise_Pet.jpg",
        },
        {
            "breed": "Bichon Frise",
            "url": "/static/pet_photos/Bichon_Frise__age_14.jpg",
            "title": "Bichon Frise, age 14.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Bichon_Frise,_age_14.jpg",
        },
        {
            "breed": "Miniature Schnauzer",
            "url": "/static/pet_photos/Miniature_Schnauzer__1897.jpg",
            "title": "Miniature Schnauzer (1897).jpg",
            "license": "Public domain",
            "page": "https://commons.wikimedia.org/wiki/File:Miniature_Schnauzer_(1897).jpg",
        },
        {
            "breed": "Miniature Schnauzer",
            "url": "/static/pet_photos/Miniature_Schnauzer_Body.jpg",
            "title": "Miniature Schnauzer Body.JPG",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Miniature_Schnauzer_Body.JPG",
        },
        {
            "breed": "Poodle (Miniature)",
            "url": "/static/pet_photos/Head_Miniature_Poodle_Mysore_May24_A7CR_00091.jpg",
            "title": "Head Miniature Poodle Mysore May24 A7CR 00091.jpg",
            "license": "CC BY-SA 4.0",
            "page": "https://commons.wikimedia.org/wiki/File:Head_Miniature_Poodle_Mysore_May24_A7CR_00091.jpg",
        },
        {
            "breed": "Poodle (Miniature)",
            "url": "/static/pet_photos/Miniature_Poodle_stacked.jpg",
            "title": "Miniature Poodle stacked.jpg",
            "license": "CC BY 2.0",
            "page": "https://commons.wikimedia.org/wiki/File:Miniature_Poodle_stacked.jpg",
        },
    ],
}


def photos_for(species: str, size: str) -> List[Dict[str, str]]:
    """Return the curated photos for one (species, size) bucket."""
    return PHOTO_POOL.get((species, size), [])


def photo_for(
    species: str,
    size: str,
    breed: Optional[str] = None,
    index: int = 0,
) -> Optional[Dict[str, str]]:
    """
    Pick a photo matching the pet's species, size and, when possible, breed.

    Preference order:
      1. an exact breed match inside the correct (species, size) bucket,
         rotating by `index` so a breed with several photos does not show
         the same picture to every one of its pets
      2. any photo in that same bucket
      3. any photo of the same species, so a pet never ends up without one
    """
    bucket = photos_for(species, size)
    if breed:
        target = breed.strip().lower()
        matches = [p for p in bucket if p["breed"].strip().lower() == target]
        if not matches:
            alias = BREED_ALIASES.get(target)
            if alias:
                wanted = alias.strip().lower()
                matches = [p for p in bucket
                           if p["breed"].strip().lower() == wanted]
        if matches:
            return matches[index % len(matches)]
    if bucket:
        return bucket[index % len(bucket)]

    for other in SIZES:
        fallback = photos_for(species, other)
        if fallback:
            return fallback[index % len(fallback)]
    return None


def assign_photos(pets: List[Dict[str, str]]) -> Dict[str, Dict[str, str]]:
    """
    Give every pet a photo, spreading a breed's images across its pets.

    `photo_for(..., index=i)` rotates on the pet's global index, and a
    breed's pets are rarely consecutive, so the modulo collides and one
    picture ends up on most of them. Counting per breed instead means a
    breed with four photos shows each about a quarter of the time.

    Returns {pet_id: photo}.
    """
    counters: Dict[Tuple[str, str, str], int] = defaultdict(int)
    chosen: Dict[str, Dict[str, str]] = {}

    for pet in pets:
        species = pet.get("species") or ""
        size = pet.get("size") or ""
        breed = (pet.get("breed") or "").strip().lower()
        slot = counters[(species, size, breed)]
        counters[(species, size, breed)] += 1
        photo = photo_for(species, size, pet.get("breed"), index=slot)
        if photo is not None:
            chosen[str(pet.get("_id"))] = photo

    return chosen


def attribution_for(photo: Dict[str, str]) -> str:
    """Render the credit line required by the image's licence."""
    title = photo.get("title") or "Untitled"
    licence = photo.get("license") or "see source page"
    page_url = photo.get("page") or ""
    credit = f"{title} - Wikimedia Commons - {licence}"
    return f"{credit} ({page_url})" if page_url else credit


def all_attributions() -> List[str]:
    """Every distinct credit line, sorted, for a README or an about screen."""
    seen = set()
    lines: List[str] = []
    for photos in PHOTO_POOL.values():
        for photo in photos:
            line = attribution_for(photo)
            if line not in seen:
                seen.add(line)
                lines.append(line)
    return sorted(lines)
