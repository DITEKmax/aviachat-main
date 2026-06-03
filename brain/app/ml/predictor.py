import joblib
import pandas as pd

from app.config import get_settings

_model = None
_encoders = None
_scaler = None
_route_stats: pd.DataFrame | None = None


def load_ml_assets() -> None:

    global _model, _encoders, _scaler, _route_stats
    settings = get_settings()
    _model = joblib.load(str(settings.ml_model_path))
    _encoders = joblib.load(str(settings.ml_encoders_path))
    _scaler = joblib.load(str(settings.ml_scaler_path))
    _route_stats = pd.read_csv(str(settings.ml_route_stats_path))


def predict_delay_proba(
    airline: str,
    origin: str,
    destination: str,
    day_of_week: int,
    month: int,
    hour: int,
) -> dict:
    if _model is None:
        return {
            "probability": None,
            "interpretation": "модель не загружена",
            "fallback": True,
        }
    try:
        airline_enc = _encoders["airline"].transform([airline.lower()])[0]
        origin_enc = _encoders["origin"].transform([origin.upper()])[0]
        dest_enc = _encoders["destination"].transform([destination.upper()])[0]
    except ValueError as ex:
        return {
            "probability": None,
            "interpretation": "недостаточно данных для прогноза по этому маршруту",
            "fallback": True,
            "reason": str(ex),
        }
    features = [[airline_enc, origin_enc, dest_enc, day_of_week, month, hour]]
    features_scaled = _scaler.transform(features)
    prob = float(_model.predict_proba(features_scaled)[0][1])

    if prob < 0.2:
        interp = "низкая"
    elif prob < 0.4:
        interp = "средняя"
    else:
        interp = "высокая"

    return {
        "probability": round(prob, 2),
        "interpretation": interp,
        "fallback": False,
    }


def route_stats_lookup(origin: str, destination: str) -> dict:
    if _route_stats is None:
        return {"found": False, "message": "route_stats не загружены"}
    mask = (_route_stats["origin"] == origin.upper()) & (
        _route_stats["destination"] == destination.upper()
    )
    row = _route_stats[mask]
    if row.empty:
        return {"found": False, "message": "по этому маршруту статистики нет"}
    r = row.iloc[0]
    return {
        "found": True,
        "avg_delay_min": round(float(r["avg_delay_min"]), 1),
        "cancellation_rate": round(float(r["cancellation_rate"]), 3),
        "total_flights": int(r["total_flights"]),
    }
