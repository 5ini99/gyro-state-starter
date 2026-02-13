import argparse
import joblib
import coremltools as ct
from pathlib import Path


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--model", required=True, help="Path to state_clf.joblib")
    parser.add_argument("--out", default="models/StateClassifier.mlmodel")
    args = parser.parse_args()

    bundle = joblib.load(args.model)
    clf = bundle["model"]
    feature_dim = bundle.get("feature_dim")

    if feature_dim is None:
        raise ValueError("feature_dim missing in model bundle")

    input_features = [(f"f{i}", ct.models.datatypes.Double()) for i in range(feature_dim)]
    output_feature = "state"

    mlmodel = ct.converters.sklearn.convert(
        clf,
        input_features=input_features,
        output_feature_names=[output_feature],
    )

    mlmodel.author = "Gyro State Starter"
    mlmodel.short_description = "Human state classifier from motion features"

    out = Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    mlmodel.save(str(out))
    print(f"Saved CoreML model: {out}")


if __name__ == "__main__":
    main()
