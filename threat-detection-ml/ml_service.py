from flask import Flask, request, jsonify
import joblib
import numpy as np

app = Flask(__name__)

# Load model and feature order ONCE at startup
model = joblib.load("threat_model.pkl")
FEATURES = joblib.load("model_features.pkl")
FEATURE_IMPORTANCES = joblib.load("feature_importances.pkl")

# Reference values representing generous upper bounds for normal behavior
FEATURE_NORMAL_MAX = {
    "failed_attempts": 2,
    "login_hour": 23,
    "new_ip": 1,
    "new_device": 1,
    "location_changed": 1,
    "requests_per_minute": 40
}

@app.route("/health", methods=["GET"])
def health():
    return jsonify({"status": "ML service is running"})

def build_contributing_factors(data):
    factors = []

    for feature in FEATURES:
        value = data[feature]
        importance = FEATURE_IMPORTANCES[feature]

        normal_max = FEATURE_NORMAL_MAX.get(feature, 1)

        deviation = min(value / normal_max, 3.0) if normal_max > 0 else 0

        contribution = round(importance * deviation, 4)

        if contribution >= 0.15:
            impact = "HIGH"
        elif contribution >= 0.05:
            impact = "MEDIUM"
        else:
            impact = "LOW"

        factors.append({
            "feature": feature,
            "value": value,
            "modelImportance": round(importance, 4),
            "contribution": contribution,
            "impact": impact
        })

    factors.sort(key=lambda f: -f["contribution"])

    return factors

@app.route("/predict", methods=["POST"])
def predict():
    data = request.get_json()

    # Validate all required features are present
    missing = [f for f in FEATURES if f not in data]
    if missing:
        return jsonify({"error": f"Missing features: {missing}"}), 400

    # Build feature vector in the exact order the model was trained on
    feature_vector = np.array([[data[f] for f in FEATURES]])

    prediction = model.predict(feature_vector)[0]
    probability = model.predict_proba(feature_vector)[0][1]

    contributing_factors = build_contributing_factors(data)

    return jsonify({
        "prediction": "suspicious" if prediction == 1 else "normal",
        "suspicious_probability": round(float(probability), 4),
        "model_version": "random_forest_v1",
        "contributing_factors": contributing_factors
    })


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)