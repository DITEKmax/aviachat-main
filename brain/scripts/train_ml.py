from pathlib import Path

import joblib
import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import pandas as pd
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    accuracy_score,
    confusion_matrix,
    f1_score,
    roc_auc_score,
    roc_curve,
)
from sklearn.model_selection import train_test_split
from sklearn.preprocessing import LabelEncoder, StandardScaler

CARRIER_TO_RU = {
    "aa": "s7",
    "dl": "aeroflot",
    "ua": "aeroflot",
    "wn": "pobeda",
    "as": "s7",
    "b6": "pobeda",
    "nk": "pobeda",
    "9e": "aeroflot",
    "mq": "s7",
    "oo": "s7",
    "g4": "pobeda",
    "f9": "pobeda",
    "ha": "aeroflot",
    "yx": "s7",
    "yv": "s7",
    "qx": "aeroflot",
}

US_TO_RU = {
    "JFK": "SVO",
    "LAX": "DME",
    "ATL": "VKO",
    "ORD": "LED",
    "DFW": "KJA",
    "SFO": "AER",
    "MIA": "OVB",
    "BOS": "ROV",
    "SEA": "KRR",
    "DEN": "UFA",
    "LAS": "SVX",
    "PHX": "GOJ",
}

FEATURE_COLS = [
    "airline_enc",
    "origin_enc",
    "destination_enc",
    "day_of_week",
    "month",
    "hour",
]


def train_model(dataset_path: Path, output_dir: Path) -> None:
    df = pd.read_csv(dataset_path)

    df = df.dropna(subset=["arr_delay"])

    if len(df) > 200000:
        df = df.sample(n=200000, random_state=42)

    df["delayed"] = (df["arr_delay"] > 15).astype(int)
    df["airline"] = df["op_unique_carrier"].str.lower()
    df["origin"] = df["origin"]
    df["destination"] = df["dest"]
    df["day_of_week"] = df["day_of_week"]
    df["month"] = df["month"]
    df["hour"] = df["crs_dep_time"] // 100
    df["airline"] = df["airline"].map(CARRIER_TO_RU).fillna(df["airline"])
    df["origin"] = df["origin"].map(US_TO_RU).fillna(df["origin"])
    df["destination"] = df["destination"].map(US_TO_RU).fillna(df["destination"])

    encoders = {}
    for col in ["airline", "origin", "destination"]:
        le = LabelEncoder()
        df[col + "_enc"] = le.fit_transform(df[col])
        encoders[col] = le

    X = df[FEATURE_COLS].values
    y = df["delayed"].values

    scaler = StandardScaler()
    X_scaled = scaler.fit_transform(X)

    X_train, X_test, y_train, y_test = train_test_split(
        X_scaled, y, test_size=0.2, random_state=42, stratify=y
    )

    model = LogisticRegression(
        max_iter=1000, random_state=42, class_weight="balanced"
    )
    model.fit(X_train, y_train)

    y_pred = model.predict(X_test)
    y_proba = model.predict_proba(X_test)[:, 1]
    print(f"Accuracy:  {accuracy_score(y_test, y_pred):.3f}")
    print(f"F1:        {f1_score(y_test, y_pred):.3f}")
    print(f"ROC-AUC:   {roc_auc_score(y_test, y_proba):.3f}")
    print(f"Confusion matrix:\n{confusion_matrix(y_test, y_pred)}")

    output_dir.mkdir(parents=True, exist_ok=True)
    joblib.dump(model, output_dir / "flight_delay_model.joblib")
    joblib.dump(encoders, output_dir / "label_encoders.joblib")
    joblib.dump(scaler, output_dir / "scaler.joblib")

    route_stats = (
        df.groupby(["origin", "destination"])
        .agg(
            avg_delay_min=("arr_delay", "mean"),
            cancellation_rate=("cancelled", "mean"),
            total_flights=("arr_delay", "size"),
        )
        .reset_index()
    )
    route_stats.to_csv(output_dir / "route_stats.csv", index=False)

    fpr, tpr, _ = roc_curve(y_test, y_proba)
    plt.figure(figsize=(6, 5))
    plt.plot(fpr, tpr, label=f"ROC (AUC={roc_auc_score(y_test, y_proba):.3f})")
    plt.plot([0, 1], [0, 1], linestyle="--", color="gray")
    plt.xlabel("FPR")
    plt.ylabel("TPR")
    plt.title("ROC-кривая модели прогноза задержек")
    plt.legend()
    plt.savefig(output_dir / "roc_curve.png", dpi=150, bbox_inches="tight")

    plt.figure(figsize=(7, 4))
    coefs = model.coef_[0]
    plt.barh(FEATURE_COLS, coefs)
    plt.xlabel("Коэффициент")
    plt.title("Важность признаков (LogisticRegression coef_)")
    plt.tight_layout()
    plt.savefig(output_dir / "feature_importance.png", dpi=150, bbox_inches="tight")

    print(f"Артефакты сохранены в {output_dir}")


if __name__ == "__main__":
    train_model(
        dataset_path=Path("data/raw/flight_delays/flight_data_2024.csv"),
        output_dir=Path("data/ml"),
    )
