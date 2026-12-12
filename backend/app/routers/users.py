"""
User Profile and Saved Pets (Favorites) endpoints.
[FROM MARKDOWN] matches Step 3.2: GET /api/v1/users/{id}/saved-pets and POST /api/v1/users/{id}/favorite/{petId}.
"""

import hashlib
from typing import Any, Dict, List, Optional
from datetime import datetime, timezone
from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel, Field, field_validator
from pymongo import ReturnDocument

from app.database.connection import get_async_db
from app.models.user_profile import UserProfile
from app.models.pet import Pet, PetResponse
from app.services.adopter_auth import get_current_adopter, require_self
from app.services.auth import normalize_and_validate_email
from app.services.districts import normalize_district

router = APIRouter(prefix="/users", tags=["Users"])


def _user_id_for_email(email: str) -> str:
    """Stable, collision-resistant user ID derived from the normalized email."""
    normalized = email.strip().lower()
    return "user_" + hashlib.sha256(normalized.encode("utf-8")).hexdigest()[:16]


class FavoriteToggleResponse(BaseModel):
    user_id: str
    pet_id: str
    is_favorited: bool
    saved_pets_count: int


class AuthRequest(BaseModel):
    email: str
    password: Optional[str] = "password123"
    name: Optional[str] = None
    housing_type: Optional[str] = "apartment"
    has_children: Optional[bool] = True
    has_other_pets: Optional[bool] = False
    energy_budget: Optional[int] = 3
    district: Optional[str] = None

    @field_validator("email")
    @classmethod
    def _validate_email(cls, v: str) -> str:
        return normalize_and_validate_email(v)


class AuthResponse(BaseModel):
    user_id: str
    name: str
    email: str
    token: str
    housing_type: Optional[str] = None
    has_children: Optional[bool] = None
    has_other_pets: Optional[bool] = None
    energy_budget: Optional[int] = None
    district: Optional[str] = None
    saved_pets: List[str] = []


class UserProfileUpdateRequest(BaseModel):
    name: Optional[str] = None
    email: Optional[str] = None
    avatar_url: Optional[str] = None
    housing_type: Optional[str] = None
    has_children: Optional[bool] = None
    has_other_pets: Optional[bool] = None
    energy_budget: Optional[int] = Field(None, ge=1, le=5)
    district: Optional[str] = None

    @field_validator("email")
    @classmethod
    def _validate_optional_email(cls, v: Optional[str]) -> Optional[str]:
        if v is None:
            return None
        return normalize_and_validate_email(v)


class ShelterProfileResponse(BaseModel):
    user_id: str
    adopter_name: str
    housing_summary: str
    household_summary: str
    activity_summary: str
    district_summary: Optional[str] = None
    shelter_notes: List[str] = Field(default_factory=list)
    generated_at: str


async def _get_or_create_user(user_id: str) -> dict:
    """Helper to retrieve or initialize a UserProfile document."""
    db = get_async_db()
    user_doc = await db["user_profiles"].find_one({"_id": user_id})
    if not user_doc:
        default_user = UserProfile(
            id=user_id,
            name="PawFect Adopter",
            email=f"{user_id}@pawfect.app",
            saved_pets=[]
        )
        await db["user_profiles"].insert_one(default_user.model_dump(by_alias=True))
        user_doc = default_user.model_dump(by_alias=True)
    return user_doc


@router.post("/auth/login", response_model=AuthResponse, summary="User Sign In")
async def user_login(req: AuthRequest):
    db = get_async_db()
    normalized_email = req.email.strip().lower()
    clean_id = _user_id_for_email(normalized_email)
    user_doc = await db["user_profiles"].find_one({"$or": [{"email": normalized_email}, {"_id": clean_id}]})
    if not user_doc:
        user_doc = await _get_or_create_user(clean_id)
        await db["user_profiles"].update_one(
            {"_id": clean_id},
            {"$set": {"email": normalized_email, "name": req.name or normalized_email.split("@")[0].capitalize()}}
        )
        user_doc = await db["user_profiles"].find_one({"_id": clean_id})

    return AuthResponse(
        user_id=user_doc["_id"],
        name=user_doc.get("name") or "Adopter",
        email=user_doc.get("email") or normalized_email,
        token="token_" + user_doc["_id"],
        housing_type=user_doc.get("housing_type", "apartment"),
        has_children=user_doc.get("has_children", True),
        has_other_pets=user_doc.get("has_other_pets", False),
        energy_budget=user_doc.get("energy_budget", 3),
        district=user_doc.get("district"),
        saved_pets=user_doc.get("saved_pets", [])
    )


@router.post("/auth/signup", response_model=AuthResponse, summary="User Sign Up")
async def user_signup(req: AuthRequest):
    db = get_async_db()
    normalized_email = normalize_and_validate_email(req.email)
    existing = await db["user_profiles"].find_one({"email": normalized_email})
    if existing:
        raise HTTPException(
            status_code=status.HTTP_409_CONFLICT,
            detail=f"An account with '{normalized_email}' already exists. Please log in with that email instead.",
        )

    district_norm = None
    if req.district is not None and req.district.strip():
        district_norm = normalize_district(req.district)
        if not district_norm:
            raise HTTPException(
                status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                detail=f"Unsupported district '{req.district}'. Please select a district from the list.",
            )

    user_id = _user_id_for_email(normalized_email)
    profile = UserProfile(
        id=user_id,
        name=req.name or normalized_email.split("@")[0].capitalize(),
        email=normalized_email,
        housing_type=req.housing_type or "apartment",
        has_children=req.has_children if req.has_children is not None else True,
        has_other_pets=req.has_other_pets if req.has_other_pets is not None else False,
        energy_budget=req.energy_budget or 3,
        district=district_norm,
        saved_pets=[],
    )
    await db["user_profiles"].update_one(
        {"_id": user_id},
        {"$set": profile.model_dump(by_alias=True, exclude={"id"})},
        upsert=True
    )
    return AuthResponse(
        user_id=user_id,
        name=profile.name,
        email=profile.email,
        token="token_" + user_id,
        housing_type=profile.housing_type,
        has_children=profile.has_children,
        has_other_pets=profile.has_other_pets,
        energy_budget=profile.energy_budget,
        district=profile.district,
        saved_pets=profile.saved_pets
    )


@router.get("/{id}/profile", response_model=UserProfile, summary="Get User Profile")
async def get_user_profile(id: str, current_user_id: str = Depends(get_current_adopter)):
    """
    Fetches user profile details for Profile Hub (Screen 8).
    Only the authenticated adopter may read their own profile.
    """
    require_self(id, current_user_id)
    user_doc = await _get_or_create_user(id)
    return UserProfile(**user_doc)


@router.put("/{id}/profile", response_model=UserProfile, summary="Update User Profile")
async def update_user_profile(
    id: str,
    updates: UserProfileUpdateRequest,
    current_user_id: str = Depends(get_current_adopter),
):
    """
    Updates user lifestyle profile baseline and preferences.
    Only the authenticated adopter may update their own profile.
    """
    require_self(id, current_user_id)
    db = get_async_db()
    await _get_or_create_user(id)

    update_dict = updates.model_dump(exclude_none=True)
    if "district" in update_dict:
        raw_district = update_dict["district"]
        if not raw_district or not raw_district.strip():
            update_dict.pop("district")
        else:
            district_norm = normalize_district(raw_district)
            if not district_norm:
                raise HTTPException(
                    status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                    detail=f"Unsupported district '{raw_district}'. Please select a district from the list.",
                )
            update_dict["district"] = district_norm
    update_dict["updated_at"] = datetime.now(timezone.utc)

    await db["user_profiles"].update_one(
        {"_id": id},
        {"$set": update_dict}
    )

    updated_doc = await db["user_profiles"].find_one({"_id": id})
    return UserProfile(**updated_doc)


@router.post("/{id}/shelter-profile", response_model=ShelterProfileResponse, summary="Generate and Save Profile")
async def generate_shelter_profile(id: str, current_user_id: str = Depends(get_current_adopter)):
    """
    Generates a structured adopter profile from the user's stored sign-up answers
    and saves it to their UserProfile document.
    """
    require_self(id, current_user_id)
    db = get_async_db()
    user_doc = await _get_or_create_user(id)

    housing = user_doc.get("housing_type") or "apartment"
    has_children = bool(user_doc.get("has_children", False))
    has_other_pets = bool(user_doc.get("has_other_pets", False))
    energy = int(user_doc.get("energy_budget") or 3)
    district = user_doc.get("district")
    adopter_name = user_doc.get("name") or "PawFect Adopter"

    housing_label = "House with yard" if "yard" in housing else "Apartment"
    if has_children and has_other_pets:
        household_summary = "Family home with children and resident pets"
    elif has_children:
        household_summary = "Family home with children"
    elif has_other_pets:
        household_summary = "Multi-pet household"
    else:
        household_summary = "Quiet adult household (no children or other pets)"

    activity_labels = {
        1: "1/5 · Relaxed & low-energy routine",
        2: "2/5 · Gentle daily walks",
        3: "3/5 · Moderate daily activity",
        4: "4/5 · Active outdoor lifestyle",
        5: "5/5 · High-energy & athletic routine",
    }
    activity_summary = activity_labels.get(energy, f"{energy}/5 · Moderate daily activity")

    shelter_notes: List[str] = [
        f"Approved living space: {housing_label}",
        f"Household fit: {household_summary}",
        f"Daily activity capacity: {activity_summary}",
    ]
    if district:
        shelter_notes.append(f"Nearest district: {district}")
    if has_children:
        shelter_notes.append("Prioritize kid-friendly companions")
    if has_other_pets:
        shelter_notes.append("Prioritize pets comfortable with other animals")

    now = datetime.now(timezone.utc)
    shelter_profile: Dict[str, Any] = {
        "user_id": id,
        "adopter_name": adopter_name,
        "housing_summary": housing_label,
        "household_summary": household_summary,
        "activity_summary": activity_summary,
        "district_summary": district,
        "shelter_notes": shelter_notes,
        "generated_at": now.isoformat(),
    }

    await db["user_profiles"].update_one(
        {"_id": id},
        {"$set": {"shelter_profile": shelter_profile, "updated_at": now}}
    )

    return ShelterProfileResponse(**shelter_profile)


@router.get(
    "/{id}/saved-pets",
    response_model=List[PetResponse],
    summary="Get User's Saved/Favorite Pets"
)
async def get_saved_pets(id: str, current_user_id: str = Depends(get_current_adopter)):
    """
    [FROM MARKDOWN: Step 3.2 & Section 4]
    GET /api/v1/users/{id}/saved-pets
    Returns list of Pet documents saved/favorited by the user.
    """
    require_self(id, current_user_id)
    db = get_async_db()
    user_doc = await _get_or_create_user(id)
    saved_ids = user_doc.get("saved_pets", [])

    if not saved_ids:
        return []

    cursor = db["pets"].find({"_id": {"$in": saved_ids}})
    pet_docs = await cursor.to_list(length=100)
    return [Pet(**p) for p in pet_docs]


@router.post("/{id}/favorite/{petId}", response_model=FavoriteToggleResponse, summary="Toggle Pet Favorite Status")
async def toggle_favorite_pet(
    id: str,
    petId: str,
    current_user_id: str = Depends(get_current_adopter),
):
    """
    [FROM MARKDOWN: Step 3.2]
    POST /api/v1/users/{id}/favorite/{petId}
    Toggles a pet in the user's saved favorites list (heart button in Match Card / Pet Profile).
    """
    require_self(id, current_user_id)
    db = get_async_db()

    # Verify target pet exists
    pet_doc = await db["pets"].find_one({"_id": petId})
    if not pet_doc:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Pet with ID '{petId}' not found."
        )

    user_doc = await _get_or_create_user(id)
    saved_pets = user_doc.get("saved_pets", [])

    update: dict = {"$set": {"updated_at": datetime.now(timezone.utc)}}
    if petId in saved_pets:
        update["$pull"] = {"saved_pets": petId}
    else:
        update["$addToSet"] = {"saved_pets": petId}

    updated_doc = await db["user_profiles"].find_one_and_update(
        {"_id": id},
        update,
        return_document=ReturnDocument.AFTER
    )
    final_saved = (updated_doc or {}).get("saved_pets", [])

    return FavoriteToggleResponse(
        user_id=id,
        pet_id=petId,
        is_favorited=petId in final_saved,
        saved_pets_count=len(final_saved)
    )
