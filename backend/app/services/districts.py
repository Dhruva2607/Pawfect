"""
Predefined service districts and zero-API Haversine proximity helpers.

Adopters and shelters choose their nearest district from this fixed catalog
instead of entering raw latitude/longitude or calling external Maps APIs.
"""

import math
from typing import Any, Dict, List, Optional, Tuple

DISTRICTS: Dict[str, Tuple[float, float]] = {
    "Indiranagar": (12.9716, 77.6412),
    "Koramangala": (12.9352, 77.6245),
    "Jayanagar": (12.9250, 77.5938),
    "HSR Layout": (12.9121, 77.6446),
    "Malleshwaram": (13.0031, 77.5643),
    "Whitefield": (12.9698, 77.7499),
    "Electronic City": (12.8452, 77.6602),
    "Kanakapura": (12.8012, 77.5123),
    "Hebbal": (13.0358, 77.5970),
    "Yelahanka": (13.1007, 77.5963),
    "Hosur": (12.7409, 77.8253),
    "Ramanagara": (12.7150, 77.2814),
    "Tumakuru": (13.3379, 77.1173),
    "Mysuru": (12.2958, 76.6394),
}

_DISTRICT_ALIASES: Dict[str, str] = {
    **{k.lower(): k for k in DISTRICTS},
    "kanakapura road": "Kanakapura",
    "hsr": "HSR Layout",
    "e-city": "Electronic City",
    "ecity": "Electronic City",
}


def list_districts() -> List[str]:
    """Return ordered list of supported district names."""
    return list(DISTRICTS.keys())


def normalize_district(district_name: Optional[str]) -> Optional[str]:
    """Resolve a user-supplied district name to its canonical key, or None."""
    if not district_name:
        return None
    cleaned = " ".join(district_name.strip().split()).lower()
    if not cleaned:
        return None
    return _DISTRICT_ALIASES.get(cleaned)


def get_district_coords(district_name: Optional[str]) -> Optional[Tuple[float, float]]:
    """Return (latitude, longitude) centroid for a supported district."""
    canonical = normalize_district(district_name)
    if not canonical:
        return None
    return DISTRICTS[canonical]


def haversine_km(lat1: float, lon1: float, lat2: float, lon2: float) -> float:
    """Compute great-circle distance in kilometers between two WGS84 coordinates."""
    earth_radius_km = 6371.0
    phi1 = math.radians(lat1)
    phi2 = math.radians(lat2)
    d_phi = math.radians(lat2 - lat1)
    d_lambda = math.radians(lon2 - lon1)

    a = (
        math.sin(d_phi / 2.0) ** 2
        + math.cos(phi1) * math.cos(phi2) * (math.sin(d_lambda / 2.0) ** 2)
    )
    a = min(1.0, max(0.0, a))
    c = 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))
    return earth_radius_km * c


def compute_proximity_score(distance_km: float, scale_km: float = 25.0) -> float:
    """Map distance in km onto (0, 1] with closer locations scoring higher."""
    return 1.0 / (1.0 + max(0.0, distance_km) / scale_km)


def compute_shelter_distance_km(
    user_district: Optional[str],
    shelter_doc: Optional[Dict[str, Any]],
) -> Optional[float]:
    """Return rounded distance in km from user's district to shelter location."""
    if not user_district or not shelter_doc:
        return None
    user_coords = get_district_coords(user_district)
    if not user_coords:
        return None

    lat = shelter_doc.get("latitude")
    lon = shelter_doc.get("longitude")
    if isinstance(lat, (int, float)) and isinstance(lon, (int, float)):
        shelter_coords: Optional[Tuple[float, float]] = (float(lat), float(lon))
    else:
        shelter_coords = get_district_coords(shelter_doc.get("district"))

    if not shelter_coords:
        return None

    return round(haversine_km(user_coords[0], user_coords[1], shelter_coords[0], shelter_coords[1]), 1)
