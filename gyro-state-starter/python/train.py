import argparse
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.metrics import classification_report
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler
import joblib
from pathlib import Path


FEATURE_COLS = ["ax", "ay", "az", "gx", "gy", "gz"]


def window_features(arr: np.ndarray) -> np.ndarray:
    # arr shape: (T, 6)
    feats = []
    # time-domain
    feats.extend(arr.mean(axis=0))
    feats.extend(arr.std(axis=0))
    feats.extend(arr.min(axis=0))
    feats.extend(arr.max(axis=0))
    # energy
    feats.extend((arr ** 2).mean(axis=0))

    # magnitude stats
    acc_mag = np.linalg.norm(arr[:, :3], axis=1)
    gyro_mag = np.linalg.norm(arr[:, 3:], axis=1)
    feats += [
        acc_mag.mean(), acc_mag.std(), acc_mag.max(),
        gyro_mag.mean(), gyro_mag.std(), gyro_mag.max(),
    ]

    return np.array(feats, dtype=np.float32)


def build_dataset(df: pd.DataFrame, window: int, stride: int):
    X, y = [], []
    n = len(df)
    values = df[FEATURE_COLS].values.astype(np.float32)
    labels = df["label"].values

    for i in range(0, n - window + 1, stride):
        j = i + window
        window_labels = labels[i:j]
        # 窗内多数标签
        label = pd.Series(window_labels).mode().iloc[0]
        X.append(window_features(values[i:j]))
        y.append(label)

    return np.vstack(X), np.array(y)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--csv", required=True)
    parser.add_argument("--window", type=int, default=50)
    parser.add_argument("--stride", type=int, default=25)
    parser.add_argument("--out", default="models/state_clf.joblib")
    args = parser.parse_args()

    df = pd.read_csv(args.csv)
    missing = [c for c in FEATURE_COLS + ["label"] if c not in df.columns]
    if missing:
        raise ValueError(f"CSV missing columns: {missing}")

    X, y = build_dataset(df, args.window, args.stride)
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42, stratify=y
    )

    clf = Pipeline([
        ("scaler", StandardScaler()),
        ("rf", RandomForestClassifier(n_estimators=300, random_state=42, n_jobs=-1)),
    ])

    clf.fit(X_train, y_train)
    pred = clf.predict(X_test)

    print(classification_report(y_test, pred, digits=4))

    out = Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    joblib.dump({
        "model": clf,
        "window": args.window,
        "stride": args.stride,
        "feature_cols": FEATURE_COLS,
        "feature_dim": X.shape[1],
        "classes": sorted(set(y.tolist())),
    }, out)
    print(f"Saved model bundle to: {out}")


if __name__ == "__main__":
    main()
