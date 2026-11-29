# Demo Pet Photo Attributions

Every demo pet photo in `backend/assets/pet_photos/` was downloaded from
**Wikimedia Commons** and is reproduced here under a free licence. This file
satisfies the attribution requirement of the CC BY / CC BY-SA images.

The machine-readable source of truth is
`backend/app/scripts/pet_photo_pool.py`; regenerate this list with:

```bash
cd backend
python -m app.scripts.refresh_pet_photos --attributions > ../PHOTO_ATTRIBUTIONS.md
```

## How photos are chosen

`pet_photo_pool.py` maps `(species, size)` to a list of breed-tagged photos.
`photo_for(species, size, breed)` returns a photo whose breed matches, rotating
within a breed so a popular breed does not repeat one picture. `assign_photos()`
spreads those across each breed's pets.

Photos were validated visually: each one shows the breed it is tagged with, at
the correct size, and puppy/group shots were rejected so a large-breed adult is
never represented by a puppy.

## Licences in use

| Licence | Meaning |
| --- | --- |
| CC0 / Public domain | No conditions |
| CC BY 2.0 / 2.5 / 3.0 / 4.0 | Attribution required |
| CC BY-SA 2.0 / 3.0 / 4.0 | Attribution + share-alike |

Attribution lines are stored per photo (`title - Wikimedia Commons - licence`)
and are available at runtime through `attribution_for()`.

## Photo credits

<!-- BEGIN ATTRIBUTIONS -->

- (2) Isha female rajapalayam.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:(2)_Isha_female_rajapalayam.jpg)
- 1. Brindle boxer dog, female.jpg - Wikimedia Commons - CC0 (https://commons.wikimedia.org/wiki/File:1._Brindle_boxer_dog,_female.jpg)
- 3-BerneseMountainDogInGrass.jpg - Wikimedia Commons - CC BY 4.0 (https://commons.wikimedia.org/wiki/File:3-BerneseMountainDogInGrass.jpg)
- 3218-siberian-husky-dog (19881570453).jpg - Wikimedia Commons - CC BY 2.0 (https://commons.wikimedia.org/wiki/File:3218-siberian-husky-dog_(19881570453).jpg)
- A PUG dog.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:A_PUG_dog.jpg)
- Abyssinian cat - Patricia.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Abyssinian_cat_-_Patricia.jpg)
- Adult Jack Russell Terrier.jpg - Wikimedia Commons - CC0 (https://commons.wikimedia.org/wiki/File:Adult_Jack_Russell_Terrier.jpg)
- Adult poodle.jpg - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Adult_poodle.jpg)
- An Indian Pariah Dog.jpg - Wikimedia Commons - CC0 (https://commons.wikimedia.org/wiki/File:An_Indian_Pariah_Dog.jpg)
- Australian Cattle Dog Side View.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Australian_Cattle_Dog_Side_View.jpg)
- BassetHoundDog.jpg - Wikimedia Commons - CC BY-SA 2.0 (https://commons.wikimedia.org/wiki/File:BassetHoundDog.jpg)
- Beagle Dog female.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Beagle_Dog_female.jpg)
- Beagle at the dog park.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Beagle_at_the_dog_park.jpg)
- Bengal - 193.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Bengal_-_193.jpg)
- Bichon Frise 1.jpg - Wikimedia Commons - CC BY 2.0 (https://commons.wikimedia.org/wiki/File:Bichon_Frise_1.jpg)
- Bichon Frise Pet.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Bichon_Frise_Pet.jpg)
- Bichon Frise, age 14.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Bichon_Frise,_age_14.jpg)
- Black and tan cocker spaniel.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Black_and_tan_cocker_spaniel.jpg)
- Blubble Head English Chihuahua - Warhol.jpg - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Blubble_Head_English_Chihuahua_-_Warhol.jpg)
- Bombay Katze Ebene of Blue Sinfonie.JPG - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Bombay_Katze_Ebene_of_Blue_Sinfonie.JPG)
- Bombay Katze of Blue Sinfonie 1.JPG - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Bombay_Katze_of_Blue_Sinfonie_1.JPG)
- Border Collie with Heterochromia 2.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Border_Collie_with_Heterochromia_2.jpg)
- British Shorthair. Female. 18 months old.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:British_Shorthair._Female._18_months_old.jpg)
- Cheerful Bichon Frise.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Cheerful_Bichon_Frise.jpg)
- Cocker spaniel angielski zlotyy.jpg - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Cocker_spaniel_angielski_zlotyy.jpg)
- DSC09611a Search and Rescue Dog, Austrian Red Cross Perchtoldsdorf, 2024-10.jpg - Wikimedia Commons - CC BY 4.0 (https://commons.wikimedia.org/wiki/File:DSC09611a_Search_and_Rescue_Dog,_Austrian_Red_Cross_Perchtoldsdorf,_2024-10.jpg)
- Dachshund Dog Breed.jpg - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Dachshund_Dog_Breed.jpg)
- Dachshund Dog.jpg - Wikimedia Commons - CC0 (https://commons.wikimedia.org/wiki/File:Dachshund_Dog.jpg)
- Dane-fawn1.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Dane-fawn1.jpg)
- Dog In The Grass.jpg - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Dog_In_The_Grass.jpg)
- French bulldog head, Josselin 03.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:French_bulldog_head,_Josselin_03.jpg)
- German shepherd enjoying the sun.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:German_shepherd_enjoying_the_sun.jpg)
- Golden Retriever Sammy.jpg - Wikimedia Commons - CC BY 2.5 (https://commons.wikimedia.org/wiki/File:Golden_Retriever_Sammy.jpg)
- Halley the cat 1.jpg - Wikimedia Commons - CC BY 2.5 (https://commons.wikimedia.org/wiki/File:Halley_the_cat_1.jpg)
- Halley the cat 2.jpg - Wikimedia Commons - CC BY 2.5 (https://commons.wikimedia.org/wiki/File:Halley_the_cat_2.jpg)
- Head Miniature Poodle Mysore May24 A7CR 00091.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Head_Miniature_Poodle_Mysore_May24_A7CR_00091.jpg)
- Indian Pariah Dog named Scratchy standing.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Indian_Pariah_Dog_named_Scratchy_standing.jpg)
- Indian Pariah Dog named Scratchy.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Indian_Pariah_Dog_named_Scratchy.jpg)
- Indian pariah dog 07904.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Indian_pariah_dog_07904.jpg)
- Male Russian Blue cat at the 2011 Moscow Cat Show (5624853840).jpg - Wikimedia Commons - CC BY-SA 2.0 (https://commons.wikimedia.org/wiki/File:Male_Russian_Blue_cat_at_the_2011_Moscow_Cat_Show_(5624853840).jpg)
- Miniature Poodle stacked.jpg - Wikimedia Commons - CC BY 2.0 (https://commons.wikimedia.org/wiki/File:Miniature_Poodle_stacked.jpg)
- Miniature Schnauzer (1897).jpg - Wikimedia Commons - Public domain (https://commons.wikimedia.org/wiki/File:Miniature_Schnauzer_(1897).jpg)
- Miniature Schnauzer Body.JPG - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Miniature_Schnauzer_Body.JPG)
- Mops oct09 cropped2.jpg - Wikimedia Commons - CC BY-SA 2.0 (https://commons.wikimedia.org/wiki/File:Mops_oct09_cropped2.jpg)
- Mudhol hound dog.png - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Mudhol_hound_dog.png)
- OrangeCat hair.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:OrangeCat_hair.jpg)
- Pembroke Welsh Corgi frontal.jpg - Wikimedia Commons - CC BY 2.0 (https://commons.wikimedia.org/wiki/File:Pembroke_Welsh_Corgi_frontal.jpg)
- Persian in Cat Cafe.jpg - Wikimedia Commons - CC BY-SA 2.0 (https://commons.wikimedia.org/wiki/File:Persian_in_Cat_Cafe.jpg)
- Pug dog.JPG - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Pug_dog.JPG)
- Pug fawn.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Pug_fawn.jpg)
- Ragdoll Kater, drei Jahre alt, RAG n 21 seal-tabby-colourpoint, Januar 2015.JPG - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Ragdoll_Kater,_drei_Jahre_alt,_RAG_n_21_seal-tabby-colourpoint,_Januar_2015.JPG)
- Rajapaalayam Dog.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Rajapaalayam_Dog.jpg)
- Rotweiller dog male 2.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Rotweiller_dog_male_2.jpg)
- Russian Blue Cat American type.jpg - Wikimedia Commons - CC BY 2.0 (https://commons.wikimedia.org/wiki/File:Russian_Blue_Cat_American_type.jpg)
- Russian Blue Cat Looking Up.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Russian_Blue_Cat_Looking_Up.jpg)
- Scottish Fold cat (blue).jpg - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Scottish_Fold_cat_(blue).jpg)
- Shih Tzu (Dog Walk).jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Shih_Tzu_(Dog_Walk).jpg)
- Shih Tzu - Brachycephalie - Qualzucht.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Shih_Tzu_-_Brachycephalie_-_Qualzucht.jpg)
- Shih Tzu Dog In Iran, Canon Photography, Mostafa Meraji 04.jpg - Wikimedia Commons - CC0 (https://commons.wikimedia.org/wiki/File:Shih_Tzu_Dog_In_Iran,_Canon_Photography,_Mostafa_Meraji_04.jpg)
- Siam lilacpoint.jpg - Wikimedia Commons - CC BY-SA 3.0 (https://commons.wikimedia.org/wiki/File:Siam_lilacpoint.jpg)
- Siamese cat outside.jpg - Wikimedia Commons - CC BY 4.0 (https://commons.wikimedia.org/wiki/File:Siamese_cat_outside.jpg)
- Siamese cat, female.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Siamese_cat,_female.jpg)
- Siamese cat, modern-style.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Siamese_cat,_modern-style.jpg)
- Sunlit Cat.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Sunlit_Cat.jpg)
- Tabby cat with blue eyes-3336579.jpg - Wikimedia Commons - CC0 (https://commons.wikimedia.org/wiki/File:Tabby_cat_with_blue_eyes-3336579.jpg)
- Teckel - 39.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Teckel_-_39.jpg)
- Wet Australian Shepherd dog, side view.jpg - Wikimedia Commons - CC0 (https://commons.wikimedia.org/wiki/File:Wet_Australian_Shepherd_dog,_side_view.jpg)
- Whippet 2018 6.jpg - Wikimedia Commons - CC BY-SA 4.0 (https://commons.wikimedia.org/wiki/File:Whippet_2018_6.jpg)

<!-- END ATTRIBUTIONS -->
