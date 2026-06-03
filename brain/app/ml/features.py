from dataclasses import dataclass


@dataclass
class FlightFeatures:
    airline: str
    origin: str
    destination: str
    day_of_week: int
    month: int
    hour: int
