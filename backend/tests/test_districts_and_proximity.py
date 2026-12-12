"""
Tests for predefined districts, zero-API Haversine distance, auto-populated shelter
coordinates, blended proximity ranking in hybrid_search_pets, and /pets distance enrichment.
"""

import asyncio
from copy import deepcopy
from fastapi.testclient import TestClient
from pymongo.errors import OperationFailure

from app import main
from app.routers import chat, pets as pets_router, shelters as shelters_router, users as users_router
from app.services import auth as auth_service, districts, retrieval


class FakeAsyncCursor:
    def __init__(self, docs):
        self.docs = list(docs)

    def sort(self, key, direction):
        return self

    def skip(self, n):
        self.docs = self.docs[n:]
        return self

    def limit(self, n):
        self.docs = self.docs[:n]
        return self

    async def to_list(self, length):
        return [deepcopy(d) for d in self.docs[:length]]


class FakeAsyncCollection:
    def __init__(self, initial=None):
        self.docs = [deepcopy(d) for d in (initial or [])]

    def _matches(self, doc, query):
        for k, v in query.items():
            if isinstance(v, dict):
                if "$in" in v and doc.get(k) not in v["$in"]:
                    return False
            elif doc.get(k) != v:
                return False
        return True

    async def find_one(self, query, projection=None):
        for d in self.docs:
            if self._matches(d, query):
                return deepcopy(d)
        return None

    def find(self, query=None, projection=None):
        query = query or {}
        return FakeAsyncCursor([d for d in self.docs if self._matches(d, query)])

    async def insert_one(self, doc):
        self.docs.append(deepcopy(doc))

    async def update_one(self, query, update, upsert=False):
        for idx, d in enumerate(self.docs):
            if self._matches(d, query):
                if "$set" in update:
                    self.docs[idx].update(deepcopy(update["$set"]))
                return
        if upsert and "$set" in update:
            self.docs.append({**query, **deepcopy(update["$set"])})


class FakeSyncCollection:
    def __init__(self, initial=None):
        self.docs = [deepcopy(d) for d in (initial or [])]

    def _matches(self, doc, query):
        for k, v in query.items():
            if isinstance(v, dict):
                if "$in" in v and doc.get(k) not in v["$in"]:
                    return False
                if "$lte" in v and doc.get(k, 99) > v["$lte"]:
                    return False
            elif doc.get(k) != v:
                return False
        return True

    def aggregate(self, pipeline):
        raise OperationFailure("Vector search unavailable in unit test", 8000)

    def find(self, query=None, projection=None):
        query = query or {}
        return [deepcopy(d) for d in self.docs if self._matches(d, query)]


class FakeDatabase:
    def __init__(self, collections):
        self.collections = collections

    def __getitem__(self, name):
        return self.collections[name]


def _prepare_app(monkeypatch):
    monkeypatch.setattr(main, "setup_standard_indexes", lambda: {})
    monkeypatch.setattr(main, "setup_atlas_vector_search_index", lambda: True)
    monkeypatch.setattr(main, "close_clients", lambda: None)


def test_districts_catalog_and_haversine():
    names = districts.list_districts()
    assert "Indiranagar" in names
    assert "Whitefield" in names
    assert "Mysuru" in names

    assert districts.normalize_district("  indiranagar ") == "Indiranagar"
    assert districts.normalize_district("Kanakapura Road") == "Kanakapura"
    assert districts.normalize_district("Atlantis") is None

    ind_lat, ind_lon = districts.get_district_coords("Indiranagar")
    wf_lat, wf_lon = districts.get_district_coords("Whitefield")
    mys_lat, mys_lon = districts.get_district_coords("Mysuru")

    assert districts.haversine_km(ind_lat, ind_lon, ind_lat, ind_lon) == 0.0
    wf_km = districts.haversine_km(ind_lat, ind_lon, wf_lat, wf_lon)
    mys_km = districts.haversine_km(ind_lat, ind_lon, mys_lat, mys_lon)
    assert 8.0 <= wf_km <= 16.0
    assert 120.0 <= mys_km <= 150.0


def test_meta_districts_endpoint(monkeypatch):
    _prepare_app(monkeypatch)
    with TestClient(main.app) as client:
        res = client.get("/api/v1/meta/districts")
    assert res.status_code == 200
    body = res.json()
    assert isinstance(body["districts"], list)
    assert "Indiranagar" in body["districts"]


def test_shelter_signup_and_update_populate_coords_from_district(monkeypatch):
    _prepare_app(monkeypatch)
    shelters_col = FakeAsyncCollection()
    db = FakeDatabase({"shelters": shelters_col})
    monkeypatch.setattr(shelters_router, "get_async_db", lambda: db)
    monkeypatch.setattr(auth_service, "get_async_db", lambda: db)

    with TestClient(main.app) as client:
        bad = client.post("/api/v1/shelters/auth/signup", json={
            "name": "Unknown Shelter",
            "email": "bad@shelter.org",
            "password": "Password123!",
            "contact_phone": "+91-9876543210",
            "address": "1 Nowhere Rd",
            "district": "NotARealDistrict",
            "city": "Bengaluru",
            "state": "Karnataka",
        })
        assert bad.status_code == 422

        res = client.post("/api/v1/shelters/auth/signup", json={
            "name": "Whitefield Sanctuary",
            "email": "wf@shelter.org",
            "password": "Password123!",
            "contact_phone": "+91-9876543210",
            "address": "88 ITPL Main Rd",
            "district": "whitefield",
            "operating_hours": "09:00 AM - 06:00 PM",
        })
        assert res.status_code == 201
        shelter = res.json()["shelter"]
        token = res.json()["token"]
        assert shelter["district"] == "Whitefield"
        assert shelter["city"] == "Bengaluru"
        assert shelter["state"] == "Karnataka"
        assert shelter["operating_hours"] == "09:00 AM - 06:00 PM"
        assert shelter["latitude"] == districts.DISTRICTS["Whitefield"][0]
        assert shelter["longitude"] == districts.DISTRICTS["Whitefield"][1]

        upd = client.put(
            "/api/v1/shelters/me",
            headers={"Authorization": f"Bearer {token}"},
            json={"district": "Jayanagar"},
        )
        assert upd.status_code == 200
        assert upd.json()["district"] == "Jayanagar"
        assert upd.json()["latitude"] == districts.DISTRICTS["Jayanagar"][0]


def test_adopter_district_persisted_and_loaded_into_chat_constraints(monkeypatch):
    _prepare_app(monkeypatch)
    profiles_col = FakeAsyncCollection()
    db = FakeDatabase({"user_profiles": profiles_col})
    monkeypatch.setattr(users_router, "get_async_db", lambda: db)
    monkeypatch.setattr(chat, "get_async_db", lambda: db)

    with TestClient(main.app) as client:
        signup = client.post("/api/v1/users/auth/signup", json={
            "email": "nearby@example.com",
            "password": "Password123!",
            "name": "Maya",
            "district": "koramangala",
        })
        assert signup.status_code == 201 or signup.status_code == 200
        body = signup.json()
        assert body["district"] == "Koramangala"
        uid = body["user_id"]
        token = body["token"]

        # Duplicate email sign-up must be rejected with 409 Conflict
        dup = client.post("/api/v1/users/auth/signup", json={
            "email": "NEARBY@example.com",
            "password": "Password123!",
            "name": "Maya Two",
        })
        assert dup.status_code == 409
        assert "already exists" in dup.json()["detail"].lower()

        # Invalid email format must be rejected with 422
        bad_email = client.post("/api/v1/users/auth/signup", json={
            "email": "not-an-email",
            "password": "Password123!",
            "name": "Bad Email",
        })
        assert bad_email.status_code == 422

        upd = client.put(
            f"/api/v1/users/{uid}/profile",
            headers={"Authorization": f"Bearer {token}"},
            json={"district": "HSR Layout"},
        )
        assert upd.status_code == 200
        assert upd.json()["district"] == "HSR Layout"

        gen = client.post(
            f"/api/v1/users/{uid}/shelter-profile",
            headers={"Authorization": f"Bearer {token}"},
        )
        assert gen.status_code == 200
        assert gen.json()["district_summary"] == "HSR Layout"

    constraints = asyncio.run(chat._load_signup_constraints(uid))
    assert constraints["district"] == "HSR Layout"


def test_hybrid_search_ranks_closer_suitable_pet_higher_and_annotates_distance(monkeypatch):
    shelters = [
        {
            "_id": "s_mysuru",
            "name": "Mysuru Rescue",
            "city": "Mysuru",
            "district": "Mysuru",
            "latitude": districts.DISTRICTS["Mysuru"][0],
            "longitude": districts.DISTRICTS["Mysuru"][1],
        },
        {
            "_id": "s_indiranagar",
            "name": "Indiranagar Shelter",
            "city": "Bengaluru",
            "district": "Indiranagar",
            "latitude": districts.DISTRICTS["Indiranagar"][0],
            "longitude": districts.DISTRICTS["Indiranagar"][1],
        },
    ]
    # vec_far has slightly higher cosine similarity (~1.0), vec_near has ~0.92,
    # but vec_near is 0 km away while vec_far is ~138 km away.
    far_vec = [1.0, 0.0] + [0.0] * 766
    near_vec = [0.92, 0.39] + [0.0] * 766
    query_vec = [1.0, 0.0] + [0.0] * 766

    pets = [
        {
            "_id": "pet_far",
            "name": "DistantDog",
            "species": "dog",
            "status": "available",
            "shelter_id": "s_mysuru",
            "housing_requirement": "apartment",
            "good_with_kids": True,
            "energy_level": 3,
            "embedding": far_vec,
        },
        {
            "_id": "pet_near",
            "name": "LocalDog",
            "species": "dog",
            "status": "available",
            "shelter_id": "s_indiranagar",
            "housing_requirement": "apartment",
            "good_with_kids": True,
            "energy_level": 3,
            "embedding": near_vec,
        },
    ]

    db = FakeDatabase({
        "pets": FakeSyncCollection(pets),
        "shelters": FakeSyncCollection(shelters),
    })
    monkeypatch.setattr(retrieval, "generate_embedding", lambda _q: query_vec)

    results = retrieval.hybrid_search_pets(
        query_text="friendly apartment dog",
        constraints={
            "species": "dog",
            "housing_type": "apartment",
            "district": "Indiranagar",
        },
        top_k=2,
        db=db,
    )

    assert [p["_id"] for p in results] == ["pet_near", "pet_far"]
    assert results[0]["distance_km"] == 0.0
    assert results[0]["shelter_district"] == "Indiranagar"
    assert results[1]["distance_km"] > 100.0
    assert results[1]["shelter_district"] == "Mysuru"


def test_pets_endpoints_enrich_and_sort_by_distance(monkeypatch):
    _prepare_app(monkeypatch)
    shelters_col = FakeAsyncCollection([
        {
            "_id": "s_mys",
            "name": "Mysuru Paws",
            "city": "Mysuru",
            "district": "Mysuru",
            "latitude": districts.DISTRICTS["Mysuru"][0],
            "longitude": districts.DISTRICTS["Mysuru"][1],
        },
        {
            "_id": "s_wf",
            "name": "Whitefield Pets",
            "city": "Bengaluru",
            "district": "Whitefield",
            "latitude": districts.DISTRICTS["Whitefield"][0],
            "longitude": districts.DISTRICTS["Whitefield"][1],
        },
    ])
    pets_col = FakeAsyncCollection([
        {
            "_id": "p_mys",
            "name": "FarPup",
            "species": "dog",
            "breed": "Indie",
            "age_months": 24,
            "gender": "Male",
            "size": "medium",
            "energy_level": 3,
            "good_with_kids": True,
            "good_with_other_pets": True,
            "housing_requirement": "apartment_or_house",
            "bio_text": "Gentle dog in Mysuru.",
            "status": "available",
            "shelter_id": "s_mys",
        },
        {
            "_id": "p_wf",
            "name": "NearPup",
            "species": "dog",
            "breed": "Beagle",
            "age_months": 18,
            "gender": "Female",
            "size": "small",
            "energy_level": 3,
            "good_with_kids": True,
            "good_with_other_pets": True,
            "housing_requirement": "apartment_or_house",
            "bio_text": "Playful beagle in Whitefield.",
            "status": "available",
            "shelter_id": "s_wf",
        },
    ])
    db = FakeDatabase({"pets": pets_col, "shelters": shelters_col})
    monkeypatch.setattr(pets_router, "get_async_db", lambda: db)

    with TestClient(main.app) as client:
        res = client.get("/api/v1/pets?district=Whitefield")
        assert res.status_code == 200
        items = res.json()
        assert [p["_id"] for p in items] == ["p_wf", "p_mys"]
        assert items[0]["shelter_district"] == "Whitefield"
        assert items[0]["distance_km"] == 0.0
        assert items[1]["distance_km"] > 100.0

        detail = client.get("/api/v1/pets/p_mys?district=Whitefield")
        assert detail.status_code == 200
        assert detail.json()["shelter_district"] == "Mysuru"
        assert detail.json()["distance_km"] > 100.0
